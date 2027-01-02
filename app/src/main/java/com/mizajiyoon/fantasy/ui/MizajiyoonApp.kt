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
import com.mizajiyoon.fantasy.ui.components.LeagueTopBar
import com.mizajiyoon.fantasy.ui.components.LiveDot
import com.mizajiyoon.fantasy.ui.screens.ChallengesScreen
import com.mizajiyoon.fantasy.ui.screens.FixturesScreen
import com.mizajiyoon.fantasy.ui.screens.ScoutScreen
import com.mizajiyoon.fantasy.ui.screens.SquadsScreen
import com.mizajiyoon.fantasy.ui.screens.StandingsScreen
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
fun MizajiyoonApp(
    viewModel: LeagueViewModel = viewModel(),
    initialTab: Int = -1
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(initialTab) {
        if (initialTab in listOf(0, 1, 2, 3, 5)) {
            selectedTab = initialTab
        }
    }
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
    var hasAutoSelectedMySquad by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(myEntryId, state.standings) {
        if (!hasAutoSelectedMySquad && myEntryId > 0 && state.standings.isNotEmpty()) {
            val me = state.standings.firstOrNull { it.entry == myEntryId }
            if (me != null) {
                hasAutoSelectedMySquad = true
                if (state.selectedSquadManager?.entry != me.entry) {
                    viewModel.selectSquadManager(me)
                }
            }
        }
    }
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
                                    viewModel.selectSquadManager(entry)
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
                LeagueTopBar(
                    state = state,
                    myEntryId = myEntryId,
                    onLogoTap = {
                        adminTapCount++
                        if (adminTapCount >= 5) {
                            adminTapCount = 0
                            showAdminDialog = true
                        }
                    },
                    onPickMeClick = { showPickMeDialog = true },
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    onAboutClick = { showAboutDialog = true },
                    onRefreshClick = { viewModel.refresh() }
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
                                0 -> StandingsScreen(
                                    standings = state.standings,
                                    announcement = state.config.announcement,
                                    onManagerClick = viewModel::openManagerDetails,
                                    myEntryId = myEntryId
                                )
                                1 -> FixturesScreen(
                                    current = state.currentEvent,
                                    next = state.nextEvent,
                                    standings = state.standings,
                                    fixtures = state.fixtures,
                                    isLoadingFixtures = state.isLoadingFixtures
                                )
                                2 -> ScoutScreen(state.scoutPlayers, state.smartLineup, state.config.adminCaptainNote)
                                3 -> ChallengesScreen(
                                    standings = state.standings,
                                    first = state.firstManager,
                                    second = state.secondManager,
                                    awards = state.awards,
                                    onSelectFirst = viewModel::selectFirstManager,
                                    onSelectSecond = viewModel::selectSecondManager
                                )
                                5 -> SquadsScreen(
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

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "إرسال إشعار فوري (FCM)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val adminContext = LocalContext.current
                        val adminClipboard = LocalClipboardManager.current
                        OutlinedButton(
                            onClick = {
                                adminClipboard.setText(AnnotatedString("mizajiyoon_alerts"))
                                Toast.makeText(adminContext, "تم نسخ Topic: mizajiyoon_alerts", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("نسخ Topic", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://console.firebase.google.com/project/mizajiyoonfantasy/messaging")
                                )
                                adminContext.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepTeal),
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إرسال إشعار", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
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

