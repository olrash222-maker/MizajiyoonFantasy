package com.mizajiyoon.fantasy.data

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.mizajiyoon.fantasy.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class LeagueDashboardData(
    val leagueName: String,
    val standings: List<StandingEntry>,
    val currentEvent: FplEvent?,
    val nextEvent: FplEvent?,
    val awards: List<LeagueAward>,
    val scoutPlayers: List<ScoutPlayer>,
    val smartLineup: SmartLineup,
    val config: LeagueConfig
)

class FplRepository(
    context: Context? = null,
    private val api: FplApiService = FplApiService.create(),
    private val leagueId: Int = BuildConfig.LEAGUE_ID
) {
    private val configClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val prefs = context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var memoryDashboardCache: LeagueDashboardData? = null
    private val memoryHistoryCache = mutableMapOf<Int, EntryHistoryResponse>()
    @Volatile
    private var memoryAllPlayersMap: Map<Int, ScoutPlayer> = emptyMap()
    @Volatile
    private var memoryTeamShortMap: Map<Int, String> = emptyMap()
    @Volatile
    private var memoryBootstrapCache: BootstrapStaticResponse? = null
    @Volatile
    private var memoryBootstrapLoadedAt: Long = 0L

    fun isDarkModeSaved(): Boolean = prefs?.getBoolean(KEY_DARK_MODE, false) ?: false

    fun saveDarkMode(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_DARK_MODE, enabled)?.apply()
    }

    suspend fun loadDashboard(forceRefreshBootstrap: Boolean = false): LeagueDashboardData {
        val allStandings = mutableListOf<StandingEntry>()
        var page = 1
        var leagueName = "دوري فانتازي المزاجيين"

        while (page <= 5) {
            val response = api.getLeagueStandings(leagueId = leagueId, page = page)
            leagueName = response.league.name
            allStandings.addAll(response.standings.results)
            if (!response.standings.hasNext) break
            page++
        }

        val now = System.currentTimeMillis()
        val cachedBootstrap = memoryBootstrapCache
        val bootstrap = if (!forceRefreshBootstrap && cachedBootstrap != null && (now - memoryBootstrapLoadedAt) < BOOTSTRAP_CACHE_TTL_MS) {
            cachedBootstrap
        } else {
            api.getBootstrapStatic().also {
                memoryBootstrapCache = it
                memoryBootstrapLoadedAt = now
            }
        }
        val currentEvent = bootstrap.events.firstOrNull { it.isCurrent }
        val nextEvent = bootstrap.events.firstOrNull { it.isNext }

        val teamMap = bootstrap.teams.associateBy { it.id }
        memoryTeamShortMap = bootstrap.teams.associate { it.id to it.shortName }

        val targetEventId = nextEvent?.id ?: currentEvent?.id
        val nextFixtureByTeam = mutableMapOf<Int, Triple<String, Int, Boolean>>()
        if (targetEventId != null) {
            try {
                api.getFixtures()
                    .filter { it.event == targetEventId }
                    .forEach { f ->
                        val homeShort = teamMap[f.teamH]?.shortName ?: "H"
                        val awayShort = teamMap[f.teamA]?.shortName ?: "A"
                        nextFixtureByTeam.putIfAbsent(
                            f.teamH,
                            Triple("$awayShort (H)", f.teamHDifficulty, true)
                        )
                        nextFixtureByTeam.putIfAbsent(
                            f.teamA,
                            Triple("$homeShort (A)", f.teamADifficulty, false)
                        )
                    }
            } catch (_: Exception) {
                // fallback gracefully if fixtures request fails
            }
        }

        val allPlayers = bootstrap.elements.map { p ->
            val fx = nextFixtureByTeam[p.team]
            val fxLabel = fx?.first.orEmpty()
            val fxDiff = fx?.second ?: 3
            val fxHome = fx?.third ?: true
            val fdrBonus = when (fxDiff) {
                1 -> 1.4
                2 -> 0.9
                3 -> 0.3
                4 -> -0.5
                else -> -1.0
            }
            val homeBonus = if (fxHome) 0.35 else 0.0
            val rawScore = (p.epNextValue * 0.65) + (p.formValue * 0.45) + (p.ppgValue * 0.35) + fdrBonus + homeBonus
            val smartRating = ((rawScore.coerceIn(1.0, 10.0) * 10.0).toInt() / 10.0)
            val reason = buildList {
                if (p.formValue >= 6.0) add("فورم ممتاز")
                else if (p.formValue >= 4.0) add("فورم جيد")
                if (p.epNextValue >= 6.0) add("توقع نقاط مرتفع")
                if (fxDiff <= 2 && fxLabel.isNotEmpty()) add("مباراة سهلة")
                else if (fxHome && fxLabel.isNotEmpty()) add("على أرضه")
                if (isEmpty()) add("أداء مستقر وثابت")
            }.joinToString(" + ")

            ScoutPlayer(
                id = p.id,
                name = playerNameAr(p.webName),
                teamShort = teamMap[p.team]?.shortName ?: "FPL",
                positionType = p.elementType,
                positionLabel = p.positionLabel,
                price = p.price,
                totalPoints = p.totalPoints,
                form = p.formValue,
                epNext = p.epNextValue,
                ppg = p.ppgValue,
                selectedBy = p.selectedByPercent,
                status = p.status,
                teamId = p.team,
                smartRating = smartRating,
                nextFixtureLabel = fxLabel,
                nextFixtureDifficulty = fxDiff,
                nextFixtureIsHome = fxHome,
                selectionReason = reason,
                chanceOfPlaying = p.chanceOfPlayingNextRound,
                news = p.news,
                seasonYellowCards = p.yellowCards
            )
        }
        memoryAllPlayersMap = allPlayers.associateBy { it.id }

        val availablePlayers = bootstrap.elements
            .filter { it.status == "a" }
            .mapNotNull { memoryAllPlayersMap[it.id] }

        val scoutPlayers = availablePlayers
            .sortedWith(compareByDescending<ScoutPlayer> { it.smartRating }.thenByDescending { it.totalPoints })
            .take(80)

        val smartLineup = buildSmartLineup(availablePlayers)
        val awards = computeAwards(allStandings)
        val config = fetchRemoteConfig()

        val data = LeagueDashboardData(
            leagueName = leagueName,
            standings = allStandings,
            currentEvent = currentEvent,
            nextEvent = nextEvent,
            awards = awards,
            scoutPlayers = scoutPlayers,
            smartLineup = smartLineup,
            config = config
        )
        saveDashboardCache(data)
        return data
    }

    fun getCachedDashboard(): LeagueDashboardData? {
        memoryDashboardCache?.let { return it }
        val json = prefs?.getString(KEY_DASHBOARD_CACHE, null) ?: return null
        return try {
            gson.fromJson(json, LeagueDashboardData::class.java).also {
                memoryDashboardCache = it
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun saveDashboardCache(data: LeagueDashboardData) {
        memoryDashboardCache = data
        try {
            prefs?.edit()?.putString(KEY_DASHBOARD_CACHE, gson.toJson(data))?.apply()
        } catch (_: Exception) {
            // ignore disk cache write failure
        }
    }

    internal fun buildSmartLineup(
        players: List<ScoutPlayer>,
        maxBudget: Double = 83.5,
        maxPerTeam: Int = 3
    ): SmartLineup {
        val byPosition = mapOf(
            1 to players.filter { it.positionType == 1 }.sortedByDescending { it.scoutScore },
            2 to players.filter { it.positionType == 2 }.sortedByDescending { it.scoutScore },
            3 to players.filter { it.positionType == 3 }.sortedByDescending { it.scoutScore },
            4 to players.filter { it.positionType == 4 }.sortedByDescending { it.scoutScore }
        )

        val requiredCounts = linkedMapOf(
            1 to 1,
            2 to 3,
            3 to 4,
            4 to 3
        )

        // Precompute cheapest possible cost per slot as a budget reserve
        val minPriceByPos = requiredCounts.keys.associateWith { pos ->
            byPosition[pos]?.minOfOrNull { it.price } ?: 4.0
        }

        val selectedByPos = mutableMapOf(
            1 to mutableListOf<ScoutPlayer>(),
            2 to mutableListOf<ScoutPlayer>(),
            3 to mutableListOf<ScoutPlayer>(),
            4 to mutableListOf<ScoutPlayer>()
        )
        val teamCounts = mutableMapOf<String, Int>()
        val selectedIds = mutableSetOf<Int>()
        var remainingBudget = maxBudget

        val remainingSlots = requiredCounts.toMutableMap()

        for ((pos, needed) in requiredCounts) {
            val candidates = byPosition[pos].orEmpty()
            repeat(needed) {
                remainingSlots[pos] = (remainingSlots[pos] ?: 1) - 1
                val minReserve = remainingSlots.entries.sumOf { (rPos, count) ->
                    (minPriceByPos[rPos] ?: 4.0) * count
                }
                val pick = candidates.firstOrNull { player ->
                    player.id !in selectedIds &&
                        (teamCounts[player.teamShort] ?: 0) < maxPerTeam &&
                        (player.price + minReserve) <= remainingBudget + 1e-6
                } ?: candidates
                    .filter { player ->
                        player.id !in selectedIds &&
                            (teamCounts[player.teamShort] ?: 0) < maxPerTeam
                    }
                    .minByOrNull { it.price }

                if (pick != null) {
                    selectedByPos[pos]?.add(pick)
                    selectedIds.add(pick.id)
                    teamCounts[pick.teamShort] = (teamCounts[pick.teamShort] ?: 0) + 1
                    remainingBudget -= pick.price
                }
            }
        }

        val gk = selectedByPos[1]?.firstOrNull()
        val defs = selectedByPos[2].orEmpty()
        val mids = selectedByPos[3].orEmpty()
        val fwds = selectedByPos[4].orEmpty()

        val startingXi = listOfNotNull(gk) + defs + mids + fwds
        val captains = startingXi.sortedByDescending { it.scoutScore }
        val totalCost = startingXi.sumOf { it.price }

        // Select 4 bench players: 1 backup GK + 3 value outfielders respecting max 3 per team
        val bench = mutableListOf<ScoutPlayer>()
        val benchGk = byPosition[1].orEmpty().firstOrNull {
            it.id !in selectedIds && (teamCounts[it.teamShort] ?: 0) < maxPerTeam
        }
        if (benchGk != null) {
            bench.add(benchGk)
            selectedIds.add(benchGk.id)
            teamCounts[benchGk.teamShort] = (teamCounts[benchGk.teamShort] ?: 0) + 1
        }
        val outfieldCandidates = (byPosition[2].orEmpty() + byPosition[3].orEmpty() + byPosition[4].orEmpty())
            .sortedWith(compareBy<ScoutPlayer> { it.price }.thenByDescending { it.scoutScore })
        for (candidate in outfieldCandidates) {
            if (bench.size >= 4) break
            if (candidate.id !in selectedIds && (teamCounts[candidate.teamShort] ?: 0) < maxPerTeam) {
                bench.add(candidate)
                selectedIds.add(candidate.id)
                teamCounts[candidate.teamShort] = (teamCounts[candidate.teamShort] ?: 0) + 1
            }
        }

        val benchCost = bench.sumOf { it.price }
        val totalSquadCost = totalCost + benchCost
        val averageRating = if (startingXi.isNotEmpty()) {
            startingXi.map { it.scoutScore }.average()
        } else {
            0.0
        }

        return SmartLineup(
            gk = gk,
            defenders = defs,
            midfielders = mids,
            forwards = fwds,
            captain = captains.getOrNull(0),
            viceCaptain = captains.getOrNull(1),
            totalCost = totalCost,
            bench = bench,
            totalSquadCost = totalSquadCost,
            averageRating = averageRating
        )
    }

    private suspend fun fetchRemoteConfig(): LeagueConfig = withContext(Dispatchers.IO) {
        try {
            val doc = FirebaseFirestore.getInstance()
                .collection("config")
                .document("league")
                .get()
                .await()
            if (doc.exists()) {
                val ann = doc.getString("announcement")
                val note = doc.getString("adminCaptainNote")
                val pin = doc.getString("adminPin")
                val wa = doc.getString("whatsappInvite")
                return@withContext LeagueConfig(
                    announcement = ann ?: LeagueConfig().announcement,
                    adminCaptainNote = note ?: LeagueConfig().adminCaptainNote,
                    adminPin = pin ?: LeagueConfig().adminPin,
                    whatsappInvite = wa ?: ""
                )
            }
        } catch (_: Exception) {
            // fallback to GitHub JSON if Firestore is not ready
        }

        try {
            val url = "https://raw.githubusercontent.com/olrash222-maker/MizajiyoonFantasy/main/league_config.json"
            val req = Request.Builder().url(url).build()
            configClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string()
                    if (!body.isNullOrBlank()) {
                        return@withContext gson.fromJson(body, LeagueConfig::class.java)
                    }
                }
            }
        } catch (_: Exception) {
            // fallback gracefully to default config
        }
        LeagueConfig()
    }

    suspend fun publishConfigToFirestore(
        announcement: String,
        captainNote: String,
        whatsappInvite: String,
        adminPin: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val payload = hashMapOf(
                "announcement" to announcement,
                "adminCaptainNote" to captainNote,
                "whatsappInvite" to whatsappInvite,
                "adminPin" to adminPin,
                "updatedAt" to System.currentTimeMillis()
            )
            FirebaseFirestore.getInstance()
                .collection("config")
                .document("league")
                .set(payload)
                .await()
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun loadEntryHistory(entryId: Int): EntryHistoryResponse {
        val response = api.getEntryHistory(entryId)
        saveHistoryCache(entryId, response)
        return response
    }

    fun getCachedEntryHistory(entryId: Int): EntryHistoryResponse? {
        memoryHistoryCache[entryId]?.let { return it }
        val json = prefs?.getString("$KEY_HISTORY_PREFIX$entryId", null) ?: return null
        return try {
            gson.fromJson(json, EntryHistoryResponse::class.java).also {
                memoryHistoryCache[entryId] = it
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun saveHistoryCache(entryId: Int, response: EntryHistoryResponse) {
        memoryHistoryCache[entryId] = response
        try {
            prefs?.edit()?.putString("$KEY_HISTORY_PREFIX$entryId", gson.toJson(response))?.apply()
        } catch (_: Exception) {
            // ignore disk cache write failure
        }
    }

    private suspend fun ensureBootstrapLoaded() {
        if (memoryTeamShortMap.isNotEmpty() && memoryAllPlayersMap.isNotEmpty()) return
        val bootstrap = api.getBootstrapStatic()
        val teamMap = bootstrap.teams.associateBy { it.id }
        memoryTeamShortMap = bootstrap.teams.associate { it.id to it.shortName }
        memoryAllPlayersMap = bootstrap.elements.associate { p ->
            p.id to ScoutPlayer(
                id = p.id,
                name = playerNameAr(p.webName),
                teamShort = teamMap[p.team]?.shortName ?: "FPL",
                positionType = p.elementType,
                positionLabel = p.positionLabel,
                price = p.price,
                totalPoints = p.totalPoints,
                form = p.formValue,
                epNext = p.epNextValue,
                ppg = p.ppgValue,
                selectedBy = p.selectedByPercent,
                status = p.status
            )
        }
    }

    suspend fun loadManagerSquadDetails(entryId: Int, eventId: Int): ManagerSquadDetails {
        ensureBootstrapLoaded()

        val picksResp = api.getEntryPicks(entryId = entryId, eventId = eventId)
        val transfersResp = try {
            api.getEntryTransfers(entryId = entryId)
        } catch (_: Exception) {
            emptyList()
        }
        val liveStatsMap = try {
            api.getEventLive(eventId = eventId).elements.associate { it.id to it.stats }
        } catch (_: Exception) {
            emptyMap()
        }

        val resolvedPicks = picksResp.picks.mapNotNull { pick ->
            val player = memoryAllPlayersMap[pick.element] ?: return@mapNotNull null
            val live = liveStatsMap[pick.element]
            SquadPlayerPick(
                player = player,
                position = pick.position,
                multiplier = pick.multiplier,
                isCaptain = pick.isCaptain,
                isViceCaptain = pick.isViceCaptain,
                livePoints = live?.totalPoints ?: 0,
                minutes = live?.minutes ?: 0,
                liveStats = live ?: LiveStats()
            )
        }.sortedBy { it.position }

        val starters = resolvedPicks.filter { it.position <= 11 }
        val bench = resolvedPicks.filter { it.position > 11 }

        val eventTransfers = transfersResp
            .filter { it.event == eventId }
            .map { t ->
                ManagerTransferDetail(
                    event = t.event,
                    playerOut = memoryAllPlayersMap[t.elementOut],
                    playerIn = memoryAllPlayersMap[t.elementIn],
                    costOut = t.elementOutCost / 10.0,
                    costIn = t.elementInCost / 10.0
                )
            }

        val usedChips = try {
            loadEntryHistory(entryId).chips
        } catch (_: Exception) {
            getCachedEntryHistory(entryId)?.chips ?: emptyList()
        }

        val summary = picksResp.entryHistory
        return ManagerSquadDetails(
            eventId = eventId,
            activeChip = picksResp.activeChip,
            points = summary?.points ?: 0,
            benchPoints = summary?.pointsOnBench ?: 0,
            transfersCount = summary?.eventTransfers ?: eventTransfers.size,
            transfersCost = summary?.eventTransfersCost ?: 0,
            starters = starters,
            bench = bench,
            recentTransfers = eventTransfers,
            usedChips = usedChips
        )
    }

    suspend fun loadFixtures(): List<FixtureDisplayItem> {
        ensureBootstrapLoaded()

        fun resolveStat(values: List<FixtureStatValue>): List<String> {
            return values.map { sv ->
                val name = memoryAllPlayersMap[sv.element]?.name ?: "لاعب"
                if (sv.value > 1) "$name (${sv.value})" else name
            }
        }

        return api.getFixtures()
            .filter { it.event != null }
            .map { f ->
                val goals = f.stats.firstOrNull { it.identifier == "goals_scored" }
                val assists = f.stats.firstOrNull { it.identifier == "assists" }
                val bonus = f.stats.firstOrNull { it.identifier == "bonus" }
                FixtureDisplayItem(
                    id = f.id,
                    event = f.event ?: 0,
                    homeShort = memoryTeamShortMap[f.teamH] ?: "H",
                    awayShort = memoryTeamShortMap[f.teamA] ?: "A",
                    homeScore = f.teamHScore,
                    awayScore = f.teamAScore,
                    kickoffTime = f.kickoffTime,
                    started = f.started,
                    finished = f.finished,
                    finishedProvisional = f.finishedProvisional,
                    homeDifficulty = f.teamHDifficulty,
                    awayDifficulty = f.teamADifficulty,
                    minutes = f.minutes,
                    goalsHome = resolveStat(goals?.h.orEmpty()),
                    goalsAway = resolveStat(goals?.a.orEmpty()),
                    assistsHome = resolveStat(assists?.h.orEmpty()),
                    assistsAway = resolveStat(assists?.a.orEmpty()),
                    bonusHome = resolveStat(bonus?.h.orEmpty()),
                    bonusAway = resolveStat(bonus?.a.orEmpty())
                )
            }
            .sortedWith(compareBy<FixtureDisplayItem> { it.event }.thenBy { it.kickoffTime ?: "" })
    }

    companion object {
        private const val PREFS_NAME = "mizajiyoon_cache"
        private const val KEY_DASHBOARD_CACHE = "dashboard_json"
        private const val KEY_HISTORY_PREFIX = "history_"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
        private const val BOOTSTRAP_CACHE_TTL_MS = 15 * 60_000L
    }

    internal fun computeAwards(standings: List<StandingEntry>): List<LeagueAward> {
        if (standings.isEmpty()) return emptyList()
        val awards = mutableListOf<LeagueAward>()

        standings.maxByOrNull { it.eventTotal }?.let { top ->
            awards.add(
                LeagueAward(
                    title = "ملك الجولة",
                    subtitle = "أعلى نقاط في هذه الجولة",
                    emoji = "",
                    entry = top,
                    highlightValue = "${top.eventTotal} نقطة"
                )
            )
        }

        standings.minByOrNull { it.eventTotal }?.let { lowest ->
            awards.add(
                LeagueAward(
                    title = "المنحوس",
                    subtitle = "أقل نقاط في الجولة (معوّض خير)",
                    emoji = "",
                    entry = lowest,
                    highlightValue = "${lowest.eventTotal} نقطة"
                )
            )
        }

        standings.maxByOrNull { it.rankDelta }?.takeIf { it.rankDelta > 0 }?.let { riser ->
            awards.add(
                LeagueAward(
                    title = "الصاروخ الصاعد",
                    subtitle = "أكبر قفزة في الترتيب",
                    emoji = "",
                    entry = riser,
                    highlightValue = "+${riser.rankDelta} مركز"
                )
            )
        }

        standings.minByOrNull { it.rankDelta }?.takeIf { it.rankDelta < 0 }?.let { dropper ->
            awards.add(
                LeagueAward(
                    title = "السقوط الحر",
                    subtitle = "أكبر تراجع عن الجولة الماضية",
                    emoji = "",
                    entry = dropper,
                    highlightValue = "${dropper.rankDelta} مركز"
                )
            )
        }

        standings.firstOrNull()?.let { leader ->
            awards.add(
                LeagueAward(
                    title = "زعيم المزاجيين",
                    subtitle = "متصدر الترتيب العام حالياً",
                    emoji = "",
                    entry = leader,
                    highlightValue = "${leader.total} نقطة"
                )
            )
        }

        return awards
    }
}
