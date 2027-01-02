package com.mizajiyoon.fantasy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.mizajiyoon.fantasy.data.teamNameAr
import com.mizajiyoon.fantasy.ui.theme.DeepTeal
import com.mizajiyoon.fantasy.ui.theme.ElectricCoral
import com.mizajiyoon.fantasy.ui.theme.SkyBlue
import com.mizajiyoon.fantasy.ui.theme.SunnyGold
import com.mizajiyoon.fantasy.ui.theme.VibrantEmerald
import com.mizajiyoon.fantasy.ui.components.AppColors
import com.mizajiyoon.fantasy.ui.components.AppInnerCard
import com.mizajiyoon.fantasy.ui.components.AppShapes
import com.mizajiyoon.fantasy.ui.components.CardIconPair
import com.mizajiyoon.fantasy.ui.components.formatEnNumber
import com.mizajiyoon.fantasy.ui.components.playerPointsBadgeColor
import com.mizajiyoon.fantasy.ui.components.tabularTextStyle

@Composable
fun ManagerSquadsTab(
    standings: List<StandingEntry>,
    selectedManager: StandingEntry?,
    squadDetails: ManagerSquadDetails?,
    isLoading: Boolean,
    error: String?,
    onSelectManager: (StandingEntry) -> Unit,
    myEntryId: Int = -1
) {
    var autoSelectedForId by remember { mutableStateOf(-1) }

    LaunchedEffect(myEntryId, standings) {
        if (myEntryId > 0 && autoSelectedForId != myEntryId) {
            val me = standings.firstOrNull { it.entry == myEntryId }
            if (me != null) {
                autoSelectedForId = myEntryId
                if (selectedManager?.entry != me.entry) {
                    onSelectManager(me)
                }
            }
        }
    }

    LaunchedEffect(selectedManager?.entry) {
        val waitingForMyTeam = myEntryId > 0 && autoSelectedForId != myEntryId
        if (!waitingForMyTeam && selectedManager != null && squadDetails == null && !isLoading && error == null) {
            onSelectManager(selectedManager)
        }
    }

    var selectedPlayer by remember { mutableStateOf<SquadPlayerPick?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Horizontal manager selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "اختر المدرب لعرض تشكيلته وانتقالاته ",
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = formatEnNumber(entry.rank),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        style = tabularTextStyle()
                                    )
                                    Text(
                                        text = entry.playerName.split(" ").firstOrNull() ?: entry.entryName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                }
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
                    SquadPitchCard(
                        starters = squadDetails.starters,
                        onPlayerClick = { selectedPlayer = it }
                    )
                }

                // Bench row
                if (squadDetails.bench.isNotEmpty()) {
                    item {
                        SquadBenchCard(
                            bench = squadDetails.bench,
                            onPlayerClick = { selectedPlayer = it }
                        )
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

    selectedPlayer?.let { pick ->
        PlayerDetailsSheet(
            pick = pick,
            onDismiss = { selectedPlayer = null }
        )
    }
}

@Composable
private fun SquadSummaryCard(
    manager: StandingEntry,
    details: ManagerSquadDetails
) {
    val hasHit = details.transfersCost > 0
    val summary = com.mizajiyoon.fantasy.domain.usecase.CalculateLivePointsUseCase.summarize(
        starters = details.starters,
        bench = details.bench,
        activeChip = details.activeChip
    )
    val hasLiveMinutes = summary.hasLiveMinutes
    val displayGwPoints = if (hasLiveMinutes) summary.starterPoints else details.points
    val displayBenchPoints = if (hasLiveMinutes) summary.benchPoints else details.benchPoints
    val chipLabel = summary.chipLabel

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
                        text = if (hasHit) "سالب -${details.transfersCost} " else "بدون سالب ",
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

            val captainPick = details.starters.firstOrNull { it.isCaptain }
            if (captainPick != null) {
                val ownership = captainPick.player.selectedBy.toDoubleOrNull() ?: 0.0
                val isDifferential = ownership < 15.0
                val isHighOwnership = ownership >= 40.0
                val badgeColor = when {
                    isDifferential -> ElectricCoral
                    isHighOwnership -> SunnyGold
                    else -> SkyBlue
                }
                val riskLabel = when {
                    isDifferential -> "فارق 🔥 (خطر عالٍ ومكافأة ضخمة)"
                    isHighOwnership -> "مملوك بكثرة ⚠️ (تأمين النقاط)"
                    else -> "متوازن"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "خطر الكابتن: ${captainPick.player.name} (${captainPick.player.selectedBy}%)",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = riskLabel,
                        color = badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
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

            // 4-Chip status strip (WC, FH, BB, TC)
            val allChips = listOf(
                "wildcard" to "WC",
                "freehit" to "FH",
                "bboost" to "BB",
                "3xc" to "TC"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allChips.forEach { (key, shortCode) ->
                    val isActiveNow = details.activeChip == key
                    val usedEntry = details.usedChips.lastOrNull { it.name == key }
                    val bgColor = when {
                        isActiveNow -> SunnyGold.copy(alpha = 0.22f)
                        usedEntry != null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                    }
                    val textColor = when {
                        isActiveNow -> SunnyGold
                        usedEntry != null -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val statusText = when {
                        isActiveNow -> "مفعّلة"
                        usedEntry != null -> "GW${usedEntry.event}"
                        else -> "متاحة"
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = shortCode,
                            color = textColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                        Text(
                            text = statusText,
                            color = textColor.copy(alpha = 0.9f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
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
private fun SquadPitchCard(
    starters: List<SquadPlayerPick>,
    onPlayerClick: (SquadPlayerPick) -> Unit
) {
    val gks = starters.filter { it.player.positionType == 1 }
    val defs = starters.filter { it.player.positionType == 2 }
    val mids = starters.filter { it.player.positionType == 3 }
    val fwds = starters.filter { it.player.positionType == 4 }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "التشكيلة الأساسية • اضغط على أي لاعب لتفاصيله",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Card(
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A7D4F))
            ) {
                // Mowed grass stripes + white pitch markings
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val stripeCount = 8
                    val stripeH = h / stripeCount
                    for (i in 0 until stripeCount) {
                        if (i % 2 == 0) {
                            drawRect(
                                color = Color.White.copy(alpha = 0.045f),
                                topLeft = androidx.compose.ui.geometry.Offset(0f, i * stripeH),
                                size = androidx.compose.ui.geometry.Size(w, stripeH)
                            )
                        }
                    }
                    val lineColor = Color.White.copy(alpha = 0.24f)
                    val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    // Outer boundary
                    drawRect(
                        color = lineColor,
                        topLeft = androidx.compose.ui.geometry.Offset(10.dp.toPx(), 10.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(w - 20.dp.toPx(), h - 20.dp.toPx()),
                        style = stroke
                    )
                    // Halfway line
                    drawLine(
                        color = lineColor,
                        start = androidx.compose.ui.geometry.Offset(10.dp.toPx(), h / 2f),
                        end = androidx.compose.ui.geometry.Offset(w - 10.dp.toPx(), h / 2f),
                        strokeWidth = 2.dp.toPx()
                    )
                    // Center circle
                    drawCircle(
                        color = lineColor,
                        radius = w * 0.14f,
                        center = androidx.compose.ui.geometry.Offset(w / 2f, h / 2f),
                        style = stroke
                    )
                    // Top penalty box
                    drawRect(
                        color = lineColor,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.24f, 10.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.13f),
                        style = stroke
                    )
                    // Bottom penalty box
                    drawRect(
                        color = lineColor,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.24f, h - 10.dp.toPx() - h * 0.13f),
                        size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.13f),
                        style = stroke
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (gks.isNotEmpty()) SquadPitchRow(gks, onPlayerClick)
                    if (defs.isNotEmpty()) SquadPitchRow(defs, onPlayerClick)
                    if (mids.isNotEmpty()) SquadPitchRow(mids, onPlayerClick)
                    if (fwds.isNotEmpty()) SquadPitchRow(fwds, onPlayerClick)
                }
            }
        }
    }
}

@Composable
private fun SquadPitchRow(
    picks: List<SquadPlayerPick>,
    onPlayerClick: (SquadPlayerPick) -> Unit
) {
    val isCrowded = picks.size >= 5
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isCrowded) Arrangement.spacedBy(4.dp) else Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        picks.forEach { pick ->
            val borderColor = when {
                pick.isCaptain -> SunnyGold.copy(alpha = 0.85f)
                pick.isViceCaptain -> SkyBlue.copy(alpha = 0.70f)
                else -> Color.White.copy(alpha = 0.24f)
            }
            val cardModifier = if (isCrowded) {
                Modifier.weight(1f)
            } else {
                Modifier.width(78.dp)
            }
            val hasPlayed = pick.minutes > 0
            val displayPts = pick.livePoints * pick.multiplier.coerceAtLeast(1)
            val pillBg = if (hasPlayed) playerPointsBadgeColor(displayPts) else Color.Black.copy(alpha = 0.38f)
            val ptsColor = if (hasPlayed && displayPts >= 10) Color.Black else Color.White
            com.mizajiyoon.fantasy.ui.components.PlayerPitchCard(
                name = pick.player.name,
                pillText = if (hasPlayed) "${formatEnNumber(displayPts)} ن" else "لم يلعب",
                pillBgColor = pillBg,
                pillTextColor = ptsColor,
                onClick = { onPlayerClick(pick) },
                modifier = cardModifier,
                isCaptain = pick.isCaptain,
                isViceCaptain = pick.isViceCaptain,
                nameFontSize = if (isCrowded) 10.sp else 10.5.sp,
                pillFontSize = 10.sp,
                pillFontWeight = if (hasPlayed) FontWeight.ExtraBold else FontWeight.Medium,
                cardBackgroundBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color.Black.copy(alpha = 0.28f)
                    )
                ),
                cardBorderColor = borderColor,
                cardBorderWidth = if (pick.isCaptain) 1.5.dp else 1.dp,
                topStartBadge = if (pick.player.status != "a") {
                    {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pick.player.status == "d") AppColors.GoldAchievement else AppColors.CoralError
                                )
                                .border(BorderStroke(1.dp, Color.Black.copy(alpha = 0.35f)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "!",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black,
                                lineHeight = 9.sp
                            )
                        }
                    }
                } else null,
                jerseyContent = {
                    JerseyIcon(
                        teamShort = pick.player.teamShort,
                        isGoalkeeper = pick.player.positionType == 1,
                        size = if (isCrowded) 34.dp else 38.dp
                    )
                }
            )
        }
    }
}

