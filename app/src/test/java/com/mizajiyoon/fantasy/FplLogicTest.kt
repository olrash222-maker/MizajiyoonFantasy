package com.mizajiyoon.fantasy

import com.mizajiyoon.fantasy.data.FplRepository
import com.mizajiyoon.fantasy.data.ScoutPlayer
import com.mizajiyoon.fantasy.data.StandingEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FplLogicTest {

    private fun samplePlayer(
        id: Int,
        team: String,
        pos: Int,
        price: Double,
        form: Double,
        epNext: Double
    ) = ScoutPlayer(
        id = id,
        name = "Player $id",
        teamShort = team,
        positionType = pos,
        positionLabel = when (pos) {
            1 -> "حارس"
            2 -> "مدافع"
            3 -> "وسط"
            else -> "هجوم"
        },
        price = price,
        totalPoints = (form * 10).toInt(),
        form = form,
        epNext = epNext,
        ppg = form,
        selectedBy = "10.0"
    )

    @Test
    fun buildSmartLineup_respectsFormationAndBudget() {
        val players = listOf(
            samplePlayer(1, "ARS", 1, 5.5, 6.0, 5.0),
            samplePlayer(2, "LIV", 1, 5.0, 5.0, 4.0),
            samplePlayer(3, "ARS", 2, 6.0, 7.0, 6.0),
            samplePlayer(4, "LIV", 2, 6.0, 6.5, 5.5),
            samplePlayer(5, "MCI", 2, 5.5, 6.0, 5.0),
            samplePlayer(6, "NEW", 2, 4.5, 4.0, 3.5),
            samplePlayer(7, "LIV", 3, 12.5, 9.0, 8.5),
            samplePlayer(8, "ARS", 3, 10.0, 8.0, 7.5),
            samplePlayer(9, "CHE", 3, 10.5, 8.5, 8.0),
            samplePlayer(10, "BRE", 3, 7.5, 6.5, 6.0),
            samplePlayer(11, "TOT", 3, 6.5, 5.0, 4.5),
            samplePlayer(12, "MCI", 4, 14.5, 9.5, 9.0),
            samplePlayer(13, "NEW", 4, 8.5, 7.0, 6.5),
            samplePlayer(14, "AVL", 4, 9.0, 6.5, 6.0),
            samplePlayer(15, "BOU", 4, 5.5, 5.0, 4.5)
        )

        val repo = FplRepository()
        val lineup = repo.buildSmartLineup(players, maxBudget = 83.5, maxPerTeam = 3)

        assertNotNull(lineup.gk)
        assertEquals(3, lineup.defenders.size)
        assertEquals(4, lineup.midfielders.size)
        assertEquals(3, lineup.forwards.size)
        assertTrue("Expected total cost <= 83.5 but was ${lineup.totalCost}", lineup.totalCost <= 83.5 + 1e-6)
        assertNotNull(lineup.captain)
        assertNotNull(lineup.viceCaptain)

        val xi = listOfNotNull(lineup.gk) + lineup.defenders + lineup.midfielders + lineup.forwards
        val maxFromOneTeam = xi.groupBy { it.teamShort }.maxOf { it.value.size }
        assertTrue("Expected max 3 per team but was $maxFromOneTeam", maxFromOneTeam <= 3)
    }

    @Test
    fun computeAwards_assignsTopLowestRiserDropperAndLeader() {
        val standings = listOf(
            StandingEntry(1, 55, "علي", 1, 3, 1, 1200, 101, "فريق علي"),
            StandingEntry(2, 82, "عثمان", 2, 1, 2, 1180, 102, "فريق عثمان"),
            StandingEntry(3, 30, "محمد", 3, 2, 3, 1100, 103, "فريق محمد")
        )

        val repo = FplRepository()
        val awards = repo.computeAwards(standings)

        val byTitle = awards.associateBy { it.title }
        assertEquals("عثمان", byTitle["ملك الجولة"]?.entry?.playerName)
        assertEquals("محمد", byTitle["المنحوس"]?.entry?.playerName)
        assertEquals("علي", byTitle["الصاروخ الصاعد"]?.entry?.playerName)
        assertEquals("عثمان", byTitle["السقوط الحر"]?.entry?.playerName)
        assertEquals("علي", byTitle["زعيم المزاجيين"]?.entry?.playerName)
    }
}
