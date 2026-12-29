package com.mizajiyoon.fantasy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.data.ManagerSquadDetails
import com.mizajiyoon.fantasy.data.ManagerTransferDetail
import com.mizajiyoon.fantasy.data.SquadPlayerPick
import com.mizajiyoon.fantasy.data.StandingEntry
import com.mizajiyoon.fantasy.ui.theme.DeepTeal
import com.mizajiyoon.fantasy.ui.theme.ElectricCoral
import com.mizajiyoon.fantasy.ui.theme.SkyBlue
import com.mizajiyoon.fantasy.ui.theme.SunnyGold
import com.mizajiyoon.fantasy.ui.theme.VibrantEmerald

@Composable
fun ManagerSquadsTab(
    standings: List<StandingEntry>,
    selectedManager: StandingEntry?,
    squadDetails: ManagerSquadDetails?,
    isLoading: Boolean,
    error: String?,
    onSelectManager: (StandingEntry) -> Unit
) {
    LaunchedEffect(selectedManager?.entry) {
        if (selectedManager != null && squadDetails == null && !isLoading && error == null) {
            onSelectManager(selectedManager)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Horizontal manager selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "اختر المدرب لعرض تشكيلته وانتقالاته 👕",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    standings.forEach { entry ->
                        val isSelected = selectedManager?.entry == entry.entry
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectManager(entry) },
                            label = {
                                Text(
                                    text = "${entry.rank}. ${entry.playerName.split(" ").firstOrNull() ?: entry.entryName}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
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
            }
        }

        when {
            selectedManager == null -> {
                item {
                    Text(
                        text = "لا يوجد مدربون في الدوري حالياً.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }

            isLoading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VibrantEmerald)
                    }
                }
            }

            error != null -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ElectricCoral.copy(alpha = 0.14f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectManager(selectedManager) }
                    ) {
                        Text(
                            text = "$error\nاضغط لإعادة المحاولة.",
                            color = ElectricCoral,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            squadDetails != null -> {
                // Summary & Hits card
                item {
                    SquadSummaryCard(
                        manager = selectedManager,
                        details = squadDetails
                    )
                }

                // Pitch with starting XI + jerseys
                item {
                    SquadPitchCard(starters = squadDetails.starters)
                }

                // Bench row
                if (squadDetails.bench.isNotEmpty()) {
                    item {
                        SquadBenchCard(bench = squadDetails.bench)
                    }
                }

                // Transfers section
                item {
                    TransfersCard(
                        transfers = squadDetails.recentTransfers,
                        transfersCost = squadDetails.transfersCost,
                        transfersCount = squadDetails.transfersCount
                    )
                }
            }
        }
    }
}

@Composable
private fun SquadSummaryCard(
    manager: StandingEntry,
    details: ManagerSquadDetails
) {
    val hasHit = details.transfersCost > 0
    val liveStarterPoints = details.starters.sumOf { it.livePoints * it.multiplier }
    val liveBenchPoints = details.bench.sumOf { it.livePoints }
    val hasLiveMinutes = details.starters.any { it.minutes > 0 } || details.bench.any { it.minutes > 0 }
    val displayGwPoints = if (hasLiveMinutes) liveStarterPoints else details.points
    val displayBenchPoints = if (hasLiveMinutes) liveBenchPoints else details.benchPoints
    val chipLabel = when (details.activeChip) {
        "wildcard" -> "وايلد كارد 🃏"
        "freehit" -> "فري هيت 🔄"
        "bboost" -> "بنش بوست 🪑"
        "3xc" -> "تربل كابتن 👑"
        else -> null
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ManagerAvatar(
                    entry = manager,
                    size = 46.dp,
                    borderColor = if (hasHit) ElectricCoral else VibrantEmerald,
                    borderWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = manager.entryName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${manager.playerName} • الجولة ${details.eventId}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (hasHit) ElectricCoral.copy(alpha = 0.16f)
                            else VibrantEmerald.copy(alpha = 0.16f)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (hasHit) "سالب -${details.transfersCost} ⚠️" else "بدون سالب ✅",
                        color = if (hasHit) ElectricCoral else VibrantEmerald,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }

            if (chipLabel != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SunnyGold.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "البطاقة المفعّلة هذه الجولة: $chipLabel",
                        color = SunnyGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniMetricBox("نقاط الجولة", "$displayGwPoints", VibrantEmerald, Modifier.weight(1f))
                MiniMetricBox("الدكة", "$displayBenchPoints", SkyBlue, Modifier.weight(1f))
                MiniMetricBox("الانتقالات", "${details.transfersCount}", SunnyGold, Modifier.weight(1f))
                MiniMetricBox(
                    "الخصم",
                    if (hasHit) "-${details.transfersCost}" else "0",
                    if (hasHit) ElectricCoral else VibrantEmerald,
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniMetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = accent
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun SquadPitchCard(starters: List<SquadPlayerPick>) {
    val gks = starters.filter { it.player.positionType == 1 }
    val defs = starters.filter { it.player.positionType == 2 }
    val mids = starters.filter { it.player.positionType == 3 }
    val fwds = starters.filter { it.player.positionType == 4 }

    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A8F5D), Color(0xFF056642), DeepTeal)
                    )
                )
                .padding(horizontal = 8.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "التشكيلة الأساسية (11 لاعب)",
                    color = SunnyGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                if (gks.isNotEmpty()) SquadPitchRow(gks)
                if (defs.isNotEmpty()) SquadPitchRow(defs)
                if (mids.isNotEmpty()) SquadPitchRow(mids)
                if (fwds.isNotEmpty()) SquadPitchRow(fwds)
            }
        }
    }
}

