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
import com.mizajiyoon.fantasy.ui.ManagerAvatar

@Composable
fun ChallengesScreen(
    standings: List<StandingEntry>,
    first: StandingEntry?,
    second: StandingEntry?,
    awards: List<LeagueAward>,
    onSelectFirst: (StandingEntry) -> Unit,
    onSelectSecond: (StandingEntry) -> Unit
) {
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
                    standings = standings,
                    first = first,
                    second = second,
                    onSelectFirst = onSelectFirst,
                    onSelectSecond = onSelectSecond
                )
            } else {
                AwardsTab(awards)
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
                                if (kotlin.math.abs(gwDiff) >= 15) {
                                    Text(
                                        text = "فارق 🔥 (${kotlin.math.abs(gwDiff)} ن في هذه الجولة)",
                                        color = ElectricCoral,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    )
                                }
                                val compareContext = LocalContext.current
                                TextButton(
                                    onClick = {
                                        val caption = com.mizajiyoon.fantasy.ui.components.buildRoundSummaryCaption(
                                            leagueName = "فانتازي المزاجيين",
                                            roundLabel = "مقارنة 1v1",
                                            statusLine = summary,
                                            highlights = listOf(gwSummary)
                                        )
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, caption)
                                        }
                                        compareContext.startActivity(Intent.createChooser(shareIntent, "مشاركة المقارنة"))
                                    }
                                ) {
                                    Text("مشاركة المقارنة (واتساب / إكس)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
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

