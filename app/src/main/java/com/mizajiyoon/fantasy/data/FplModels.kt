package com.mizajiyoon.fantasy.data

import com.google.gson.annotations.SerializedName

data class LeagueStandingsResponse(
    val league: LeagueInfo,
    val standings: StandingsPage
)

data class LeagueInfo(
    val id: Int,
    val name: String
)

data class StandingsPage(
    @SerializedName("has_next") val hasNext: Boolean,
    val page: Int,
    val results: List<StandingEntry>
)

data class StandingEntry(
    val id: Int,
    @SerializedName("event_total") val eventTotal: Int,
    @SerializedName("player_name") val playerName: String,
    val rank: Int,
    @SerializedName("last_rank") val lastRank: Int,
    @SerializedName("rank_sort") val rankSort: Int,
    val total: Int,
    val entry: Int,
    @SerializedName("entry_name") val entryName: String
) {
    val rankDelta: Int
        get() = if (lastRank == 0) 0 else lastRank - rank
}

data class BootstrapStaticResponse(
    val events: List<FplEvent>,
    val elements: List<FplPlayer> = emptyList(),
    val teams: List<FplTeam> = emptyList()
)

data class FplEvent(
    val id: Int,
    val name: String,
    @SerializedName("deadline_time") val deadlineTime: String,
    @SerializedName("average_entry_score") val averageEntryScore: Int?,
    @SerializedName("highest_score") val highestScore: Int?,
    val finished: Boolean,
    @SerializedName("is_current") val isCurrent: Boolean,
    @SerializedName("is_next") val isNext: Boolean
)

data class FplTeam(
    val id: Int,
    val name: String,
    @SerializedName("short_name") val shortName: String
)

data class FplPlayer(
    val id: Int,
    @SerializedName("web_name") val webName: String,
    val team: Int,
    @SerializedName("element_type") val elementType: Int, // 1=GK, 2=DEF, 3=MID, 4=FWD
    @SerializedName("now_cost") val nowCost: Int,
    @SerializedName("total_points") val totalPoints: Int,
    val form: String,
    @SerializedName("ep_next") val epNext: String = "0.0",
    @SerializedName("points_per_game") val pointsPerGame: String,
    @SerializedName("selected_by_percent") val selectedByPercent: String,
    val status: String,
    @SerializedName("chance_of_playing_next_round") val chanceOfPlayingNextRound: Int? = null,
    val news: String = "",
    @SerializedName("yellow_cards") val yellowCards: Int = 0
) {
    val price: Double get() = nowCost / 10.0
    val formValue: Double get() = form.toDoubleOrNull() ?: 0.0
    val epNextValue: Double get() = epNext.toDoubleOrNull() ?: 0.0
    val ppgValue: Double get() = pointsPerGame.toDoubleOrNull() ?: 0.0
    val positionLabel: String
        get() = when (elementType) {
            1 -> "حارس"
            2 -> "مدافع"
            3 -> "وسط"
            4 -> "هجوم"
            else -> "لاعب"
        }
}

data class ScoutPlayer(
    val id: Int,
    val name: String,
    val teamShort: String,
    val positionType: Int,
    val positionLabel: String,
    val price: Double,
    val totalPoints: Int,
    val form: Double,
    val epNext: Double = 0.0,
    val ppg: Double,
    val selectedBy: String,
    val status: String = "a",
    val teamId: Int = 0,
    val smartRating: Double = 0.0,
    val nextFixtureLabel: String = "",
    val nextFixtureDifficulty: Int = 3,
    val nextFixtureIsHome: Boolean = true,
    val selectionReason: String = "",
    val chanceOfPlaying: Int? = null,
    val news: String = "",
    val seasonYellowCards: Int = 0
) {
    val scoutScore: Double get() = if (smartRating > 0.0) smartRating else (epNext * 1.5) + form
}

data class SmartLineup(
    val gk: ScoutPlayer?,
    val defenders: List<ScoutPlayer>,
    val midfielders: List<ScoutPlayer>,
    val forwards: List<ScoutPlayer>,
    val captain: ScoutPlayer?,
    val viceCaptain: ScoutPlayer?,
    val totalCost: Double,
    val bench: List<ScoutPlayer> = emptyList(),
    val totalSquadCost: Double = totalCost,
    val averageRating: Double = 0.0
)

data class LeagueConfig(
    val announcement: String = "يا جماعة الديدلاين قرب.. لا تنسوا تضبطوا الكابتن! ",
    val adminCaptainNote: String = "تابعوا تبويب التشكيلة الذكية لاختيار أفضل كابتن لهذه الجولة.",
    val adminPin: String = "1020",
    val whatsappInvite: String = ""
)

data class EntryHistoryResponse(
    val current: List<GameweekHistory>,
    val chips: List<ChipUsage> = emptyList()
)

data class ChipUsage(
    val name: String,
    val event: Int
)

data class GameweekHistory(
    val event: Int,
    val points: Int,
    @SerializedName("total_points") val totalPoints: Int,
    @SerializedName("points_on_bench") val pointsOnBench: Int,
    @SerializedName("event_transfers") val eventTransfers: Int,
    @SerializedName("event_transfers_cost") val eventTransfersCost: Int
)

