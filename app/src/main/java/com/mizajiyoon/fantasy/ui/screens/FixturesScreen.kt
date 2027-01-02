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
import com.mizajiyoon.fantasy.ui.parseIsoDeadlineMillis

@Composable
fun FixturesScreen(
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
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = current?.let { "GW${formatEnNumber(it.id)}" } ?: "الجولة",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        style = tabularTextStyle()
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(formatEnNumber(average), color = SkyBlue, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, style = tabularTextStyle())
                            Text("المعدل", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(MaterialTheme.colorScheme.outlineVariant))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(formatEnNumber(topScore), color = VibrantEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, style = tabularTextStyle())
                            Text("الأعلى", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(MaterialTheme.colorScheme.outlineVariant))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(formatEnNumber(lowScore), color = ElectricCoral, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, style = tabularTextStyle())
                            Text("الأقل", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        next?.let { event ->
            item {
                val deadlineMs = remember(event.deadlineTime) {
                    parseIsoDeadlineMillis(event.deadlineTime)
                }
                val diffMs = (deadlineMs ?: 0L) - System.currentTimeMillis()
                val progress = if (deadlineMs != null && diffMs > 0L) {
                    (1f - (diffMs.toFloat() / (7f * 24f * 60f * 60f * 1000f))).coerceIn(0.08f, 1f)
                } else 1f

                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF14161A), Color(0xFF7F111A))
                                )
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "الديدلاين • الجولة ${formatEnNumber(event.id)}",
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.GoldAchievement,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = formatSudanTime(event.deadlineTime),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "بتوقيت الخرطوم (CAT)",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 10.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            if (deadlineMs == null || diffMs <= 0L) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (deadlineMs == null) "..." else "مغلق",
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
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(days to "ي", hours to "س", minutes to "د").forEachIndexed { idx, (num, unit) ->
                                        Column(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(Color.White.copy(alpha = 0.14f))
                                                .padding(horizontal = 8.dp, vertical = 5.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "%02d".format(num),
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                style = tabularTextStyle()
                                            )
                                            Text(
                                                text = unit,
                                                color = Color.White.copy(alpha = 0.8f),
                                                fontSize = 9.sp
                                            )
                                        }
                                        if (idx < 2) {
                                            Text(":", color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = Color(0xFFE11D2A),
                            trackColor = Color.White.copy(alpha = 0.12f)
                        )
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

