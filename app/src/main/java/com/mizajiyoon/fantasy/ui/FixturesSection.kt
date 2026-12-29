package com.mizajiyoon.fantasy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.data.FixtureDisplayItem
import com.mizajiyoon.fantasy.ui.theme.ElectricCoral
import com.mizajiyoon.fantasy.ui.theme.SkyBlue
import com.mizajiyoon.fantasy.ui.theme.SunnyGold
import com.mizajiyoon.fantasy.ui.theme.VibrantEmerald
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun FixturesSection(
    fixtures: List<FixtureDisplayItem>,
    isLoading: Boolean,
    initialEventId: Int
) {
    val events = remember(fixtures) {
        fixtures.map { it.event }.distinct().sorted().ifEmpty { listOf(initialEventId) }
    }
    var selectedEvent by remember(initialEventId) {
        mutableIntStateOf(initialEventId)
    }
    val matches = remember(fixtures, selectedEvent) {
        fixtures.filter { it.event == selectedEvent }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal GW1..GW38 selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            events.forEach { gw ->
                val isSelected = gw == selectedEvent
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedEvent = gw },
                    label = {
                        Text(
                            text = "GW$gw",
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VibrantEmerald,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        when {
            isLoading && fixtures.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = VibrantEmerald)
                }
            }

            matches.isEmpty() -> {
                Text(
                    text = "لا توجد مباريات متاحة لهذه الجولة حالياً.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }

            else -> {
                matches.forEach { fixture ->
                    FixtureMatchCard(fixture = fixture)
                }
            }
        }
    }
}

@Composable
private fun FixtureMatchCard(fixture: FixtureDisplayItem) {
    val isLive = fixture.started && !fixture.finished
    val statusText = when {
        isLive -> "مباشر 🔴 ${fixture.minutes}'"
        fixture.finished -> "انتهت ✅"
        else -> formatFixtureKickoffSudan(fixture.kickoffTime)
    }
    val statusColor = when {
        isLive -> ElectricCoral
        fixture.finished -> VibrantEmerald
        else -> SkyBlue
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Home team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JerseyIcon(teamShort = fixture.homeShort, size = 30.dp)
                    Text(
                        text = fixture.homeShort,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Score or VS
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isLive -> ElectricCoral.copy(alpha = 0.16f)
                                fixture.finished -> MaterialTheme.colorScheme.surfaceVariant
                                else -> SunnyGold.copy(alpha = 0.18f)
                            }
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val scoreText = if (fixture.homeScore != null && fixture.awayScore != null) {
                        "${fixture.homeScore}  -  ${fixture.awayScore}"
                    } else {
                        "VS"
                    }
                    Text(
                        text = scoreText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = when {
                            isLive -> ElectricCoral
                            fixture.finished -> MaterialTheme.colorScheme.onSurface
                            else -> SunnyGold
                        }
                    )
                }

                // Away team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    Text(
                        text = fixture.awayShort,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    JerseyIcon(teamShort = fixture.awayShort, size = 30.dp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = statusText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun formatFixtureKickoffSudan(iso: String?): String {
    if (iso.isNullOrBlank()) return "غير محدد"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        parser.timeZone = TimeZone.getTimeZone("UTC")
        val date = parser.parse(iso) ?: return iso
        val formatter = SimpleDateFormat("EEE d MMM • hh:mm a", Locale("ar"))
        formatter.timeZone = TimeZone.getTimeZone("Africa/Khartoum")
        formatter.format(date)
    } catch (_: Exception) {
        iso
    }
}
