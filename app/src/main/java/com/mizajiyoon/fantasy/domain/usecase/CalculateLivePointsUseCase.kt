package com.mizajiyoon.fantasy.domain.usecase

import com.mizajiyoon.fantasy.data.SquadPlayerPick

data class LivePointsSummary(
    val starterPoints: Int,
    val benchPoints: Int,
    val effectivePoints: Int,
    val hasLiveMinutes: Boolean,
    val chipLabel: String?
)

/**
 * Pure domain calculations for FPL live points, captain/vice-captain rules,
 * chip activation, auto-substitutions, and Double Gameweek aggregation.
 */
object CalculateLivePointsUseCase {

    fun summarize(
        starters: List<SquadPlayerPick>,
        bench: List<SquadPlayerPick>,
        activeChip: String? = null
    ): LivePointsSummary {
        val starterPoints = starters.sumOf { it.livePoints * it.multiplier }
        val benchPoints = bench.sumOf { it.livePoints }
        val hasLiveMinutes = starters.any { it.minutes > 0 } || bench.any { it.minutes > 0 }
        val effectivePoints = if (activeChip == "bboost") {
            starterPoints + benchPoints
        } else {
            starterPoints
        }
        return LivePointsSummary(
            starterPoints = starterPoints,
            benchPoints = benchPoints,
            effectivePoints = effectivePoints,
            hasLiveMinutes = hasLiveMinutes,
            chipLabel = formatChipLabel(activeChip)
        )
    }

    fun playerDisplayPoints(pick: SquadPlayerPick): Int {
        return pick.livePoints * pick.multiplier.coerceAtLeast(1)
    }

    fun formatChipLabel(activeChip: String?): String? = when (activeChip) {
        "wildcard" -> "وايلد كارد 🃏"
        "freehit" -> "فري هيت "
        "bboost" -> "بنش بوست "
        "3xc" -> "تربل كابتن "
        else -> null
    }

    /**
     * Resolves captain/vice-captain multipliers according to FPL rules:
     * - If captain played (> 0 minutes), captain gets 2x (or 3x for Triple Captain "3xc").
     * - If captain played 0 minutes and vice-captain played (> 0 minutes), armband transfers to vice-captain.
     */
    fun applyCaptainRules(
        starters: List<SquadPlayerPick>,
        activeChip: String? = null
    ): List<SquadPlayerPick> {
        val captain = starters.firstOrNull { it.isCaptain } ?: return starters
        val viceCaptain = starters.firstOrNull { it.isViceCaptain }
        val captainMultiplier = if (activeChip == "3xc") 3 else 2

        return if (captain.minutes > 0 || viceCaptain == null || viceCaptain.minutes == 0) {
            starters.map { pick ->
                when {
                    pick.player.id == captain.player.id -> pick.copy(multiplier = captainMultiplier)
                    else -> pick.copy(multiplier = 1)
                }
            }
        } else {
            starters.map { pick ->
                when {
                    pick.player.id == captain.player.id -> pick.copy(multiplier = 0)
                    pick.player.id == viceCaptain.player.id -> pick.copy(multiplier = captainMultiplier)
                    else -> pick.copy(multiplier = 1)
                }
            }
        }
    }

    /**
     * Applies basic FPL auto-substitutions when starters play 0 minutes,
     * respecting GK-for-GK and minimum formation (3 DEF, 2 MID, 1 FWD).
     * Disabled when Bench Boost ("bboost") is active.
     */
    fun applyAutoSubs(
        starters: List<SquadPlayerPick>,
        bench: List<SquadPlayerPick>,
        activeChip: String? = null
    ): List<SquadPlayerPick> {
        if (activeChip == "bboost") return starters

        val currentXi = starters.toMutableList()
        val usedBenchIds = mutableSetOf<Int>()

        // 1. GK substitution
        val startingGkIdx = currentXi.indexOfFirst { it.player.positionType == 1 }
        if (startingGkIdx >= 0 && currentXi[startingGkIdx].minutes == 0) {
            val benchGk = bench.firstOrNull { it.player.positionType == 1 && it.minutes > 0 }
            if (benchGk != null) {
                currentXi[startingGkIdx] = benchGk.copy(multiplier = 1)
                usedBenchIds.add(benchGk.player.id)
            }
        }

        // 2. Outfield substitutions in bench order
        val outfieldBench = bench.filter { it.player.positionType != 1 && it.minutes > 0 }
        for (i in currentXi.indices) {
            val starter = currentXi[i]
            if (starter.player.positionType == 1 || starter.minutes > 0) continue

            val candidate = outfieldBench.firstOrNull { benchPick ->
                if (benchPick.player.id in usedBenchIds) return@firstOrNull false
                val trial = currentXi.toMutableList().apply { set(i, benchPick.copy(multiplier = 1)) }
                hasValidFormation(trial)
            }
            if (candidate != null) {
                currentXi[i] = candidate.copy(multiplier = 1)
                usedBenchIds.add(candidate.player.id)
            }
        }

        return currentXi
    }

    fun hasValidFormation(xi: List<SquadPlayerPick>): Boolean {
        val gks = xi.count { it.player.positionType == 1 }
        val defs = xi.count { it.player.positionType == 2 }
        val mids = xi.count { it.player.positionType == 3 }
        val fwds = xi.count { it.player.positionType == 4 }
        return gks == 1 && defs >= 3 && mids >= 2 && fwds >= 1
    }

    /**
     * Aggregates live points across multiple fixtures in a Double Gameweek (DGW).
     */
    fun sumDoubleGameweekPoints(fixturePoints: List<Int>): Int = fixturePoints.sum()
}
