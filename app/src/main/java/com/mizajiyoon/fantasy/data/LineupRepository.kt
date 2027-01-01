package com.mizajiyoon.fantasy.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class OfficialLineupPlayer(
    val name: String,
    val jersey: String,
    val position: String,
    val isStarter: Boolean
)

data class TeamOfficialLineup(
    val teamName: String,
    val formation: String,
    val starters: List<OfficialLineupPlayer>,
    val bench: List<OfficialLineupPlayer>
)

data class MatchOfficialLineups(
    val home: TeamOfficialLineup,
    val away: TeamOfficialLineup
)

/**
 * Fetches official Premier League starting XIs and benches (~60 min before kickoff)
 * from ESPN's public soccer API (no API key required).
 */
object LineupRepository {
    private const val SCOREBOARD_URL =
        "https://site.api.espn.com/apis/site/v2/sports/soccer/eng.1/scoreboard"
    private const val SUMMARY_URL =
        "https://site.api.espn.com/apis/site/v2/sports/soccer/eng.1/summary?event="

    private val fplToEspnHints = mapOf(
        "ARS" to listOf("arsenal", "ars"),
        "AVL" to listOf("aston villa", "avl"),
        "BOU" to listOf("bournemouth", "bou"),
        "BRE" to listOf("brentford", "bre"),
        "BHA" to listOf("brighton", "bha"),
        "CHE" to listOf("chelsea", "che"),
        "CRY" to listOf("crystal palace", "cry"),
        "EVE" to listOf("everton", "eve"),
        "FUL" to listOf("fulham", "ful"),
        "IPS" to listOf("ipswich", "ips"),
        "LEI" to listOf("leicester", "lei"),
        "LEE" to listOf("leeds", "lee"),
        "LIV" to listOf("liverpool", "liv"),
        "MCI" to listOf("manchester city", "man city", "mci"),
        "MUN" to listOf("manchester united", "man utd", "mun"),
        "NEW" to listOf("newcastle", "new"),
        "NFO" to listOf("nottingham", "nfo", "for"),
        "SOU" to listOf("southampton", "sou"),
        "SUN" to listOf("sunderland", "sun"),
        "TOT" to listOf("tottenham", "spurs", "tot"),
        "WHU" to listOf("west ham", "whu"),
        "WOL" to listOf("wolves", "wolverhampton", "wol"),
        "BUR" to listOf("burnley", "bur")
    )

    suspend fun fetchOfficialLineups(
        homeShort: String,
        awayShort: String,
        kickoffTimeIso: String? = null
    ): MatchOfficialLineups? = withContext(Dispatchers.IO) {
        try {
            val dateParam = kickoffTimeIso
                ?.take(10)
                ?.replace("-", "")
                ?.takeIf { it.length == 8 && it.all(Char::isDigit) }
            val url = if (dateParam != null) "$SCOREBOARD_URL?dates=$dateParam" else SCOREBOARD_URL
            val boardJson = httpGet(url) ?: return@withContext null
            val events = JSONObject(boardJson).optJSONArray("events") ?: return@withContext null

            val homeHints = fplToEspnHints[homeShort.uppercase()] ?: listOf(homeShort.lowercase())
            val awayHints = fplToEspnHints[awayShort.uppercase()] ?: listOf(awayShort.lowercase())

            var matchedEventId: String? = null
            for (i in 0 until events.length()) {
                val ev = events.optJSONObject(i) ?: continue
                val comps = ev.optJSONArray("competitions") ?: continue
                val comp = comps.optJSONObject(0) ?: continue
                val competitors = comp.optJSONArray("competitors") ?: continue
                if (competitors.length() < 2) continue

                val names = (0 until competitors.length()).mapNotNull { idx ->
                    val t = competitors.optJSONObject(idx)?.optJSONObject("team")
                    val dn = t?.optString("displayName", "")?.lowercase().orEmpty()
                    val sn = t?.optString("shortDisplayName", "")?.lowercase().orEmpty()
                    val ab = t?.optString("abbreviation", "")?.lowercase().orEmpty()
                    "$dn $sn $ab"
                }

                val hasHome = names.any { n -> homeHints.any { h -> n.contains(h) } }
                val hasAway = names.any { n -> awayHints.any { a -> n.contains(a) } }
                if (hasHome && hasAway) {
                    matchedEventId = ev.optString("id", "").takeIf { it.isNotBlank() }
                    break
                }
            }

            val eventId = matchedEventId ?: return@withContext null
            val summaryJson = httpGet(SUMMARY_URL + eventId) ?: return@withContext null
            val rosters = JSONObject(summaryJson).optJSONArray("rosters") ?: return@withContext null
            if (rosters.length() < 2) return@withContext null

            var homeLineup: TeamOfficialLineup? = null
            var awayLineup: TeamOfficialLineup? = null

            for (r in 0 until rosters.length()) {
                val rosterObj = rosters.optJSONObject(r) ?: continue
                val homeAway = rosterObj.optString("homeAway", "")
                val teamObj = rosterObj.optJSONObject("team")
                val teamName = teamObj?.optString("displayName", "").orEmpty()
                val formation = rosterObj.optString("formation", "").trim()
                val entries = rosterObj.optJSONArray("roster") ?: continue

                val starters = mutableListOf<OfficialLineupPlayer>()
                val bench = mutableListOf<OfficialLineupPlayer>()

                for (p in 0 until entries.length()) {
                    val item = entries.optJSONObject(p) ?: continue
                    val athlete = item.optJSONObject("athlete") ?: continue
                    val displayName = athlete.optString("displayName", "")
                        .ifBlank { athlete.optString("shortName", "لاعب") }
                    val jersey = item.optString("jersey", "").trim()
                    val pos = item.optJSONObject("position")?.optString("abbreviation", "").orEmpty()
                    val isStarter = item.optBoolean("starter", false)
                    val player = OfficialLineupPlayer(
                        name = displayName,
                        jersey = jersey,
                        position = pos,
                        isStarter = isStarter
                    )
                    if (isStarter) starters.add(player) else bench.add(player)
                }

                val parsed = TeamOfficialLineup(
                    teamName = teamName,
                    formation = formation,
                    starters = starters,
                    bench = bench
                )
                if (homeAway == "home") homeLineup = parsed else awayLineup = parsed
            }

            if (homeLineup != null && awayLineup != null &&
                (homeLineup.starters.isNotEmpty() || awayLineup.starters.isNotEmpty())
            ) {
                MatchOfficialLineups(home = homeLineup, away = awayLineup)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun httpGet(urlString: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
