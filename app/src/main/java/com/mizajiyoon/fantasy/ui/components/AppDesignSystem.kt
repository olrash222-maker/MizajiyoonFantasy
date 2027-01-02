package com.mizajiyoon.fantasy.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.data.StandingEntry
import com.mizajiyoon.fantasy.ui.ManagerAvatar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Unified semantic design tokens for Mizajiyoon Fantasy.
 */
object AppColors {
    val EmeraldPositive = com.mizajiyoon.fantasy.ui.theme.EmeraldDark
    val EmeraldHeaderLight = com.mizajiyoon.fantasy.ui.theme.EmeraldLight
    val EmeraldHeaderDark = Color(0xFF062E26)
    val GoldAchievement = com.mizajiyoon.fantasy.ui.theme.SunnyGold
    val GoldOnLight = com.mizajiyoon.fantasy.ui.theme.GoldLight
    val CoralError = com.mizajiyoon.fantasy.ui.theme.ElectricCoral
    val DifficultyHard = Color(0xFFFF7043)
    val PurpleLeader = com.mizajiyoon.fantasy.ui.theme.RoyalPurple
    val PurpleOnDark = com.mizajiyoon.fantasy.ui.theme.PurpleDark
    val NeutralSlate = Color(0xFF64748B)
    val PodiumDarkTop = Color(0xFF065F46)
    val PodiumDarkBottom = Color(0xFF022C22)
}

object AppSpacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
}

object AppShapes {
    val Card: Shape = RoundedCornerShape(16.dp)
    val InnerCard: Shape = RoundedCornerShape(12.dp)
    val Sheet: Shape = RoundedCornerShape(24.dp)
    val Pill: Shape = RoundedCornerShape(50)
}

/**
 * Detect whether the current MaterialTheme surface is dark.
 */
@Composable
fun isAppDarkTheme(): Boolean {
    return MaterialTheme.colorScheme.surface.luminance() < 0.5f ||
        (MaterialTheme.colorScheme.background.luminance() < 0.5f && isSystemInDarkTheme())
}

/**
 * Unified container card: 16.dp radius, 1.dp subtle border using outlineVariant in dark mode, soft elevation in light mode.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    shape: Shape = AppShapes.Card,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isAppDarkTheme()
    val stroke = borderColor?.let { BorderStroke(1.dp, it) }
        ?: if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
    val elevation = if (isDark) 0.dp else 3.dp

    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        border = stroke,
        content = content
    )
}

/**
 * Unified inner stat/metric card: 12.dp radius with subtle 1.dp outlineVariant border in both modes.
 */
@Composable
fun AppInnerCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isAppDarkTheme()
    val stroke = borderColor?.let { BorderStroke(1.dp, it) }
        ?: BorderStroke(
            1.dp,
            if (isDark) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        )

    Card(
        modifier = modifier,
        shape = AppShapes.InnerCard,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = stroke,
        content = content
    )
}

/**
 * Avatar with a circular vector icon badge backed by Surface and 1.5.dp border.
 */
