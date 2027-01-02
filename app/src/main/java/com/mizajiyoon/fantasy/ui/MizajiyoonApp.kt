package com.mizajiyoon.fantasy.ui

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MizajiyoonApp(viewModel: LeagueViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddManagerDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var adminTapCount by remember { mutableIntStateOf(0) }
    var showSplash by remember { mutableStateOf(true) }
    var availableUpdate by remember { mutableStateOf<com.mizajiyoon.fantasy.data.AppUpdateInfo?>(null) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1350L)
        showSplash = false
    }
    LaunchedEffect(Unit) {
        availableUpdate = com.mizajiyoon.fantasy.data.UpdateChecker.checkForUpdate()
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    androidx.compose.runtime.DisposableEffect(lifecycleOwner, viewModel) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> viewModel.setAutoRefreshEnabled(true)
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> viewModel.setAutoRefreshEnabled(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(state.nextEvent?.id, state.nextEvent?.deadlineTime) {
        val next = state.nextEvent ?: return@LaunchedEffect
        scheduleDeadlineReminderTwoHoursBefore(
            context = context,
            eventId = next.id,
            eventName = next.name,
            deadlineIso = next.deadlineTime
        )
    }

    val myTeamPrefs = remember(context) {
        context.getSharedPreferences("mizajiyoon_prefs", android.content.Context.MODE_PRIVATE)
    }
    var myEntryId by remember { mutableIntStateOf(myTeamPrefs.getInt("my_entry_id", -1)) }
    var showPickMeDialog by remember { mutableStateOf(false) }

    if (showPickMeDialog) {
        AlertDialog(
            onDismissRequest = { showPickMeDialog = false },
            title = { Text("اختر فريقك في الدوري", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "سيتم تمييز اسمك في الترتيب وفتح تشكيلتك تلقائياً.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    state.standings.forEach { entry ->
                        val isSelected = entry.entry == myEntryId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) AppColors.EmeraldPositive.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .clickable {
                                    myEntryId = entry.entry
                                    myTeamPrefs.edit().putInt("my_entry_id", entry.entry).apply()
                                    showPickMeDialog = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.entryName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.playerName,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Text(
                                    text = "أنت",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.EmeraldPositive
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPickMeDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    MizajiyoonTheme(darkTheme = state.isDarkMode) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                val topBarTextColor = if (state.isDarkMode) MaterialTheme.colorScheme.onSurface else Color.White
                val topBarSubTextColor = when {
                    state.hasLiveMatch -> AppColors.GoldAchievement
                    state.isDarkMode -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> Color.White.copy(alpha = 0.88f)
                }
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.league_logo),
                                contentDescription = "شعار دوري فانتازي المزاجيين",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        adminTapCount++
                                        if (adminTapCount >= 5) {
                                            adminTapCount = 0
                                            showAdminDialog = true
                                        }
                                    }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = state.leagueName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = topBarTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (state.hasLiveMatch) {
                                        LiveDot(color = AppColors.CoralError, size = 7.dp)
                                    }
                                    val statusText = when {
                                        state.hasLiveMatch -> "مباشر الآن"
                                        state.currentEvent != null -> "الجولة ${formatEnNumber(state.currentEvent!!.id)}"
                                        else -> "كود ${formatEnNumber(BuildConfig.LEAGUE_ID)}"
                                    }
                                    Text(
                                        text = statusText,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = tabularTextStyle(),
                                        color = topBarSubTextColor
                                    )
                                    if (state.lastUpdatedMillis > 0L) {
                                        Text(
                                            text = "آخر مزامنة ${formatEnTime(state.lastUpdatedMillis)}",
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = tabularTextStyle(),
                                            color = topBarTextColor.copy(alpha = 0.88f),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(topBarTextColor.copy(alpha = 0.14f))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { showPickMeDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "اختر فريقك",
                                tint = if (myEntryId > 0) AppColors.GoldAchievement else topBarTextColor
                            )
                        }
                        IconButton(onClick = { viewModel.toggleDarkMode() }) {
                            Icon(
                                imageVector = if (state.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (state.isDarkMode) "الوضع الفاتح" else "الوضع الداكن",
                                tint = topBarTextColor
                            )
                        }
                        IconButton(onClick = { showAboutDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "عن التطبيق",
                                tint = topBarTextColor
                            )
                        }
                        IconButton(onClick = { viewModel.refresh() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "تحديث",
                                tint = topBarTextColor
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (state.isDarkMode) MaterialTheme.colorScheme.surface else Color(0xFF006B5E)
                    )
                )
                if (state.isDarkMode) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                NavigationBar(
                    containerColor = if (state.isDarkMode) Color(0xFF081214) else MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = 1.dp,
                            color = if (state.isDarkMode) AppColors.EmeraldPositive.copy(alpha = 0.24f) else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(24.dp)
                        )
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.WorkspacePremium, contentDescription = null) },
                    label = { Text("الترتيب", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 5,
                    onClick = { selectedTab = 5 },
                    icon = { Icon(Icons.Default.Checkroom, contentDescription = null) },
                    label = { Text("التشكيلات", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
                    label = { Text("الجولة", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Radar, contentDescription = null) },
                    label = { Text("الكشّاف", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Bolt, contentDescription = null) },
                    label = { Text("تحديات", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.isRefreshing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = SunnyGold,
                    trackColor = VibrantEmerald.copy(alpha = 0.25f)
                )
            }
            if (state.isOfflineCache) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SunnyGold.copy(alpha = 0.2f))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "وضع عدم الاتصال: يتم عرض آخر بيانات محفوظة",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            availableUpdate?.let { update ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.EmeraldPositive.copy(alpha = 0.16f))
                        .clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.releaseUrl))
                                context.startActivity(intent)
                            } catch (_: Exception) {
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "يتوفر تحديث جديد (v${update.latestVersion}) — اضغط للتنزيل",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.EmeraldPositive,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { availableUpdate = null },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    ) {
                        Text("لاحقاً", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Box(modifier = Modifier.fillMaxSize()) {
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
                        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                            isRefreshing = state.isRefreshing,
                            onRefresh = { viewModel.refresh(forceRefreshBootstrap = true) },
                            modifier = Modifier.fillMaxSize()
                        ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val direction = if (targetState > initialState) -1 else 1
                                (slideInHorizontally(
                                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                                ) { width -> width / 4 * direction } +
                                    fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing))) togetherWith
                                    (slideOutHorizontally(
                                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                                    ) { width -> -width / 4 * direction } +
                                        fadeOut(animationSpec = tween(160)))
                            },
                            label = "smart_tab_transition"
                        ) { tab ->
                            when (tab) {
                                0 -> StandingsTab(
                                    standings = state.standings,
                                    announcement = state.config.announcement,
                                    onManagerClick = viewModel::openManagerDetails,
                                    myEntryId = myEntryId
                                )
                                1 -> GameweekTab(
                                    current = state.currentEvent,
                                    next = state.nextEvent,
                                    standings = state.standings,
                                    fixtures = state.fixtures,
                                    isLoadingFixtures = state.isLoadingFixtures
                                )
                                2 -> ScoutTab(state.scoutPlayers, state.smartLineup, state.config.adminCaptainNote)
                                3 -> {
                                    var subTab by rememberSaveable { mutableIntStateOf(0) }
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .padding(4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            listOf("مقارنة 1v1" to Icons.Default.Bolt, "الجوائز" to Icons.Default.AutoAwesome).forEachIndexed { idx, (title, icon) ->
                                                val selected = subTab == idx
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(9.dp))
                                                        .background(
                                                            if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                                                        )
                                                        .clickable { subTab = idx }
                                                        .padding(vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = icon,
                                                        contentDescription = null,
                                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = title,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (subTab == 0) {
                                                CompareTab(
                                                    standings = state.standings,
                                                    first = state.firstManager,
                                                    second = state.secondManager,
                                                    onSelectFirst = viewModel::selectFirstManager,
                                                    onSelectSecond = viewModel::selectSecondManager
                                                )
                                            } else {
                                                AwardsTab(state.awards)
                                            }
                                        }
                                    }
                                }
                                5 -> ManagerSquadsTab(
                                    standings = state.standings,
                                    selectedManager = state.selectedSquadManager,
                                    squadDetails = state.selectedSquadDetails,
                                    isLoading = state.isLoadingSquad,
                                    error = state.squadError,
                                    onSelectManager = viewModel::selectSquadManager,
                                    myEntryId = myEntryId
                                )
                            }
                        }
                        }
                    }
                }
            }
        }
    }

    MizajiyoonSplashOverlay(
        visible = showSplash,
        isLive = state.hasLiveMatch
    )

    if (showAddManagerDialog) {
        AddManagerDialog(onDismiss = { showAddManagerDialog = false })
    }

    if (showAboutDialog) {
        AboutAppDialog(onDismiss = { showAboutDialog = false })
    }

    if (showAdminDialog) {
        AdminPanelDialog(
            config = state.config,
            onPublish = { ann, note, wa, pin ->
                viewModel.publishAdminConfig(ann, note, wa, pin) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) "تم النشر فوراً لجميع أعضاء الدوري! " else "تم الحفظ محلياً (تأكد من تفعيل Firestore).",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            onDismiss = { showAdminDialog = false }
        )
    }

    state.selectedManagerForDetails?.let { selectedManager ->
        ManagerDetailsSheet(
            manager = selectedManager,
            history = state.selectedManagerHistory,
            isLoading = state.isLoadingManagerHistory,
            error = state.managerHistoryError,
            onDismiss = viewModel::dismissManagerDetails
        )
    }
    }
}

