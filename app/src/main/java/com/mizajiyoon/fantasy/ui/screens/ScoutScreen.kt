package com.mizajiyoon.fantasy.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import com.mizajiyoon.fantasy.ui.components.AppCard
import com.mizajiyoon.fantasy.ui.components.AppColors
import com.mizajiyoon.fantasy.ui.components.AppInnerCard
import com.mizajiyoon.fantasy.ui.components.AppShapes
import com.mizajiyoon.fantasy.ui.components.AvatarWithBadge
import com.mizajiyoon.fantasy.ui.components.LiveDot
import com.mizajiyoon.fantasy.ui.components.formatEnDecimal
import com.mizajiyoon.fantasy.ui.components.formatEnNumber
import com.mizajiyoon.fantasy.ui.components.formatEnTime
import com.mizajiyoon.fantasy.ui.components.tabularTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import com.mizajiyoon.fantasy.data.teamNameAr
import com.mizajiyoon.fantasy.ui.components.shareBitmapAsPng
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mizajiyoon.fantasy.BuildConfig
import com.mizajiyoon.fantasy.R
import com.mizajiyoon.fantasy.data.FixtureDisplayItem
import com.mizajiyoon.fantasy.data.FplEvent
import com.mizajiyoon.fantasy.data.LeagueAward
import com.mizajiyoon.fantasy.data.LeagueConfig
import com.mizajiyoon.fantasy.data.ScoutPlayer
import com.mizajiyoon.fantasy.data.SmartLineup
import com.mizajiyoon.fantasy.data.StandingEntry
import com.mizajiyoon.fantasy.ui.theme.DeepTeal
import com.mizajiyoon.fantasy.ui.theme.ElectricCoral
import com.mizajiyoon.fantasy.ui.theme.MizajiyoonTheme
import com.mizajiyoon.fantasy.ui.theme.RoyalPurple
import com.mizajiyoon.fantasy.ui.theme.SkyBlue
import com.mizajiyoon.fantasy.ui.theme.SunnyGold
import com.mizajiyoon.fantasy.ui.theme.VibrantEmerald
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

import com.mizajiyoon.fantasy.ui.FixturesSection
import com.mizajiyoon.fantasy.ui.JerseyIcon

