package com.mizajiyoon.fantasy.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.mizajiyoon.fantasy.R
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mizajiyoon.fantasy.data.FplEvent
import com.mizajiyoon.fantasy.data.LeagueAward
import com.mizajiyoon.fantasy.data.StandingEntry
import com.mizajiyoon.fantasy.ui.theme.CardSurface
import com.mizajiyoon.fantasy.ui.theme.CardSurfaceElevated
import com.mizajiyoon.fantasy.ui.theme.DangerRed
import com.mizajiyoon.fantasy.ui.theme.GoldAccent
import com.mizajiyoon.fantasy.ui.theme.PitchDark
import com.mizajiyoon.fantasy.ui.theme.PitchGreen
import com.mizajiyoon.fantasy.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MizajiyoonApp(viewModel: LeagueViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = PitchDark,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.league_logo),
                            contentDescription = "شعار دوري فانتازي المزاجيين",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = state.leagueName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            state.currentEvent?.let {
                                Text(
                                    text = "الجولة الحالية: ${it.id} • ID: 1020946",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "تحديث",
                            tint = PitchGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CardSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = CardSurface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Leaderboard, contentDescription = null) },
                    label = { Text("الترتيب") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                    label = { Text("الجولة") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.CompareArrows, contentDescription = null) },
                    label = { Text("1v1") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null) },
                    label = { Text("الجوائز") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PitchGreen
                    )
                }

                state.error != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.error ?: "",
                            color = DangerRed
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.refresh() }) {
                            Text("إعادة المحاولة")
                        }
                    }
                }

                else -> {
                    when (selectedTab) {
                        0 -> StandingsTab(state.standings)
                        1 -> GameweekTab(state.currentEvent, state.nextEvent, state.standings)
                        2 -> CompareTab(
                            standings = state.standings,
                            first = state.firstManager,
                            second = state.secondManager,
                            onSelectFirst = viewModel::selectFirstManager,
                            onSelectSecond = viewModel::selectSecondManager
                        )
                        3 -> AwardsTab(state.awards)
                    }
                }
            }
        }
    }
}

@Composable
private fun StandingsTab(standings: List<StandingEntry>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(standings, key = { it.entry }) { item ->
            StandingRow(item)
        }
    }
}

@Composable
private fun StandingRow(entry: StandingEntry) {
    val rankColor = when (entry.rank) {
        1 -> GoldAccent
        2 -> PitchGreen
        3 -> TextSecondary
        else -> CardSurfaceElevated
    }
    val deltaText = when {
        entry.rankDelta > 0 -> "▲ +${entry.rankDelta}"
        entry.rankDelta < 0 -> "▼ ${entry.rankDelta}"
        else -> "—"
    }
    val deltaColor = when {
        entry.rankDelta > 0 -> PitchGreen
        entry.rankDelta < 0 -> DangerRed
        else -> TextSecondary
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${entry.rank}",
                    fontWeight = FontWeight.Bold,
                    color = rankColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.entryName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = entry.playerName,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = deltaText,
                        fontSize = 12.sp,
                        color = deltaColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.total}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = PitchGreen
                )
                Text(
                    text = "الجولة: ${entry.eventTotal}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun GameweekTab(
    current: FplEvent?,
    next: FplEvent?,
    standings: List<StandingEntry>
) {
    val average = if (standings.isNotEmpty()) {
        standings.sumOf { it.eventTotal } / standings.size
    } else 0
    val topScore = standings.maxOfOrNull { it.eventTotal } ?: 0
    val lowScore = standings.minOfOrNull { it.eventTotal } ?: 0

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = current?.name ?: "الجولة الحالية",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PitchGreen
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge("معدل الدوري", "$average")
                        StatBadge("أعلى نقاط", "$topScore")
                        StatBadge("أقل نقاط", "$lowScore")
                    }
                }
            }
        }

        next?.let { event ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceElevated),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "الديدلاين القادم: ${event.name}",
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = event.deadlineTime.replace("T", "  ").replace("Z", " UTC"),
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary
        )
    }
}

@Composable
private fun CompareTab(
    standings: List<StandingEntry>,
    first: StandingEntry?,
    second: StandingEntry?,
    onSelectFirst: (StandingEntry) -> Unit,
    onSelectSecond: (StandingEntry) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ManagerSelector("الفريق الأول", first, standings, onSelectFirst)
        ManagerSelector("الفريق الثاني", second, standings, onSelectSecond)

        if (first != null && second != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CompareRow("إجمالي النقاط", "${first.total}", "${second.total}")
                    CompareRow("نقاط الجولة", "${first.eventTotal}", "${second.eventTotal}")
                    CompareRow("الترتيب", "#${first.rank}", "#${second.rank}")
                    val diff = first.total - second.total
                    val summary = when {
                        diff > 0 -> "${first.entryName} متفوق بفارق +$diff نقطة"
                        diff < 0 -> "${second.entryName} متفوق بفارق +${-diff} نقطة"
                        else -> "تعادل تام!"
                    }
                    Text(
                        text = summary,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun ManagerSelector(
    label: String,
    selected: StandingEntry?,
    options: List<StandingEntry>,
    onSelect: (StandingEntry) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "$label: ${selected?.entryName ?: "اختر فريقاً"}",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text("${option.rank}. ${option.entryName}") },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CompareRow(label: String, leftValue: String, rightValue: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = leftValue, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PitchGreen)
        Text(text = label, fontSize = 13.sp, color = TextSecondary)
        Text(text = rightValue, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PitchGreen)
    }
}

@Composable
private fun AwardsTab(awards: List<LeagueAward>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(awards) { award ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = award.emoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = award.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GoldAccent
                        )
                        Text(
                            text = award.entry.entryName,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = award.subtitle,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = award.highlightValue,
                        fontWeight = FontWeight.Bold,
                        color = PitchGreen
                    )
                }
            }
        }
    }
}