@Composable
private fun SquadPitchRow(picks: List<SquadPlayerPick>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        picks.forEach { pick ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.20f))
                    .padding(vertical = 6.dp, horizontal = 2.dp)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    JerseyIcon(
                        teamShort = pick.player.teamShort,
                        isGoalkeeper = pick.player.positionType == 1,
                        size = 40.dp
                    )
                    if (pick.player.status != "a") {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pick.player.status == "d") SunnyGold else ElectricCoral
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "!",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }
                    }
                    if (pick.isCaptain || pick.isViceCaptain) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(if (pick.isCaptain) SunnyGold else SkyBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (pick.isCaptain) "C" else "V",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = pick.player.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                val hasPlayed = pick.minutes > 0
                val displayPts = pick.livePoints * pick.multiplier.coerceAtLeast(1)
                val ptsColor = when {
                    !hasPlayed -> Color.White.copy(alpha = 0.65f)
                    displayPts >= 6 -> SunnyGold
                    displayPts > 0 -> Color(0xFFB9F6CA)
                    displayPts < 0 -> ElectricCoral
                    else -> Color.White.copy(alpha = 0.85f)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (hasPlayed) Color.Black.copy(alpha = 0.38f)
                            else Color.Black.copy(alpha = 0.16f)
                        )
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (hasPlayed) "$displayPts ن" else "لم يلعب",
                        color = ptsColor,
                        fontWeight = if (hasPlayed) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = if (hasPlayed) 10.sp else 9.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SquadBenchCard(bench: List<SquadPlayerPick>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "الدكة (الاحتياط) 🪑",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                bench.forEach { pick ->
                    val hasPlayed = pick.minutes > 0
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        JerseyIcon(
                            teamShort = pick.player.teamShort,
                            isGoalkeeper = pick.player.positionType == 1,
                            size = 34.dp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = pick.player.name,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (hasPlayed) "${pick.livePoints} ن" else "لم يلعب",
                            fontSize = if (hasPlayed) 10.sp else 9.sp,
                            fontWeight = if (hasPlayed) FontWeight.ExtraBold else FontWeight.Normal,
                            color = when {
                                !hasPlayed -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                pick.livePoints > 0 -> VibrantEmerald
                                pick.livePoints < 0 -> ElectricCoral
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransfersCard(
    transfers: List<ManagerTransferDetail>,
    transfersCost: Int,
    transfersCount: Int
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "انتقالات الجولة 🔄",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (transfersCost > 0) "دخل بالسالب (-$transfersCost)" else "$transfersCount انتقال",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (transfersCost > 0) ElectricCoral else VibrantEmerald
                )
            }

            if (transfers.isEmpty()) {
                Text(
                    text = "لم يقم المدرب بأي انتقالات في هذه الجولة.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                transfers.forEach { t ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "❌ ${t.playerOut?.name ?: "لاعب"}",
                            color = ElectricCoral,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "←",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Text(
                            text = "✅ ${t.playerIn?.name ?: "لاعب"}",
                            color = VibrantEmerald,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