data class LeagueAward(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val entry: StandingEntry,
    val highlightValue: String
)

data class EntryPicksResponse(
    @SerializedName("active_chip") val activeChip: String? = null,
    @SerializedName("entry_history") val entryHistory: EntryHistorySummary? = null,
    val picks: List<EntryPick> = emptyList()
)

data class EntryHistorySummary(
    val event: Int,
    val points: Int,
    @SerializedName("total_points") val totalPoints: Int,
    @SerializedName("points_on_bench") val pointsOnBench: Int,
    @SerializedName("event_transfers") val eventTransfers: Int,
    @SerializedName("event_transfers_cost") val eventTransfersCost: Int
)

data class EntryPick(
    val element: Int,
    val position: Int,
    val multiplier: Int,
    @SerializedName("is_captain") val isCaptain: Boolean,
    @SerializedName("is_vice_captain") val isViceCaptain: Boolean
)

data class EntryTransfer(
    @SerializedName("element_in") val elementIn: Int,
    @SerializedName("element_in_cost") val elementInCost: Int = 0,
    @SerializedName("element_out") val elementOut: Int,
    @SerializedName("element_out_cost") val elementOutCost: Int = 0,
    val event: Int,
    val time: String = ""
)

data class SquadPlayerPick(
    val player: ScoutPlayer,
    val position: Int,
    val multiplier: Int,
    val isCaptain: Boolean,
    val isViceCaptain: Boolean,
    val livePoints: Int = 0,
    val minutes: Int = 0,
    val liveStats: LiveStats = LiveStats()
)

data class EventLiveResponse(
    val elements: List<LiveElement> = emptyList()
)

data class LiveElement(
    val id: Int,
    val stats: LiveStats = LiveStats()
)

data class LiveStats(
    @SerializedName("total_points") val totalPoints: Int = 0,
    val minutes: Int = 0,
    @SerializedName("goals_scored") val goalsScored: Int = 0,
    val assists: Int = 0,
    @SerializedName("clean_sheets") val cleanSheets: Int = 0,
    @SerializedName("yellow_cards") val yellowCards: Int = 0,
    @SerializedName("red_cards") val redCards: Int = 0,
    val bonus: Int = 0,
    val saves: Int = 0,
    @SerializedName("penalties_saved") val penaltiesSaved: Int = 0,
    @SerializedName("clearances_blocks_interceptions") val clearancesBlocksInterceptions: Int = 0,
    val tackles: Int = 0,
    val recoveries: Int = 0,
    @SerializedName("defensive_contribution") val defensiveContribution: Int = 0,
    @SerializedName("expected_goals") val expectedGoals: String = "0.00"
)

data class FplFixture(
    val id: Int,
    val event: Int? = null,
    @SerializedName("team_h") val teamH: Int,
    @SerializedName("team_a") val teamA: Int,
    @SerializedName("team_h_score") val teamHScore: Int? = null,
    @SerializedName("team_a_score") val teamAScore: Int? = null,
    @SerializedName("kickoff_time") val kickoffTime: String? = null,
    val started: Boolean = false,
    val finished: Boolean = false,
    @SerializedName("finished_provisional") val finishedProvisional: Boolean = false,
    @SerializedName("team_h_difficulty") val teamHDifficulty: Int = 3,
    @SerializedName("team_a_difficulty") val teamADifficulty: Int = 3,
    val minutes: Int = 0,
    val stats: List<FixtureStat> = emptyList()
)

data class FixtureStat(
    val identifier: String = "",
    val a: List<FixtureStatValue> = emptyList(),
    val h: List<FixtureStatValue> = emptyList()
)

data class FixtureStatValue(
    val value: Int = 0,
    val element: Int = 0
)

data class FixtureDisplayItem(
    val id: Int,
    val event: Int,
    val homeShort: String,
    val awayShort: String,
    val homeScore: Int?,
    val awayScore: Int?,
    val kickoffTime: String?,
    val started: Boolean,
    val finished: Boolean,
    val finishedProvisional: Boolean = false,
    val homeDifficulty: Int = 3,
    val awayDifficulty: Int = 3,
    val minutes: Int,
    val goalsHome: List<String> = emptyList(),
    val goalsAway: List<String> = emptyList(),
    val assistsHome: List<String> = emptyList(),
    val assistsAway: List<String> = emptyList(),
    val bonusHome: List<String> = emptyList(),
    val bonusAway: List<String> = emptyList()
)

data class ManagerTransferDetail(
    val event: Int,
    val playerOut: ScoutPlayer?,
    val playerIn: ScoutPlayer?,
    val costOut: Double,
    val costIn: Double
)

data class ManagerSquadDetails(
    val eventId: Int,
    val activeChip: String?,
    val points: Int,
    val benchPoints: Int,
    val transfersCount: Int,
    val transfersCost: Int,
    val starters: List<SquadPlayerPick>,
    val bench: List<SquadPlayerPick>,
    val recentTransfers: List<ManagerTransferDetail>,
    val usedChips: List<ChipUsage> = emptyList()
)
