package com.mizajiyoon.fantasy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import com.mizajiyoon.fantasy.ui.components.isAppDarkTheme
import com.mizajiyoon.fantasy.ui.components.tabularTextStyle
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.data.FixtureDisplayItem
import com.mizajiyoon.fantasy.data.teamNameAr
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
    var selectedFixture by remember { mutableStateOf<FixtureDisplayItem?>(null) }
    var liveOnly by remember { mutableStateOf(false) }

    val matches = remember(fixtures, selectedEvent, liveOnly) {
        if (liveOnly) {
            fixtures.filter { it.started && !it.finished && !it.finishedProvisional }
        } else {
            fixtures.filter { it.event == selectedEvent }
        }
    }

    val gwScrollState = rememberScrollState()
    androidx.compose.runtime.LaunchedEffect(events, selectedEvent) {
        val idx = events.indexOf(selectedEvent)
        if (idx > 1) {
            gwScrollState.animateScrollTo(((idx - 1) * 190).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal GW1..GW38 selector + Live Only chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(gwScrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = liveOnly,
                onClick = { liveOnly = !liveOnly },
                label = {
                    Text(
                        text = "مباشر فقط",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricCoral,
                    selectedLabelColor = Color.White,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = ElectricCoral
                )
            )
            events.forEach { gw ->
                val isSelected = !liveOnly && gw == selectedEvent
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        liveOnly = false
                        selectedEvent = gw
                    },
                    label = {
                        Text(
                            text = "GW$gw",
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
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
                    FixtureMatchCard(
                        fixture = fixture,
                        onClick = { selectedFixture = fixture }
                    )
                }
            }
        }
    }

    selectedFixture?.let { match ->
        MatchDetailsSheet(
            fixture = match,
            onDismiss = { selectedFixture = null }
        )
    }
}

@Composable
private fun FixtureMatchCard(
    fixture: FixtureDisplayItem,
    onClick: () -> Unit
) {
    val isFinished = fixture.finished || fixture.finishedProvisional
    val isLive = fixture.started && !isFinished
    val statusText = when {
        isLive -> "مباشر ${fixture.minutes}'"
        isFinished -> "انتهت"
        else -> formatFixtureKickoffSudan(fixture.kickoffTime)
    }
    val statusColor = when {
        isLive -> ElectricCoral
        isFinished -> VibrantEmerald
        else -> SkyBlue
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
                    Column {
                        Text(
                            text = teamNameAr(fixture.homeShort),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = null,
                                tint = VibrantEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "على أرضه",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = VibrantEmerald
                            )
                        }
                    }
                }

                // Score or VS (BiDi-safe 3-element Row)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isLive -> ElectricCoral.copy(alpha = 0.16f)
                                isFinished -> MaterialTheme.colorScheme.surfaceVariant
                                else -> SunnyGold.copy(alpha = 0.18f)
                            }
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val scoreColor = when {
                        isLive -> ElectricCoral
                        isFinished -> MaterialTheme.colorScheme.onSurface
                        else -> SunnyGold
                    }
                    if (fixture.homeScore != null && fixture.awayScore != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = com.mizajiyoon.fantasy.ui.components.formatEnNumber(fixture.homeScore),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                style = com.mizajiyoon.fantasy.ui.components.tabularTextStyle(),
                                color = scoreColor
                            )
                            Text(
                                text = "-",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = scoreColor.copy(alpha = 0.7f)
                            )
                            Text(
                                text = com.mizajiyoon.fantasy.ui.components.formatEnNumber(fixture.awayScore),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                style = com.mizajiyoon.fantasy.ui.components.tabularTextStyle(),
                                color = scoreColor
                            )
                        }
                    } else {
                        Text(
                            text = "VS",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = scoreColor
                        )
                    }
                }

                // Away team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = teamNameAr(fixture.awayShort),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "خارج أرضه",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SkyBlue
                            )
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Filled.Flight,
                                contentDescription = null,
                                tint = SkyBlue,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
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
            if (!fixture.started && !isFinished) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FdrBadge(difficulty = fixture.homeDifficulty)
                    FdrBadge(difficulty = fixture.awayDifficulty)
                }
            }
        }
    }
}

