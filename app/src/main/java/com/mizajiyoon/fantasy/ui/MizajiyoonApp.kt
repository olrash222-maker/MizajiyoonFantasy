package com.mizajiyoon.fantasy.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mizajiyoon.fantasy.BuildConfig
import com.mizajiyoon.fantasy.R
import com.mizajiyoon.fantasy.data.FplEvent
import com.mizajiyoon.fantasy.data.LeagueAward
import com.mizajiyoon.fantasy.data.ScoutPlayer
import com.mizajiyoon.fantasy.data.StandingEntry
import com.mizajiyoon.fantasy.ui.theme.AppBackground
import com.mizajiyoon.fantasy.ui.theme.CardSurface
import com.mizajiyoon.fantasy.ui.theme.CardSurfaceTint
import com.mizajiyoon.fantasy.ui.theme.DeepTeal
import com.mizajiyoon.fantasy.ui.theme.ElectricCoral
import com.mizajiyoon.fantasy.ui.theme.RoyalPurple
import com.mizajiyoon.fantasy.ui.theme.SkyBlue
import com.mizajiyoon.fantasy.ui.theme.SunnyGold
import com.mizajiyoon.fantasy.ui.theme.TextPrimary
import com.mizajiyoon.fantasy.ui.theme.TextSecondary
import com.mizajiyoon.fantasy.ui.theme.VibrantEmerald
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MizajiyoonApp(viewModel: LeagueViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddManagerDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.league_logo),
                            contentDescription = "شعار دوري فانتازي المزاجيين",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = state.leagueName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.currentEvent?.let {
                                    "الجولة ${it.id} • كود الدوري: ${BuildConfig.LEAGUE_ID}"
                                } ?: "كود الدوري: ${BuildConfig.LEAGUE_ID}",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "تحديث",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VibrantEmerald
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddManagerDialog = true },
                containerColor = SunnyGold,
                contentColor = Color(0xFF2B1E00),
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("مدرب جديد", fontWeight = FontWeight.Bold) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CardSurface,
                tonalElevation = 8.dp
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VibrantEmerald,
                    selectedTextColor = VibrantEmerald,
                    indicatorColor = CardSurfaceTint,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Leaderboard, contentDescription = null) },
                    label = { Text("الترتيب", fontSize = 11.sp) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                    label = { Text("الجولة", fontSize = 11.sp) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { Text("الكشّاف", fontSize = 11.sp) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.CompareArrows, contentDescription = null) },
                    label = { Text("1v1", fontSize = 11.sp) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null) },
                    label = { Text("الجوائز", fontSize = 11.sp) },
                    colors = navColors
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
                        color = VibrantEmerald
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
                            color = ElectricCoral,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.refresh() },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantEmerald)
                        ) {
                            Text("إعادة المحاولة")
                        }
                    }
                }

                else -> {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            val direction = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(animationSpec = tween(280)) { width -> width / 3 * direction } +
                                fadeIn(animationSpec = tween(240))) togetherWith
                                (slideOutHorizontally(animationSpec = tween(220)) { width -> -width / 3 * direction } +
                                    fadeOut(animationSpec = tween(180)))
                        },
                        label = "smart_tab_transition"
                    ) { tab ->
                        when (tab) {
                            0 -> StandingsTab(state.standings)
                            1 -> GameweekTab(state.currentEvent, state.nextEvent, state.standings)
                            2 -> ScoutTab(state.scoutPlayers)
                            3 -> CompareTab(
                                standings = state.standings,
                                first = state.firstManager,
                                second = state.secondManager,
                                onSelectFirst = viewModel::selectFirstManager,
                                onSelectSecond = viewModel::selectSecondManager
                            )
                            4 -> AwardsTab(state.awards)
                        }
                    }
                }
            }
        }
    }

    if (showAddManagerDialog) {
        AddManagerDialog(onDismiss = { showAddManagerDialog = false })
    }
}

@Composable
private fun AddManagerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val leagueCode = BuildConfig.LEAGUE_ID.toString()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = {
            Text(
                text = "إضافة مدرب جديد للدوري 🎉",
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "شارك كود دوري فانتازي المزاجيين مع صاحبك حتى ينضم مباشرة:",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurfaceTint)
                        .clickable {
                            clipboard.setText(AnnotatedString(leagueCode))
                            Toast.makeText(context, "تم نسخ كود الدوري!", Toast.LENGTH_SHORT).show()
                        }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = leagueCode,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepTeal
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "نسخ",
                            tint = DeepTeal
                        )
                    }
                }
                Text(
                    text = "الخطوة: يفتح موقع أو تطبيق FPL ← Leagues ← Join a League ← يدخل الكود أعلاه.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://fantasy.premierleague.com/leagues"))
                    context.startActivity(intent)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = VibrantEmerald)
            ) {
                Text("فتح موقع FPL")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun StandingsTab(standings: List<StandingEntry>) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        standings.firstOrNull()?.let { leader ->
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(VibrantEmerald, DeepTeal)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "👑", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "متصدر المزاجيين",
                                    color = SunnyGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = leader.entryName,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                            Text(
                                text = "${leader.total} ن",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            )
                        }
                    }
                }
            }
        }

        items(standings, key = { it.entry }) { item ->
            StandingRow(item)
        }
    }
}

