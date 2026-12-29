package com.mizajiyoon.fantasy.data

import com.google.gson.Gson
import com.mizajiyoon.fantasy.BuildConfig
import kotlinx.coroutines.Dispatchers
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
    private val api: FplApiService = FplApiService.create(),
    private val leagueId: Int = BuildConfig.LEAGUE_ID
) {
    private val configClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    suspend fun loadDashboard(): LeagueDashboardData {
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

        val bootstrap = api.getBootstrapStatic()
        val currentEvent = bootstrap.events.firstOrNull { it.isCurrent }
        val nextEvent = bootstrap.events.firstOrNull { it.isNext }

        val teamMap = bootstrap.teams.associateBy { it.id }
        val availablePlayers = bootstrap.elements
            .filter { it.status == "a" }
            .map { p ->
                ScoutPlayer(
                    id = p.id,
                    name = p.webName,
                    teamShort = teamMap[p.team]?.shortName ?: "FPL",
                    positionType = p.elementType,
                    positionLabel = p.positionLabel,
                    price = p.price,
                    totalPoints = p.totalPoints,
                    form = p.formValue,
                    epNext = p.epNextValue,
                    ppg = p.ppgValue,
                    selectedBy = p.selectedByPercent
                )
            }

        val scoutPlayers = availablePlayers
            .sortedWith(compareByDescending<ScoutPlayer> { it.form }.thenByDescending { it.totalPoints })
            .take(80)

        val smartLineup = buildSmartLineup(availablePlayers)
        val awards = computeAwards(allStandings)
        val config = fetchRemoteConfig()

        return LeagueDashboardData(
            leagueName = leagueName,
            standings = allStandings,
            currentEvent = currentEvent,
            nextEvent = nextEvent,
            awards = awards,
            scoutPlayers = scoutPlayers,
            smartLineup = smartLineup,
            config = config
        )
    }

    private fun buildSmartLineup(players: List<ScoutPlayer>): SmartLineup {
        val sortedByScore = players.sortedByDescending { it.scoutScore }

        val gk = sortedByScore.firstOrNull { it.positionType == 1 }
        val defs = sortedByScore.filter { it.positionType == 2 }.take(3)
        val mids = sortedByScore.filter { it.positionType == 3 }.take(4)
        val fwds = sortedByScore.filter { it.positionType == 4 }.take(3)

        val startingXi = listOfNotNull(gk) + defs + mids + fwds
        val captains = startingXi.sortedByDescending { it.scoutScore }
        val totalCost = startingXi.sumOf { it.price }

        return SmartLineup(
            gk = gk,
            defenders = defs,
            midfielders = mids,
            forwards = fwds,
            captain = captains.getOrNull(0),
            viceCaptain = captains.getOrNull(1),
            totalCost = totalCost
        )
    }

    private suspend fun fetchRemoteConfig(): LeagueConfig = withContext(Dispatchers.IO) {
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

    suspend fun loadEntryHistory(entryId: Int): EntryHistoryResponse {
        return api.getEntryHistory(entryId)
    }

    private fun computeAwards(standings: List<StandingEntry>): List<LeagueAward> {
        if (standings.isEmpty()) return emptyList()
        val awards = mutableListOf<LeagueAward>()

        standings.maxByOrNull { it.eventTotal }?.let { top ->
            awards.add(
                LeagueAward(
                    title = "ملك الجولة",
                    subtitle = "أعلى نقاط في هذه الجولة",
                    emoji = "👑",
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
                    emoji = "🫠",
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
                    emoji = "🚀",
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
                    emoji = "🪂",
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
                    emoji = "🏆",
                    entry = leader,
                    highlightValue = "${leader.total} نقطة"
                )
            )
        }

        return awards
    }
}