@Composable
private fun AddManagerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val leagueCode = BuildConfig.LEAGUE_ID.toString()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "إضافة مدرب جديد للدوري ",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "شارك كود دوري فانتازي المزاجيين مع صاحبك حتى ينضم مباشرة:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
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
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "نسخ",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = "الخطوة: يفتح موقع أو تطبيق FPL ← Leagues ← Join a League ← يدخل الكود أعلاه.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                Text("إغلاق", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private fun hashPinSha256(pin: String): String {
    val digest = java.security.MessageDigest.getInstance("SHA-256")
        .digest(pin.toByteArray(Charsets.UTF_8))
    return "sha256:" + digest.joinToString("") { "%02x".format(it) }
}

private fun verifyAdminPin(input: String, stored: String): Boolean {
    return if (stored.startsWith("sha256:")) {
        hashPinSha256(input) == stored
    } else {
        input == stored
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminPanelDialog(
    config: LeagueConfig,
    onPublish: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val auth = remember { com.google.firebase.auth.FirebaseAuth.getInstance() }
    var emailInput by remember { mutableStateOf(auth.currentUser?.email.orEmpty()) }
    var pinInput by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(auth.currentUser != null) }
    var isSigningIn by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var failedAttempts by remember { mutableStateOf(0) }
    var lockoutSeconds by remember { mutableStateOf(0) }

    var announcement by remember { mutableStateOf(config.announcement) }
    var captainNote by remember { mutableStateOf(config.adminCaptainNote) }
    var whatsappInvite by remember { mutableStateOf(config.whatsappInvite) }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var newPinError by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(lockoutSeconds) {
        if (lockoutSeconds > 0) {
            kotlinx.coroutines.delay(1000L)
            lockoutSeconds -= 1
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = if (unlocked) VibrantEmerald else Color.White
                            )
                            Column {
                                Text(
                                    text = if (unlocked) "لوحة تحكم الأدمن" else "دخول الأدمن",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = if (unlocked) {
                                        "نشر فوري • ${auth.currentUser?.email ?: "وضع الإدارة"}"
                                    } else {
                                        "محمية بـ Firebase Auth"
                                    },
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        if (unlocked) {
                            TextButton(onClick = {
                                auth.signOut()
                                unlocked = false
                                pinInput = ""
                            }) {
                                Text("خروج", color = Color(0xFFFFD54F), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        TextButton(onClick = onDismiss) {
                            Text("إغلاق", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        ) { innerPadding ->
            if (!unlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (lockoutSeconds > 0) {
                            "تم إيقاف المحاولات مؤقتاً"
                        } else {
                            "منطقة مخصصة للأدمن فقط"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (lockoutSeconds > 0) {
                            "انتظر $lockoutSeconds ثانية قبل المحاولة مرة أخرى."
                        } else {
                            "سجّل الدخول بحساب الأدمن (المحاولات المتبقية: ${3 - failedAttempts})"
                        },
                        fontSize = 13.sp,
                        color = if (lockoutSeconds > 0) ElectricCoral else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            pinError = null
                        },
                        enabled = lockoutSeconds == 0 && !isSigningIn,
                        singleLine = true,
                        label = { Text("بريد الأدمن الإلكتروني") },
                        isError = pinError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it
                            pinError = null
                        },
                        enabled = lockoutSeconds == 0 && !isSigningIn,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("كلمة المرور") },
                        isError = pinError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    pinError?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(it, color = ElectricCoral, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        enabled = lockoutSeconds == 0 && !isSigningIn,
                        onClick = {
                            val email = emailInput.trim()
                            val pass = pinInput
                            if (email.isBlank() || pass.isBlank()) {
                                pinError = "أدخل البريد الإلكتروني وكلمة المرور"
                                return@Button
                            }
                            isSigningIn = true
                            pinError = null
                            auth.signInWithEmailAndPassword(email, pass)
                                .addOnSuccessListener {
                                    isSigningIn = false
                                    unlocked = true
                                    failedAttempts = 0
                                    pinError = null
                                }
                                .addOnFailureListener {
                                    isSigningIn = false
                                    failedAttempts += 1
                                    if (failedAttempts >= 3) {
                                        lockoutSeconds = 30
                                        failedAttempts = 0
                                        pinError = "تم قفل الدخول مؤقتاً لمدة 30 ثانية."
                                    } else {
                                        pinError = "بيانات الدخول غير صحيحة أو تأكد من الإنترنت"
                                    }
                                }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantEmerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = when {
                                isSigningIn -> "جاري التحقق..."
                                lockoutSeconds > 0 -> "انتظر $lockoutSeconds ث"
                                else -> "دخول لوحة الأدمن"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // معاينة حية للإعلان وتوصية الكابتن
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = VibrantEmerald.copy(alpha = 0.14f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "معاينة حية للواجهة:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = VibrantEmerald
                            )
                            Text(
                                text = announcement.ifBlank { "لا يوجد إعلان حالياً" },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (captainNote.isNotBlank()) {
                                Text(
                                    text = "توصية الكابتن: $captainNote",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = announcement,
                        onValueChange = { if (it.length <= 160) announcement = it },
                        label = { Text("رسالة / إعلان الجولة (${announcement.length}/160)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    OutlinedTextField(
                        value = captainNote,
                        onValueChange = { if (it.length <= 200) captainNote = it },
                        label = { Text("توصية الكابتن / المخضرمين (${captainNote.length}/200)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    OutlinedTextField(
                        value = whatsappInvite,
                        onValueChange = { whatsappInvite = it },
                        label = { Text("رابط قروب الواتساب") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                announcement = ""
                                captainNote = ""
                            }
                        ) {
                            Text("مسح النصوص", color = ElectricCoral, fontSize = 13.sp)
                        }
                        TextButton(
                            onClick = {
                                announcement = config.announcement
                                captainNote = config.adminCaptainNote
                                whatsappInvite = config.whatsappInvite
                            }
                        ) {
                            Text("استرجاع المحفوظ", fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onPublish(
                                announcement.trim(),
                                captainNote.trim(),
                                whatsappInvite.trim(),
                                config.adminPin
                            )
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantEmerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("حفظ ونشر للجميع ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StandingsTab(
    standings: List<StandingEntry>,
    announcement: String,
    onManagerClick: (StandingEntry) -> Unit,
    myEntryId: Int = -1
) {
    val leaderPoints = standings.firstOrNull()?.total?.coerceAtLeast(1) ?: 1
    val topThree = standings.take(3)

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (announcement.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SunnyGold.copy(alpha = 0.18f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = SunnyGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = announcement,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        if (topThree.isNotEmpty()) {
            item {
                PodiumCard(topThree)
            }
        }

        items(standings, key = { it.entry }) { item ->
            StandingRow(
                entry = item,
                leaderPoints = leaderPoints,
                onClick = { onManagerClick(item) },
                isMe = myEntryId > 0 && item.entry == myEntryId
            )
        }
    }
}

@Composable
private fun PodiumCard(topThree: List<StandingEntry>) {
    val first = topThree.getOrNull(0)
    val second = topThree.getOrNull(1)
    val third = topThree.getOrNull(2)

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
                        colors = listOf(AppColors.PodiumDarkTop, AppColors.PodiumDarkBottom)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 18.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = AppColors.GoldAchievement,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "منصة تتويج المزاجيين",
                        color = AppColors.GoldAchievement,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (second != null) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PodiumSpot(
                                entry = second,
                                medal = "",
                                ringColor = Color(0xFFE0E6E8),
                                avatarSize = 54.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("2", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, style = tabularTextStyle())
                            }
                        }
                    }
                    if (first != null) {
                        Column(
                            modifier = Modifier.weight(1.2f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PodiumSpot(
                                entry = first,
                                medal = "",
                                ringColor = AppColors.GoldAchievement,
                                avatarSize = 72.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                    .background(AppColors.GoldAchievement.copy(alpha = 0.28f))
                                    .border(1.dp, AppColors.GoldAchievement.copy(alpha = 0.55f), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("1", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.GoldAchievement, style = tabularTextStyle())
                            }
                        }
                    }
                    if (third != null) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PodiumSpot(
                                entry = third,
                                medal = "",
                                ringColor = Color(0xFFFFA07A),
                                avatarSize = 50.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                    .background(Color(0xFFFF7043).copy(alpha = 0.20f))
                                    .border(1.dp, Color(0xFFFF7043).copy(alpha = 0.35f), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("3", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White.copy(alpha = 0.95f), style = tabularTextStyle())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumSpot(
    entry: StandingEntry,
    medal: String,
    ringColor: Color,
    avatarSize: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (entry.rank == 1) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2B1E00))
                    .border(1.5.dp, AppColors.GoldAchievement, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = AppColors.GoldAchievement,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else if (medal.isNotEmpty()) {
            Text(text = medal, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        ManagerAvatar(
            entry = entry,
            size = avatarSize,
            borderColor = ringColor,
            borderWidth = 3.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = entry.playerName.split(" ").firstOrNull() ?: entry.entryName,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = if (entry.rank == 1) 14.sp else 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${entry.total} ن",
            color = SunnyGold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (entry.rank == 1) 16.sp else 13.sp
        )
    }
}

@Composable
private fun StandingRow(
    entry: StandingEntry,
    leaderPoints: Int,
    onClick: () -> Unit,
    isMe: Boolean = false
) {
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
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val gap = leaderPoints - entry.total
    val progress = (entry.total.toFloat() / leaderPoints.toFloat()).coerceIn(0.08f, 1f)

    val isDark = com.mizajiyoon.fantasy.ui.components.isAppDarkTheme()
    val rowBg = when {
        isMe && isDark -> Color(0xFF14312B)
        isMe -> Color(0xFFEAF7F2)
        else -> MaterialTheme.colorScheme.surface
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = rowBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp),
        border = BorderStroke(
            width = if (isMe) 1.5.dp else 1.dp,
            color = if (isMe) AppColors.EmeraldPositive else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${entry.rank}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = badgeColor
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                ManagerAvatar(
                    entry = entry,
                    size = 44.dp,
                    borderColor = badgeColor,
                    borderWidth = 2.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = entry.entryName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isMe) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AppColors.EmeraldPositive)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "أنت",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = entry.playerName,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "الجولة: ${entry.eventTotal}",
                        fontSize = 12.sp,
                        color = VibrantEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(badgeColor)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (gap == 0) "المتصدر " else "فارق $gap ن",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (gap == 0) SunnyGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GameweekTab(
    current: FplEvent?,
    next: FplEvent?,
    standings: List<StandingEntry>,
    fixtures: List<FixtureDisplayItem>,
    isLoadingFixtures: Boolean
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = current?.let { "الجولة ${formatEnNumber(it.id)}" } ?: "الجولة الحالية",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge("معدل الدوري", formatEnNumber(average), SkyBlue)
                        StatBadge("أعلى نقاط", formatEnNumber(topScore), AppColors.EmeraldPositive)
                        StatBadge("أقل نقاط", formatEnNumber(lowScore), AppColors.CoralError)
                    }
                }
            }
        }

        next?.let { event ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(AppColors.PurpleLeader, SkyBlue)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.22f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "الديدلاين القادم (الجولة ${formatEnNumber(event.id)})",
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.GoldAchievement,
                                    fontSize = 14.sp
                                )
                            }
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
                            val deadlineMs = remember(event.deadlineTime) {
                                parseIsoDeadlineMillis(event.deadlineTime)
                            }
                            val diffMs = (deadlineMs ?: 0L) - System.currentTimeMillis()
                            Spacer(modifier = Modifier.height(12.dp))
                            if (deadlineMs == null || diffMs <= 0L) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (deadlineMs == null) "جاري حساب الوقت..." else "الديدلاين مغلق — الجولة جارية الآن",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            } else {
                                val totalMinutes = diffMs / 60_000L
                                val days = (totalMinutes / (24 * 60)).toInt()
                                val hours = ((totalMinutes % (24 * 60)) / 60).toInt()
                                val minutes = (totalMinutes % 60).toInt()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        days to "يوم",
                                        hours to "ساعة",
                                        minutes to "دقيقة"
                                    ).forEach { (num, label) ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.White.copy(alpha = 0.18f))
                                                .border(
                                                    BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .padding(vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = formatEnNumber(num),
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp,
                                                style = tabularTextStyle()
                                            )
                                            Text(
                                                text = label,
                                                color = Color.White.copy(alpha = 0.88f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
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

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "المباريات والروزنامة الكاملة ",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            FixturesSection(
                fixtures = fixtures,
                isLoading = isLoadingFixtures,
                initialEventId = current?.id ?: next?.id ?: 1
            )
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
        val formatted = sudanFormatter.format(date)
        formatted.map { ch ->
            when (ch) {
                in '٠'..'٩' -> '0' + (ch - '٠')
                in '۰'..'۹' -> '0' + (ch - '۰')
                else -> ch
            }
        }.joinToString("")
    } catch (_: Exception) {
        isoUtc.replace("T", " ").replace("Z", " UTC")
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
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
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ScoutTab(
    players: List<ScoutPlayer>,
    smartLineup: SmartLineup?,
    captainNote: String
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Smart Lineup Pitch, 1 = All Players List
    var selectedPos by remember { mutableIntStateOf(0) }
    var sortBy by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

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

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = { Text("التشكيلة الذكية ", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VibrantEmerald,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = { Text("أفضل اللاعبين ", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DeepTeal,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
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

@Composable
private fun CompareTab(
    standings: List<StandingEntry>,
    first: StandingEntry?,
    second: StandingEntry?,
    onSelectFirst: (StandingEntry) -> Unit,
    onSelectSecond: (StandingEntry) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    ManagerSelector("الأول", first, standings, onSelectFirst)
                }
                IconButton(
                    onClick = {
                        if (first != null && second != null) {
                            val prevFirst = first
                            onSelectFirst(second)
                            onSelectSecond(prevFirst)
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(VibrantEmerald.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.CompareArrows,
                        contentDescription = "تبديل",
                        tint = VibrantEmerald
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    ManagerSelector("الثاني", second, standings, onSelectSecond)
                }
            }
        }

        if (first != null && second != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            graphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(graphicsLayer)
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.league_logo),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = "فانتازي المزاجيين",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "مقارنة 1v1",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                ManagerAvatar(entry = first, size = 64.dp, borderColor = VibrantEmerald, borderWidth = 3.dp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = first.playerName.split(" ").firstOrNull() ?: first.entryName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = first.entryName,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(SunnyGold, ElectricCoral))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "VS",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                ManagerAvatar(entry = second, size = 64.dp, borderColor = RoyalPurple, borderWidth = 3.dp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = second.playerName.split(" ").firstOrNull() ?: second.entryName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = second.entryName,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        CompareBarRow("إجمالي النقاط", first.total, second.total)
                        CompareBarRow("نقاط الجولة", first.eventTotal, second.eventTotal)

                        // Rank Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#${first.rank}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = VibrantEmerald)
                            Text("الترتيب العام", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("#${second.rank}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = RoyalPurple)
                        }

                        // Rank Delta Row
                        val neutralColor = MaterialTheme.colorScheme.onSurfaceVariant
                        val deltaText: (Int) -> Pair<String, Color> = { d ->
                            when {
                                d > 0 -> "▲ +$d" to VibrantEmerald
                                d < 0 -> "▼ $d" to ElectricCoral
                                else -> "—" to neutralColor
                            }
                        }
                        val firstDelta = deltaText(first.rankDelta)
                        val secondDelta = deltaText(second.rankDelta)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(firstDelta.first, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = firstDelta.second)
                            Text("حركة الترتيب", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(secondDelta.first, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = secondDelta.second)
                        }

                        val diff = first.total - second.total
                        val summary = when {
                            diff > 0 -> "${first.entryName} متفوق إجمالاً بفارق $diff نقطة "
                            diff < 0 -> "${second.entryName} متفوق إجمالاً بفارق ${-diff} نقطة "
                            else -> "تعادل تام في الإجمالي! "
                        }
                        val gwDiff = first.eventTotal - second.eventTotal
                        val gwSummary = when {
                            gwDiff > 0 -> "الأفضل هذه الجولة: ${first.entryName} (+$gwDiff ن)"
                            gwDiff < 0 -> "الأفضل هذه الجولة: ${second.entryName} (+${-gwDiff} ن)"
                            else -> "تعادل في نقاط هذه الجولة"
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(VibrantEmerald.copy(alpha = 0.12f))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = summary,
                                    color = VibrantEmerald,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = gwSummary,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        // Deep 1v1 Analytics (included inside the WhatsApp PNG share card)
                        val leagueAvgGw = if (standings.isNotEmpty()) standings.map { it.eventTotal }.average() else 0.0
                        val leaderTotal = standings.maxOfOrNull { it.total } ?: 0
                        val firstPrevTotal = first.total - first.eventTotal
                        val secondPrevTotal = second.total - second.eventTotal
                        val firstVsAvg = first.eventTotal - leagueAvgGw
                        val secondVsAvg = second.eventTotal - leagueAvgGw
                        val firstGapToLeader = leaderTotal - first.total
                        val secondGapToLeader = leaderTotal - second.total
                        val firstPctOfLeader = if (leaderTotal > 0) (first.total * 100.0 / leaderTotal) else 0.0
                        val secondPctOfLeader = if (leaderTotal > 0) (second.total * 100.0 / leaderTotal) else 0.0

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Leaderboard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "مقارنة تفصيلية معمّقة",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        CompareBarRow("الإجمالي قبل هذه الجولة", firstPrevTotal, secondPrevTotal)

                        val fmtDiff: (Double) -> String = { d ->
                            if (d >= 0) "+${formatEnDecimal(d, 1)}" else formatEnDecimal(d, 1)
                        }
                        DeepCompareRow(
                            label = "مقارنة بمعدل الجولة (${formatEnDecimal(leagueAvgGw, 1)})",
                            firstValue = fmtDiff(firstVsAvg),
                            secondValue = fmtDiff(secondVsAvg),
                            firstColor = if (firstVsAvg >= 0) AppColors.EmeraldPositive else AppColors.CoralError,
                            secondColor = if (secondVsAvg >= 0) AppColors.EmeraldPositive else AppColors.CoralError
                        )
                        DeepCompareRow(
                            label = "الفارق عن المتصدر",
                            firstValue = if (firstGapToLeader == 0) "متصدر" else "-${formatEnNumber(firstGapToLeader)}",
                            secondValue = if (secondGapToLeader == 0) "متصدر" else "-${formatEnNumber(secondGapToLeader)}",
                            firstColor = if (firstGapToLeader == 0) AppColors.GoldAchievement else MaterialTheme.colorScheme.onSurface,
                            secondColor = if (secondGapToLeader == 0) AppColors.GoldAchievement else MaterialTheme.colorScheme.onSurface
                        )
                        DeepCompareRow(
                            label = "نسبة الاقتراب من الصدارة",
                            firstValue = "${formatEnDecimal(firstPctOfLeader, 1)}%",
                            secondValue = "${formatEnDecimal(secondPctOfLeader, 1)}%",
                            firstColor = AppColors.EmeraldPositive,
                            secondColor = AppColors.PurpleOnDark
                        )
                        DeepCompareRow(
                            label = "حالة آخر جولة",
                            firstValue = when {
                                first.eventTotal > second.eventTotal -> "فائز الجولة"
                                first.eventTotal < second.eventTotal -> "خاسر الجولة"
                                else -> "تعادل"
                            },
                            secondValue = when {
                                second.eventTotal > first.eventTotal -> "فائز الجولة"
                                second.eventTotal < first.eventTotal -> "خاسر الجولة"
                                else -> "تعادل"
                            },
                            firstColor = if (first.eventTotal >= second.eventTotal) AppColors.EmeraldPositive else AppColors.CoralError,
                            secondColor = if (second.eventTotal >= first.eventTotal) AppColors.EmeraldPositive else AppColors.CoralError
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val bitmap = graphicsLayer.toImageBitmap()
                            shareBitmapAsPng(
                                context = context,
                                imageBitmap = bitmap,
                                fileName = "mizajiyoon_1v1.png",
                                chooserTitle = "مشاركة صورة المقارنة"
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.EmeraldPositive),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("مشاركة المقارنة كصورة للواتساب", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DeepCompareRow(
    label: String,
    firstValue: String,
    secondValue: String,
    firstColor: Color,
    secondColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = firstValue,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            style = tabularTextStyle(),
            color = firstColor,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Start
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1.6f)
        )
        Text(
            text = secondValue,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            style = tabularTextStyle(),
            color = secondColor,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun CompareBarRow(label: String, left: Int, right: Int) {
    val total = (left + right).coerceAtLeast(1).toFloat()
    val leftRatio = (left / total).coerceIn(0.1f, 0.9f)
    val leftColor = if (left >= right) VibrantEmerald else ElectricCoral
    val rightColor = if (right > left) SunnyGold else AppColors.NeutralSlate

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(leftColor.copy(alpha = 0.18f))
                    .border(1.dp, leftColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "$left",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = leftColor,
                    style = tabularTextStyle()
                )
            }
            Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(rightColor.copy(alpha = 0.18f))
                    .border(1.dp, rightColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "$right",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = rightColor,
                    style = tabularTextStyle()
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .weight(leftRatio)
                    .fillMaxHeight()
                    .background(leftColor)
            )
            Box(
                modifier = Modifier
                    .weight(1f - leftRatio)
                    .fillMaxHeight()
                    .background(rightColor)
            )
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
            shape = AppShapes.InnerCard,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = selected?.entryName ?: "اختر فريقاً",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = formatEnNumber(option.rank),
                                fontWeight = FontWeight.ExtraBold,
                                color = AppColors.EmeraldPositive,
                                style = tabularTextStyle()
                            )
                            Text(
                                text = "${option.entryName} (${option.playerName})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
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
private fun AwardsTab(awards: List<LeagueAward>) {
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (awards.isNotEmpty()) {
            item {
                AppCard(
                    borderColor = AppColors.EmeraldPositive.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "جوائز الجولة",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${formatEnNumber(awards.size)} ألقاب مميزة في الدوري",
                                fontSize = 11.sp,
                                style = tabularTextStyle(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                val text = buildString {
                                    appendLine("جوائز دوري فانتازي المزاجيين:")
                                    awards.forEach { a ->
                                        appendLine("• ${a.title}: ${a.entry.entryName} (${a.highlightValue})")
                                    }
                                }
                                val intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, text)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(intent, "مشاركة الجوائز"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.EmeraldPositive),
                            shape = AppShapes.InnerCard,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("مشاركة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(awards) { award ->
            val accent = when (award.title) {
                "ملك الجولة" -> AppColors.GoldAchievement
                "المنحوس" -> AppColors.CoralError
                "الصاروخ الصاعد" -> AppColors.EmeraldPositive
                "السقوط الحر" -> AppColors.CoralError
                else -> AppColors.PurpleLeader
            }
            val badgeIcon = when (award.title) {
                "ملك الجولة" -> Icons.Filled.EmojiEvents
                "الصاروخ الصاعد" -> Icons.Filled.Bolt
                "زعيم المزاجيين" -> Icons.Filled.WorkspacePremium
                else -> Icons.Filled.Star
            }
            val gradient = listOf(accent.copy(alpha = 0.18f), MaterialTheme.colorScheme.surface)

            AppCard(
                borderColor = accent.copy(alpha = 0.40f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(gradient))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarWithBadge(
                        entry = award.entry,
                        size = 54.dp,
                        ringColor = accent,
                        badgeIcon = badgeIcon,
                        badgeTint = accent
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = award.title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = accent
                        )
                        Text(
                            text = award.entry.entryName,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = award.subtitle,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = award.highlightValue,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        style = tabularTextStyle(),
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutAppDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.league_logo),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Column {
                    Text(
                        text = "فانتازي المزاجيين ",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "الإصدار ${BuildConfig.VERSION_NAME}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "التطبيق الرسمي لمتابعة ترتيب وجولات وتشكيلات دوري فانتازي المزاجيين مباشرة من بيانات الدوري الإنجليزي الممتاز.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "تم بناء وتصميم وتطوير التطبيق بالكامل",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "عثمان الرشيد ( الماجــيكو )",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = AppColors.EmeraldPositive
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val ctx = LocalContext.current
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/249929353130"))
                                    ctx.startActivity(intent)
                                },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF25D366).copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Chat,
                                    contentDescription = "واتساب",
                                    tint = Color(0xFF25D366)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/share/1NVbusvm43/"))
                                    ctx.startActivity(intent)
                                },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1877F2).copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = "فيسبوك",
                                    tint = Color(0xFF1877F2)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+249929353130"))
                                    ctx.startActivity(intent)
                                },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(SunnyGold.copy(alpha = 0.18f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "اتصال",
                                    tint = SunnyGold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = VibrantEmerald)
            ) {
                Text("حسناً")
            }
        }
    )
}

private fun formatDeadlineCountdown(iso: String): String {
    val deadlineMs = parseIsoDeadlineMillis(iso) ?: return "جاري حساب الوقت..."
    val diffMs = deadlineMs - System.currentTimeMillis()
    if (diffMs <= 0L) {
        return " الديدلاين قفل — الجولة جارية الآن"
    }
    val totalMinutes = diffMs / 60_000L
    val days = totalMinutes / (24 * 60)
    val hours = (totalMinutes % (24 * 60)) / 60
    val minutes = totalMinutes % 60
    return "فاضل: $days يوم • $hours ساعة • $minutes دقيقة"
}

@Composable
private fun MizajiyoonSplashOverlay(
    visible: Boolean,
    isLive: Boolean
) {
    val taglines = remember {
        listOf(
            "جهّز كابتنك.. الجولة مولعة! ",
            "التحميل جاري.. لا تتنكب في الديدلاين ",
            "دوري المزاجيين.. حيث يصنع الكابتن الفارق ",
            "الترتيب يتحدث.. شوف موقعك الآن "
        )
    }
    val tagline = remember { taglines.random() }
    var animateIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateIn = true
    }

    val logoScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (animateIn) 1f else 0.72f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_logo_scale"
    )
    val logoAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (animateIn) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "splash_logo_alpha"
    )

    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 380))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF064E3B), Color(0xFF007A4D), Color(0xFF022C22))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle night-pitch center circle and halfway line
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val lineColor = Color.White.copy(alpha = 0.08f)
                drawLine(
                    color = lineColor,
                    start = androidx.compose.ui.geometry.Offset(0f, size.height / 2f),
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2f),
                    strokeWidth = 4f
                )
                drawCircle(
                    color = lineColor,
                    radius = size.width * 0.28f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .graphicsLayer(
                        scaleX = logoScale,
                        scaleY = logoScale,
                        alpha = logoAlpha
                    )
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(SunnyGold.copy(alpha = 0.16f))
                        .border(BorderStroke(3.dp, SunnyGold), CircleShape)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.league_logo),
                        contentDescription = "شعار فانتازي المزاجيين",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Text(
                    text = "فانتازي المزاجيين",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = tagline,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = SunnyGold,
                    textAlign = TextAlign.Center
                )

                if (isLive) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ElectricCoral.copy(alpha = 0.22f))
                            .border(BorderStroke(1.dp, ElectricCoral), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = " جولة مباشرة الآن",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