@Composable
fun AvatarWithBadge(
    entry: StandingEntry,
    size: Dp,
    ringColor: Color,
    badgeIcon: ImageVector,
    badgeTint: Color = ringColor,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.BottomEnd) {
        ManagerAvatar(
            entry = entry,
            size = size,
            borderColor = ringColor,
            borderWidth = 2.dp
        )
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(BorderStroke(1.5.dp, ringColor), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = badgeIcon,
                contentDescription = null,
                tint = badgeTint,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

/**
 * Small drawn yellow/red football card icons with clean tabular English numbers.
 */
@Composable
fun CardIconPair(
    yellowCards: Int,
    redCards: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(9.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(AppColors.GoldAchievement)
            )
            Text(
                text = formatEnNumber(yellowCards),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                style = tabularTextStyle(),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(9.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(AppColors.CoralError)
            )
            Text(
                text = formatEnNumber(redCards),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                style = tabularTextStyle(),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Performance-based color for player points pills on the pitch:
 * 10+ -> Gold, 4..9 -> Emerald, 0..3 -> Neutral Gray.
 */
fun playerPointsBadgeColor(points: Int): Color = when {
    points >= 10 -> AppColors.GoldAchievement
    points >= 4 -> AppColors.EmeraldPositive
    else -> AppColors.NeutralSlate
}

/**
 * Tabular English numeral TextStyle for crisp aligned stats.
 */
fun tabularTextStyle(base: TextStyle = TextStyle.Default): TextStyle {
    val resolvedBase = if (base.fontFamily == null) {
        base.copy(fontFamily = com.mizajiyoon.fantasy.ui.theme.IbmPlexArabic)
    } else {
        base
    }
    return resolvedBase.copy(fontFeatureSettings = "tnum")
}

fun formatEnNumber(value: Int): String = String.format(Locale.US, "%d", value)

fun formatEnDecimal(value: Double, decimals: Int = 1): String {
    return String.format(Locale.US, "%.${decimals}f", value)
}

fun formatEnTime(millis: Long): String {
    return SimpleDateFormat("HH:mm", Locale.US).format(Date(millis))
}

fun formatRelativeTimeAr(millis: Long): String {
    if (millis <= 0L) return "غير محدّث"
    val diffSec = ((System.currentTimeMillis() - millis) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> "الآن"
        diffSec < 3600L -> "قبل ${formatEnNumber((diffSec / 60L).toInt())} د"
        diffSec < 86400L -> "قبل ${formatEnNumber((diffSec / 3600L).toInt())} س"
        else -> formatEnTime(millis)
    }
}

/**
 * Small colored status dot (e.g., Live dot inside the TopAppBar).
 */
@Composable
fun LiveDot(
    color: Color = AppColors.CoralError,
    size: Dp = 7.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}

/**
 * Small rounded badge label with optional leading vector icon.
 */
@Composable
fun StatusPill(
    text: String,
    accent: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(AppShapes.Pill)
            .background(accent.copy(alpha = 0.14f))
            .border(BorderStroke(1.dp, accent.copy(alpha = 0.35f)), AppShapes.Pill)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            style = tabularTextStyle()
        )
    }
}

/**
 * Unified player card used on both the Manager Squads pitch and the Smart Lineup pitch.
 * Gives consistent jersey sizing, non-overlapping C/V badges, name pill, and bottom info pill.
 */
@Composable
fun PlayerPitchCard(
    name: String,
    pillText: String,
    pillBgColor: Color,
    pillTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCaptain: Boolean = false,
    isViceCaptain: Boolean = false,
    nameFontSize: androidx.compose.ui.unit.TextUnit = 10.5.sp,
    pillFontSize: androidx.compose.ui.unit.TextUnit = 10.sp,
    pillFontWeight: FontWeight = FontWeight.ExtraBold,
    cardBackgroundBrush: androidx.compose.ui.graphics.Brush? = null,
    cardBorderColor: Color? = null,
    cardBorderWidth: Dp = 1.dp,
    topStartBadge: (@Composable () -> Unit)? = null,
    jerseyContent: @Composable () -> Unit
) {
    val showBorder = cardBorderColor != null && (isCaptain || isViceCaptain)
    val containerModifier = modifier
        .clip(RoundedCornerShape(12.dp))
        .let { m -> if (cardBackgroundBrush != null && (isCaptain || isViceCaptain)) m.background(cardBackgroundBrush) else m }
        .let { m ->
            if (showBorder) {
                m.border(cardBorderWidth, cardBorderColor!!, RoundedCornerShape(12.dp))
            } else m
        }
        .clickable { onClick() }
        .padding(horizontal = 2.dp, vertical = 2.dp)

    androidx.compose.foundation.layout.Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = containerModifier
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            jerseyContent()
            if (topStartBadge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 1.dp)
                ) {
                    topStartBadge()
                }
            }
            if (isCaptain || isViceCaptain) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 1.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (isCaptain) AppColors.GoldAchievement else Color(0xFF38BDF8))
                        .border(BorderStroke(1.dp, Color.Black.copy(alpha = 0.35f)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isCaptain) "C" else "V",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black,
                        lineHeight = 10.sp
                    )
                }
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(Color.Black.copy(alpha = 0.58f))
                .padding(horizontal = 3.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = nameFontSize,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                .background(pillBgColor)
                .padding(horizontal = 2.dp, vertical = 1.5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = pillText,
                color = pillTextColor,
                fontWeight = pillFontWeight,
                fontSize = pillFontSize,
                style = tabularTextStyle(),
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Reusable gray skeleton card placeholder used while primary tabs load data.
 */
@Composable
fun ShimmerCardPlaceholder(
    modifier: Modifier = Modifier,
    height: Dp = 84.dp
) {
    val isDark = isAppDarkTheme()
    val placeholderColor = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.Black.copy(alpha = 0.07f)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(AppShapes.Card)
            .background(placeholderColor)
    )
}


/**
 * Reusable 3-segment Canvas Donut Gauge (Emerald / Gold / Coral) with zero external dependencies.
 */
@Composable
fun DonutGauge(
    positiveCount: Int,
    mediumCount: Int,
    lowCount: Int,
    centerTitle: String,
    centerSubtitle: String,
    size: Dp = 88.dp,
    strokeWidth: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    val total = (positiveCount + mediumCount + lowCount).coerceAtLeast(1).toFloat()
    val positiveSweep = (positiveCount / total) * 360f
    val mediumSweep = (mediumCount / total) * 360f
    val lowSweep = (lowCount / total) * 360f
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(size)) {
            val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
                width = strokeWidth.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Butt
            )
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            var start = -90f
            if (positiveSweep > 0f) {
                drawArc(
                    color = AppColors.EmeraldPositive,
                    startAngle = start,
                    sweepAngle = positiveSweep,
                    useCenter = false,
                    style = stroke
                )
                start += positiveSweep
            }
            if (mediumSweep > 0f) {
                drawArc(
                    color = AppColors.GoldAchievement,
                    startAngle = start,
                    sweepAngle = mediumSweep,
                    useCenter = false,
                    style = stroke
                )
                start += mediumSweep
            }
            if (lowSweep > 0f) {
                drawArc(
                    color = AppColors.CoralError,
                    startAngle = start,
                    sweepAngle = lowSweep,
                    useCenter = false,
                    style = stroke
                )
            }
        }
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = centerTitle,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                style = tabularTextStyle(),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerSubtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