@Composable
private fun SquadBenchCard(
    bench: List<SquadPlayerPick>,
    onPlayerClick: (SquadPlayerPick) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "الدكة (الاحتياط) ",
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
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onPlayerClick(pick) }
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
                    text = "انتقالات الجولة ",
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "خروج",
                                color = ElectricCoral,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                            Text(
                                text = t.playerOut?.name ?: "لاعب",
                                color = ElectricCoral,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "انتقال",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "دخول",
                                color = VibrantEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                            Text(
                                text = t.playerIn?.name ?: "لاعب",
                                color = VibrantEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerDetailsSheet(
    pick: SquadPlayerPick,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val p = pick.player
    val liveTotal = pick.livePoints * pick.multiplier.coerceAtLeast(1)
    val chanceSuffix = p.chanceOfPlaying?.let { " ($it%)" }.orEmpty()
    val statusInfo = when (p.status) {
        "a" -> "متاح للعب" to AppColors.EmeraldPositive
        "d" -> "مشكوك$chanceSuffix" to AppColors.GoldAchievement
        "i" -> "مصاب$chanceSuffix" to AppColors.CoralError
        "s" -> "موقوف" to AppColors.CoralError
        else -> "غير متاح" to AppColors.CoralError
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val stats = pick.liveStats
            val playedBadge = when {
                pick.minutes > 0 -> "شارك ${pick.minutes} د " to VibrantEmerald
                pick.position > 11 -> "دكة (احتياط) " to SunnyGold
                else -> "دكة / لم يشارك " to ElectricCoral
            }

            // Hero Header with Jersey + Name + Large GW Points Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                JerseyIcon(
                    teamShort = p.teamShort,
                    isGoalkeeper = p.positionType == 1,
                    size = 54.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = p.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (pick.isCaptain) {
                            Text(
                                text = "C×${pick.multiplier}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunnyGold
                            )
                        } else if (pick.isViceCaptain) {
                            Text(
                                text = "V",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SkyBlue
                            )
                        }
                    }
                    Text(
                        text = "${teamNameAr(p.teamShort)} • ${p.positionLabel} • الموسم ${p.totalPoints} ن",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val ptsAccent = if (pick.minutes > 0) playerPointsBadgeColor(liveTotal) else AppColors.NeutralSlate
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(ptsAccent.copy(alpha = 0.14f))
                        .border(BorderStroke(1.5.dp, ptsAccent), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (pick.minutes > 0) "${formatEnNumber(liveTotal)} ن" else "—",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        style = tabularTextStyle(),
                        color = ptsAccent
                    )
                }
            }

            // Compact side-by-side status pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(statusInfo.second.copy(alpha = 0.14f))
                        .padding(vertical = 6.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = statusInfo.first,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusInfo.second,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(playedBadge.second.copy(alpha = 0.14f))
                        .padding(vertical = 6.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = playedBadge.first,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = playedBadge.second,
                        maxLines = 1
                    )
                }
            }

            // Single grouped card for Current Gameweek Match Stats
            AppInnerCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "إحصاءات مباراة الجولة",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (pick.minutes > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniMetricBox("أهداف", formatEnNumber(stats.goalsScored), AppColors.EmeraldPositive, Modifier.weight(1f))
                            MiniMetricBox("أسيست", formatEnNumber(stats.assists), SkyBlue, Modifier.weight(1f))
                            MiniMetricBox("بونص", formatEnNumber(stats.bonus), AppColors.GoldAchievement, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniMetricBox("دقائق", "${formatEnNumber(pick.minutes)}'", SkyBlue, Modifier.weight(1f))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                CardIconPair(yellowCards = stats.yellowCards, redCards = stats.redCards)
                                Text("بطاقات", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            MiniMetricBox(
                                if (p.positionType == 1) "تصديات" else "كلين شيت",
                                formatEnNumber(if (p.positionType == 1) stats.saves else stats.cleanSheets),
                                AppColors.EmeraldPositive,
                                Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val defContrib = if (stats.defensiveContribution > 0) {
                            stats.defensiveContribution
                        } else {
                            stats.clearancesBlocksInterceptions + stats.tackles
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when (p.positionType) {
                                1 -> {
                                    MiniMetricBox("صد جزاء", formatEnNumber(stats.penaltiesSaved), SunnyGold, Modifier.weight(1f))
                                    MiniMetricBox("كلين شيت", formatEnNumber(stats.cleanSheets), AppColors.EmeraldPositive, Modifier.weight(1f))
                                    MiniMetricBox("استخلاص", formatEnNumber(stats.recoveries), SkyBlue, Modifier.weight(1f))
                                }
                                2 -> {
                                    MiniMetricBox("مساهمات دفاعية", formatEnNumber(defContrib), Color(0xFFE11D2A), Modifier.weight(1f))
                                    MiniMetricBox("افتكاكات", formatEnNumber(stats.tackles), SkyBlue, Modifier.weight(1f))
                                    MiniMetricBox("استخلاص", formatEnNumber(stats.recoveries), SunnyGold, Modifier.weight(1f))
                                }
                                3 -> {
                                    MiniMetricBox("مساهمات دفاعية", formatEnNumber(defContrib), Color(0xFFE11D2A), Modifier.weight(1f))
                                    MiniMetricBox("افتكاكات", formatEnNumber(stats.tackles), SkyBlue, Modifier.weight(1f))
                                    MiniMetricBox("xG", stats.expectedGoals, SunnyGold, Modifier.weight(1f))
                                }
                                else -> {
                                    MiniMetricBox("xG متوقع", stats.expectedGoals, Color(0xFFE11D2A), Modifier.weight(1f))
                                    MiniMetricBox("افتكاكات", formatEnNumber(stats.tackles), SkyBlue, Modifier.weight(1f))
                                    MiniMetricBox("استخلاص", formatEnNumber(stats.recoveries), SunnyGold, Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "لا توجد إحصاءات مشاركة في هذه الجولة",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }

            // Compact 3-column market row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniMetricBox("السعر", "£${p.price}m", VibrantEmerald, Modifier.weight(1f))
                MiniMetricBox("الفورم", "${p.form}", SkyBlue, Modifier.weight(1f))
                MiniMetricBox("الملكية", "${p.selectedBy}%", SunnyGold, Modifier.weight(1f))
            }
        }
    }
}
