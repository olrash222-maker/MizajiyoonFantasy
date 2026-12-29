package com.mizajiyoon.fantasy.data

import com.mizajiyoon.fantasy.BuildConfig

data class LeagueDashboardData(
    val leagueName: String,
    val standings: List<StandingEntry>,
    val currentEvent: FplEvent?,
    val nextEvent: FplEvent?,
    val awards: List<LeagueAward>,
    val scoutPlayers: List<ScoutPlayer>
)

class FplRepository(
    private val api: FplApiService = FplApiService.create(),
    private val leagueId: Int = BuildConfig.LEAGUE_ID
) {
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
        val scoutPlayers = bootstrap.elements
            .filter { it.status == "a" } // available players only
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
                    ppg = p.ppgValue,
                    selectedBy = p.selectedByPercent
                )
            }
            .sortedWith(compareByDescending<ScoutPlayer> { it.form }.thenByDescending { it.totalPoints })
            .take(80)

        val awards = computeAwards(allStandings)

        return LeagueDashboardData(
            leagueName = leagueName,
            standings = allStandings,
            currentEvent = currentEvent,
            nextEvent = nextEvent,
            awards = awards,
            scoutPlayers = scoutPlayers
        )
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