@Composable
fun ScoutScreen(
    players: List<ScoutPlayer>,
    smartLineup: SmartLineup?,
    captainNote: String
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Smart Lineup Pitch, 1 = All Players List
    var selectedPos by remember { mutableIntStateOf(0) }
    var sortBy by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showScoutInfo by remember { mutableStateOf(false) }

    val filtered = remember(players, selectedPos, sortBy, searchQuery) {
        val posFiltered = if (selectedPos == 0) players else players.filter { it.positionType == selectedPos }
        val q = searchQuery.trim().lowercase()
        val queryFiltered = if (q.isEmpty()) posFiltered else posFiltered.filter {
            it.name.lowercase().contains(q) || it.teamShort.lowercase().contains(q)
        }
        when (sortBy) {
            1 -> queryFiltered.sortedByDescending { it.totalPoints }
            else -> queryFiltered.sortedByDescending { it.form }
        }
    }

    if (showScoutInfo) {
        AlertDialog(
            onDismissRequest = { showScoutInfo = false },
            title = { Text("كيف يعمل تقييم الكشاف؟", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "• تقييم اللاعب يعتمد على الفورمة الحالية (Form)، والنقاط المتوقعة للجولة القادمة (xP)، ومجموع النقاط.\n" +
                        "• الأسعار تُعرض بالمليون (£) وفق آخر تحديث من FPL الرسمي.\n" +
                        "• تُؤخذ سهولة/صعوبة الخصوم ومشاركتهم في الجولات القادمة بعين الاعتبار عند اقتراح التشكيلة الذكية.",
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showScoutInfo = false }) {
                    Text("حسناً")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = { Text("التشكيلة الذكية ", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VibrantEmerald,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = { Text("أفضل اللاعبين ", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DeepTeal,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { showScoutInfo = true },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "معلومات التقييم",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (mode == 0 && smartLineup != null) {
            SmartLineupPitchView(smartLineup, captainNote)
        } else {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("ابحث باسم اللاعب أو النادي (مثل: ARS)...") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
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
                Text("ترتيب حسب:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FilterChip(
                    selected = sortBy == 0,
                    onClick = { sortBy = 0 },
                    label = { Text("الفورمة ", fontSize = 12.sp) }
                )
                FilterChip(
                    selected = sortBy == 1,
                    onClick = { sortBy = 1 },
                    label = { Text("إجمالي النقاط ", fontSize = 12.sp) }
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartLineupPitchView(lineup: SmartLineup, captainNote: String) {
    var selectedSmartPlayer by remember { mutableStateOf<ScoutPlayer?>(null) }
    val squadCost = if (lineup.totalSquadCost > 0.0) lineup.totalSquadCost else lineup.totalCost
    val bank = (100.0 - squadCost).coerceAtLeast(0.0)
    val avgRating = if (lineup.averageRating > 0.0) lineup.averageRating else {
        (listOfNotNull(lineup.gk) + lineup.defenders + lineup.midfielders + lineup.forwards)
            .takeIf { it.isNotEmpty() }
            ?.map { it.smartRating }
            ?.average() ?: 0.0
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top 3 summary pills: £XX.Xm / £100.0m | البنك £X.Xm |  التقييم X.X/10
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(1.dp, VibrantEmerald.copy(alpha = 0.35f)), RoundedCornerShape(12.dp))
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "\u200E£${String.format(Locale.US, "%.1f", squadCost)}m / £100.0m\u200E",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(1.dp, SkyBlue.copy(alpha = 0.35f)), RoundedCornerShape(12.dp))
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "البنك \u200E£${String.format(Locale.US, "%.1f", bank)}m\u200E",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkyBlue,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1.05f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SunnyGold.copy(alpha = 0.14f))
                        .border(BorderStroke(1.dp, SunnyGold), RoundedCornerShape(12.dp))
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = " ${String.format(Locale.US, "%.1f", avgRating)}/10",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunnyGold,
                        maxLines = 1
                    )
                }
            }
        }

        if (captainNote.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = " $captainNote",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "التشكيلة الأساسية (3-4-3) • اضغط على أي لاعب لتقييمه",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Realistic football pitch markings & mowed grass stripes
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier.matchParentSize()
                    ) {
                        val stripeCount = 8
                        val stripeHeight = size.height / stripeCount
                        for (i in 0 until stripeCount) {
                            drawRect(
                                color = if (i % 2 == 0) Color(0xFF009960) else Color(0xFF008754),
                                topLeft = androidx.compose.ui.geometry.Offset(0f, i * stripeHeight),
                                size = androidx.compose.ui.geometry.Size(size.width, stripeHeight)
                            )
                        }
                        val lineColor = Color.White.copy(alpha = 0.28f)
                        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                        drawRect(
                            color = lineColor,
                            topLeft = androidx.compose.ui.geometry.Offset(18f, 18f),
                            size = androidx.compose.ui.geometry.Size(size.width - 36f, size.height - 36f),
                            style = stroke
                        )
                        drawLine(
                            color = lineColor,
                            start = androidx.compose.ui.geometry.Offset(18f, size.height / 2f),
                            end = androidx.compose.ui.geometry.Offset(size.width - 18f, size.height / 2f),
                            strokeWidth = 3f
                        )
                        drawCircle(
                            color = lineColor,
                            radius = size.width * 0.14f,
                            center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                            style = stroke
                        )
                        val boxW = size.width * 0.44f
                        val boxH = size.height * 0.12f
                        drawRect(
                            color = lineColor,
                            topLeft = androidx.compose.ui.geometry.Offset((size.width - boxW) / 2f, 18f),
                            size = androidx.compose.ui.geometry.Size(boxW, boxH),
                            style = stroke
                        )
                        drawRect(
                            color = lineColor,
                            topLeft = androidx.compose.ui.geometry.Offset((size.width - boxW) / 2f, size.height - 18f - boxH),
                            size = androidx.compose.ui.geometry.Size(boxW, boxH),
                            style = stroke
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        lineup.gk?.let {
                            PitchRow(listOf(it), lineup.captain?.id, lineup.viceCaptain?.id) { p -> selectedSmartPlayer = p }
                        }
                        PitchRow(lineup.defenders, lineup.captain?.id, lineup.viceCaptain?.id) { p -> selectedSmartPlayer = p }
                        PitchRow(lineup.midfielders, lineup.captain?.id, lineup.viceCaptain?.id) { p -> selectedSmartPlayer = p }
                        PitchRow(lineup.forwards, lineup.captain?.id, lineup.viceCaptain?.id) { p -> selectedSmartPlayer = p }
                    }
                }
            }
        }

        if (lineup.bench.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "الدكة (4 لاعبين) ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            lineup.bench.forEach { player ->
                                val fxColor = when {
                                    player.nextFixtureDifficulty <= 2 -> VibrantEmerald
                                    player.nextFixtureDifficulty >= 4 -> ElectricCoral
                                    else -> SunnyGold
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VibrantEmerald.copy(alpha = 0.08f))
                                        .clickable { selectedSmartPlayer = player }
                                        .padding(vertical = 6.dp, horizontal = 3.dp)
                                ) {
                                    JerseyIcon(
                                        teamShort = player.teamShort,
                                        isGoalkeeper = player.positionType == 1,
                                        size = 32.dp
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = player.name,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "\u200E£${player.price}m\u200E",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (player.nextFixtureLabel.isNotEmpty()) {
                                        Text(
                                            text = player.nextFixtureLabel,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = fxColor,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedSmartPlayer?.let { player ->
        SmartPlayerDetailsSheet(
            player = player,
            isCaptain = player.id == lineup.captain?.id,
            isVice = player.id == lineup.viceCaptain?.id,
            onDismiss = { selectedSmartPlayer = null }
        )
    }
}

@Composable
private fun PitchRow(
    players: List<ScoutPlayer>,
    captainId: Int?,
    viceId: Int?,
    onPlayerClick: (ScoutPlayer) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        players.forEach { player ->
            val isCaptain = player.id == captainId
            val isVice = player.id == viceId
            val fxColor = when {
                player.nextFixtureDifficulty <= 2 -> VibrantEmerald
                player.nextFixtureDifficulty >= 4 -> ElectricCoral
                else -> SunnyGold
            }
            val cardModifier = if (players.size == 1) {
                Modifier.width(86.dp)
            } else {
                Modifier.weight(1f)
            }
            val pillText = if (player.nextFixtureLabel.isNotEmpty()) {
                "\u200E£${player.price} • ${player.nextFixtureLabel}\u200E"
            } else {
                "\u200E£${player.price}m\u200E"
            }
            com.mizajiyoon.fantasy.ui.components.PlayerPitchCard(
                name = player.name,
                pillText = pillText,
                pillBgColor = fxColor.copy(alpha = 0.85f),
                pillTextColor = Color.Black,
                onClick = { onPlayerClick(player) },
                modifier = cardModifier,
                isCaptain = isCaptain,
                isViceCaptain = isVice,
                nameFontSize = 9.5.sp,
                pillFontSize = 7.5.sp,
                pillFontWeight = FontWeight.ExtraBold,
                topStartBadge = if (player.smartRating > 0.0) {
                    {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AppColors.GoldAchievement)
                                .padding(horizontal = 3.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = formatEnDecimal(player.smartRating, 1),
                                color = Color.Black,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = tabularTextStyle()
                            )
                        }
                    }
                } else null,
                jerseyContent = {
                    JerseyIcon(
                        teamShort = player.teamShort,
                        isGoalkeeper = player.positionType == 1,
                        size = 38.dp
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartPlayerDetailsSheet(
    player: ScoutPlayer,
    isCaptain: Boolean,
    isVice: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val diffText = when (player.nextFixtureDifficulty) {
        1, 2 -> "سهلة"
        3 -> "متوسطة"
        else -> "صعبة"
    }
    val diffColor = when (player.nextFixtureDifficulty) {
        1, 2 -> VibrantEmerald
        3 -> SunnyGold
        else -> ElectricCoral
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero header: Jersey + Name + Glowing Rating Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                JerseyIcon(
                    teamShort = player.teamShort,
                    isGoalkeeper = player.positionType == 1,
                    size = 54.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = player.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isCaptain) {
                            Text("C", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SunnyGold)
                        } else if (isVice) {
                            Text("V", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SkyBlue)
                        }
                    }
                    Text(
                        text = "${teamNameAr(player.teamShort)} • ${player.positionLabel}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(SunnyGold.copy(alpha = 0.16f))
                        .border(BorderStroke(1.5.dp, SunnyGold), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = " ${String.format(Locale.US, "%.1f", player.smartRating)} / 10",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = SunnyGold
                    )
                }
            }

            // Next Fixture Pill
            if (player.nextFixtureLabel.isNotEmpty()) {
                val homeAwayAr = if (player.nextFixtureIsHome) "على أرضه" else "خارج أرضه"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(diffColor.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "المباراة القادمة: ${player.nextFixtureLabel} • $homeAwayAr • $diffText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = diffColor
                    )
                }
            }

            // Selection reason box
            if (player.selectionReason.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(VibrantEmerald.copy(alpha = 0.12f))
                        .border(BorderStroke(1.dp, VibrantEmerald.copy(alpha = 0.35f)), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "سبب الاختيار: ${player.selectionReason}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VibrantEmerald
                    )
                }
            }

            // 2x2 metrics grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartMetricBox("السعر", "£${player.price}m", VibrantEmerald, Modifier.weight(1f))
                SmartMetricBox("الفورم", "${player.form}", SkyBlue, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartMetricBox("التوقع", "${player.epNext}", SunnyGold, Modifier.weight(1f))
                SmartMetricBox("الملكية", "${player.selectedBy}%", RoyalPurple, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SmartMetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = accent)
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(74.dp)
                    .background(posColor)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = player.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = player.teamShort,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = posColor
                        )
                        if (player.form >= 6.0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ElectricCoral.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = " نار",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCoral
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SunnyGold.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "£${player.price}m",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7A5200)
                            )
                        }
                        Text(
                            text = "${player.positionLabel} • ${player.selectedBy}%",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${player.form}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = VibrantEmerald
                    )
                    Text(
                        text = "${player.totalPoints} نقطة",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