@Composable
private fun FdrBadge(difficulty: Int) {
    val (label, bgColor) = when (difficulty) {
        1, 2 -> "سهل ($difficulty)" to VibrantEmerald
        3 -> "متوسط ($difficulty)" to SunnyGold
        4 -> "صعب ($difficulty)" to com.mizajiyoon.fantasy.ui.components.AppColors.DifficultyHard
        else -> "نار ($difficulty)" to ElectricCoral
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = bgColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MatchDetailsSheet(
    fixture: FixtureDisplayItem,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isFinished = fixture.finished || fixture.finishedProvisional
    val isLive = fixture.started && !isFinished

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "تفاصيل المباراة • الجولة ${fixture.event}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // Scoreboard header
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        JerseyIcon(teamShort = fixture.homeShort, size = 48.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = teamNameAr(fixture.homeShort),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val detailScoreColor = if (isLive) ElectricCoral else MaterialTheme.colorScheme.onSurface
                        if (!fixture.started && !isFinished) {
                            Text(
                                text = "VS",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = com.mizajiyoon.fantasy.ui.components.formatEnNumber(fixture.homeScore ?: 0),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp,
                                    style = com.mizajiyoon.fantasy.ui.components.tabularTextStyle(),
                                    color = detailScoreColor
                                )
                                Text(
                                    text = "-",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = detailScoreColor.copy(alpha = 0.65f)
                                )
                                Text(
                                    text = com.mizajiyoon.fantasy.ui.components.formatEnNumber(fixture.awayScore ?: 0),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp,
                                    style = com.mizajiyoon.fantasy.ui.components.tabularTextStyle(),
                                    color = detailScoreColor
                                )
                            }
                        }
                        val statusLabel = when {
                            isLive -> "مباشر ${fixture.minutes}'"
                            isFinished -> "انتهت"
                            else -> "لم تبدأ بعد"
                        }
                        val statusColor = when {
                            isLive -> ElectricCoral
                            isFinished -> VibrantEmerald
                            else -> SkyBlue
                        }
                        Text(
                            text = statusLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                        val stadium = com.mizajiyoon.fantasy.data.stadiumNameAr(fixture.homeShort)
                        if (stadium != null) {
                            Text(
                                text = "🏟️ $stadium",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        JerseyIcon(teamShort = fixture.awayShort, size = 48.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = teamNameAr(fixture.awayShort),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            var detailTab by remember(fixture.id) { mutableStateOf(if (!fixture.started && !isFinished) 1 else 0) }
            var lineups by remember(fixture.id) { mutableStateOf<com.mizajiyoon.fantasy.data.MatchOfficialLineups?>(null) }
            var isLoadingLineups by remember(fixture.id) { mutableStateOf(false) }
            var lineupAttempted by remember(fixture.id) { mutableStateOf(false) }

            androidx.compose.runtime.LaunchedEffect(detailTab, fixture.homeShort, fixture.awayShort) {
                if (detailTab == 1 && !lineupAttempted) {
                    isLoadingLineups = true
                    lineups = com.mizajiyoon.fantasy.data.LineupRepository.fetchOfficialLineups(
                        homeShort = fixture.homeShort,
                        awayShort = fixture.awayShort,
                        kickoffTimeIso = fixture.kickoffTime
                    )
                    isLoadingLineups = false
                    lineupAttempted = true
                }
            }

            // Segmented Control: Live Events vs Official Lineup
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("الأحداث المباشرة", "التشكيلة الرسمية").forEachIndexed { idx, label ->
                    val selected = detailTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { detailTab = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (detailTab == 0) {
                MatchStatBlock(
                    title = "مسجّلو الأهداف",
                    icon = androidx.compose.material.icons.Icons.Filled.SportsSoccer,
                    homeTeam = teamNameAr(fixture.homeShort),
                    awayTeam = teamNameAr(fixture.awayShort),
                    homeItems = fixture.goalsHome,
                    awayItems = fixture.goalsAway,
                    accent = VibrantEmerald
                )

                MatchStatBlock(
                    title = "صنّاع الأهداف (الأسيست)",
                    icon = androidx.compose.material.icons.Icons.Filled.AutoAwesome,
                    homeTeam = teamNameAr(fixture.homeShort),
                    awayTeam = teamNameAr(fixture.awayShort),
                    homeItems = fixture.assistsHome,
                    awayItems = fixture.assistsAway,
                    accent = SkyBlue
                )

                MatchStatBlock(
                    title = "نقاط البونص",
                    icon = androidx.compose.material.icons.Icons.Filled.Star,
                    homeTeam = teamNameAr(fixture.homeShort),
                    awayTeam = teamNameAr(fixture.awayShort),
                    homeItems = fixture.bonusHome,
                    awayItems = fixture.bonusAway,
                    accent = SunnyGold
                )
            } else {
                when {
                    isLoadingLineups -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    lineups == null -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "التشكيلة الرسمية غير معلنة بعد",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "تظهر تلقائياً عند إعلان الفرق قبل المباراة بحوالي 60 دقيقة.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    else -> {
                        val data = lineups!!
                        val homeTitle = buildString {
                            append(teamNameAr(fixture.homeShort))
                            if (data.home.formation.isNotBlank()) append(" (${data.home.formation})")
                        }
                        val awayTitle = buildString {
                            append(teamNameAr(fixture.awayShort))
                            if (data.away.formation.isNotBlank()) append(" (${data.away.formation})")
                        }
                        MatchStatBlock(
                            title = "التشكيلة الأساسية",
                            icon = androidx.compose.material.icons.Icons.Filled.SportsSoccer,
                            homeTeam = homeTitle,
                            awayTeam = awayTitle,
                            homeItems = data.home.starters.map { p ->
                                val arName = com.mizajiyoon.fantasy.data.playerNameAr(p.name)
                                if (p.jersey.isNotBlank()) "#${p.jersey} $arName" else arName
                            },
                            awayItems = data.away.starters.map { p ->
                                val arName = com.mizajiyoon.fantasy.data.playerNameAr(p.name)
                                if (p.jersey.isNotBlank()) "#${p.jersey} $arName" else arName
                            },
                            accent = VibrantEmerald
                        )
                        if (data.home.bench.isNotEmpty() || data.away.bench.isNotEmpty()) {
                            MatchStatBlock(
                                title = "البدلاء (الدكة)",
                                icon = androidx.compose.material.icons.Icons.Filled.AutoAwesome,
                                homeTeam = teamNameAr(fixture.homeShort),
                                awayTeam = teamNameAr(fixture.awayShort),
                                homeItems = data.home.bench.map { p ->
                                    val arName = com.mizajiyoon.fantasy.data.playerNameAr(p.name)
                                    if (p.jersey.isNotBlank()) "#${p.jersey} $arName" else arName
                                },
                                awayItems = data.away.bench.map { p ->
                                    val arName = com.mizajiyoon.fantasy.data.playerNameAr(p.name)
                                    if (p.jersey.isNotBlank()) "#${p.jersey} $arName" else arName
                                },
                                accent = SkyBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchStatBlock(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    homeTeam: String,
    awayTeam: String,
    homeItems: List<String>,
    awayItems: List<String>,
    accent: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (icon != null) {
                    androidx.compose.material3.Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accent
                )
            }
            if (homeItems.isEmpty() && awayItems.isEmpty()) {
                Text(
                    text = "لا توجد بيانات مسجّلة",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = homeTeam,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (homeItems.isEmpty()) {
                            Text("—", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            homeItems.forEach { name ->
                                Text(
                                    text = "• $name",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = awayTeam,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (awayItems.isEmpty()) {
                            Text("—", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            awayItems.forEach { name ->
                                Text(
                                    text = "• $name",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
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