@Composable
private fun StandingRow(entry: StandingEntry) {
    val badgeColor = when (entry.rank) {
        1 -> SunnyGold
        2 -> VibrantEmerald
        3 -> SkyBlue
        else -> DeepTeal
    }
    val deltaText = when {
        entry.rankDelta > 0 -> "▲ +${entry.rankDelta}"
        entry.rankDelta < 0 -> "▼ ${entry.rankDelta}"
        else -> "—"
    }
    val deltaColor = when {
        entry.rankDelta > 0 -> VibrantEmerald
        entry.rankDelta < 0 -> ElectricCoral
        else -> TextSecondary
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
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
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${entry.rank}",
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.entryName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary,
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
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.total}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = DeepTeal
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = current?.name ?: "الجولة الحالية",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepTeal
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge("معدل الدوري", "$average", SkyBlue)
                        StatBadge("أعلى نقاط", "$topScore", VibrantEmerald)
                        StatBadge("أقل نقاط", "$lowScore", ElectricCoral)
                    }
                }
            }
        }

        next?.let { event ->
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(RoyalPurple, SkyBlue)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Text(
                                text = "⏳ الديدلاين القادم (${event.name})",
                                fontWeight = FontWeight.Bold,
                                color = SunnyGold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = formatSudanTime(event.deadlineTime),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "بتوقيت السودان (الخرطوم • CAT)",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatSudanTime(isoUtc: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(isoUtc) ?: return isoUtc
        val sudanFormatter = SimpleDateFormat("EEEE d MMM • hh:mm a", Locale("ar", "SD")).apply {
            timeZone = TimeZone.getTimeZone("Africa/Khartoum")
        }
        sudanFormatter.format(date)
    } catch (_: Exception) {
        isoUtc.replace("T", " ").replace("Z", " UTC")
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextPrimary
        )
    }
}

@Composable
private fun ScoutTab(players: List<ScoutPlayer>) {
    var selectedPos by remember { mutableIntStateOf(0) } // 0 = all
    var sortBy by remember { mutableIntStateOf(0) } // 0 = form, 1 = total points

    val filtered = remember(players, selectedPos, sortBy) {
        val posFiltered = if (selectedPos == 0) players else players.filter { it.positionType == selectedPos }
        when (sortBy) {
            1 -> posFiltered.sortedByDescending { it.totalPoints }
            else -> posFiltered.sortedByDescending { it.form }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val positions = listOf(0 to "الكل", 1 to "حارس", 2 to "مدافع", 3 to "وسط", 4 to "هجوم")
            positions.forEach { (id, label) ->
                FilterChip(
                    selected = selectedPos == id,
                    onClick = { selectedPos = id },
                    label = { Text(label, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VibrantEmerald,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ترتيب حسب:", fontSize = 12.sp, color = TextSecondary)
            FilterChip(
                selected = sortBy == 0,
                onClick = { sortBy = 0 },
                label = { Text("الفورمة 🔥", fontSize = 12.sp) }
            )
            FilterChip(
                selected = sortBy == 1,
                onClick = { sortBy = 1 },
                label = { Text("إجمالي النقاط ⭐", fontSize = 12.sp) }
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered.take(30), key = { it.id }) { player ->
                ScoutPlayerRow(player)
            }
        }
    }
}

@Composable
private fun ScoutPlayerRow(player: ScoutPlayer) {
    val posColor = when (player.positionType) {
        1 -> SunnyGold
        2 -> SkyBlue
        3 -> VibrantEmerald
        4 -> ElectricCoral
        else -> DeepTeal
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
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
                    .clip(RoundedCornerShape(10.dp))
                    .background(posColor.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = player.positionLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = posColor
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${player.name} (${player.teamShort})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "السعر: £${player.price}m • الملكية: ${player.selectedBy}%",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "فورمة ${player.form}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = VibrantEmerald
                )
                Text(
                    text = "${player.totalPoints} نقطة",
                    fontSize = 12.sp,
                    color = DeepTeal
                )
            }
        }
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
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardSurfaceTint)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = summary,
                            color = DeepTeal,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
                color = DeepTeal,
                fontWeight = FontWeight.SemiBold,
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
        Text(text = leftValue, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = VibrantEmerald)
        Text(text = label, fontSize = 13.sp, color = TextSecondary)
        Text(text = rightValue, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = RoyalPurple)
    }
}

@Composable
private fun AwardsTab(awards: List<LeagueAward>) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(awards) { award ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = award.emoji, fontSize = 34.sp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = award.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = DeepTeal
                        )
                        Text(
                            text = award.entry.entryName,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = award.subtitle,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = award.highlightValue,
                        fontWeight = FontWeight.ExtraBold,
                        color = VibrantEmerald
                    )
                }
            }
        }
    }
}
