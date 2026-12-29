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
    val events: List<FplEvent>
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

data class EntryHistoryResponse(
    val current: List<GameweekHistory>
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
