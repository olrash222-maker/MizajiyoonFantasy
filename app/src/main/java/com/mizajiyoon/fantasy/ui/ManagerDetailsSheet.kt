package com.mizajiyoon.fantasy.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.data.GameweekHistory
import com.mizajiyoon.fantasy.data.StandingEntry
import com.mizajiyoon.fantasy.ui.theme.DeepTeal
import com.mizajiyoon.fantasy.ui.theme.ElectricCoral
import com.mizajiyoon.fantasy.ui.theme.SkyBlue
import com.mizajiyoon.fantasy.ui.theme.SunnyGold
import com.mizajiyoon.fantasy.ui.theme.VibrantEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerDetailsSheet(
    manager: StandingEntry,
    history: List<GameweekHistory>,
    isLoading: Boolean,
    error: String?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ManagerAvatar(
                    entry = manager,
                    size = 58.dp,
                    borderColor = VibrantEmerald,
                    borderWidth = 3.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = manager.entryName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${manager.playerName} • المركز #${manager.rank}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${manager.total}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = VibrantEmerald
                    )
                    Text(
                        text = "إجمالي النقاط",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VibrantEmerald)
                    }
                }

                error != null && history.isEmpty() -> {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = ElectricCoral.copy(alpha = 0.12f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = error,
                            color = ElectricCoral,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                history.isEmpty() -> {
                    Text(
                        text = "لا توجد بيانات جولات متاحة لهذا المدرب حالياً.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }

                else -> {
                    val bestGw = history.maxByOrNull { it.points }
                    val worstGw = history.minByOrNull { it.points }
                    val totalBenchPoints = history.sumOf { it.pointsOnBench }
                    val totalHits = history.sumOf { it.eventTransfersCost }

                    if (error != null) {
                        Text(
                            text = error,
                            color = SunnyGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val dynamicBadges = buildList {
                        if (manager.rank <= 3) add("زعيم التوب 3 👑" to SunnyGold)
                        if (totalBenchPoints >= 60) add("ملك الدكة 🪑" to SkyBlue)
                        if (totalHits >= 12) add("عاشق الهتات 💸" to ElectricCoral)
                        else if (totalHits == 0 && history.size >= 3) add("حذر ومنضبط 🛡️" to VibrantEmerald)
                    }
                    if (dynamicBadges.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            dynamicBadges.take(3).forEach { (label, badgeColor) ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(badgeColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = label,
                                        color = badgeColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Stats grid (2x2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ManagerStatCard(
                            title = "أفضل جولة",
                            value = bestGw?.let { "${it.points} ن" } ?: "-",
                            subtitle = bestGw?.let { "GW${it.event}" } ?: "",
                            accent = VibrantEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        ManagerStatCard(
                            title = "أسوأ جولة",
                            value = worstGw?.let { "${it.points} ن" } ?: "-",
                            subtitle = worstGw?.let { "GW${it.event}" } ?: "",
                            accent = ElectricCoral,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ManagerStatCard(
                            title = "نقاط الدكة",
                            value = "$totalBenchPoints ن",
                            subtitle = "مجموع الموسم",
                            accent = SkyBlue,
                            modifier = Modifier.weight(1f)
                        )
                        ManagerStatCard(
                            title = "السالب",
                            value = if (totalHits > 0) "-$totalHits ن" else "0 ن",
                            subtitle = "خصومات الانتقالات",
                            accent = SunnyGold,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Points progression chart
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "تطور النقاط عبر الجولات",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            PointsProgressionChart(
                                history = history,
                                lineColor = VibrantEmerald,
                                fillColor = VibrantEmerald.copy(alpha = 0.2f),
                                dotColor = DeepTeal
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "GW${history.first().event}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "GW${history.last().event}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagerStatCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PointsProgressionChart(
    history: List<GameweekHistory>,
    lineColor: Color,
    fillColor: Color,
    dotColor: Color
) {
    val points = history.map { it.points.toFloat() }
    val minVal = (points.minOrNull() ?: 0f)
    val maxVal = (points.maxOrNull() ?: 1f)
    val range = (maxVal - minVal).takeIf { it > 0f } ?: 1f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
            .padding(horizontal = 10.dp, vertical = 14.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
        ) {
            if (points.size == 1) {
                drawCircle(
                    color = dotColor,
                    radius = 6.dp.toPx(),
                    center = Offset(size.width / 2f, size.height / 2f)
                )
                return@Canvas
            }

            val stepX = size.width / (points.size - 1).coerceAtLeast(1)
            val coords = points.mapIndexed { index, value ->
                val normalized = (value - minVal) / range
                val x = index * stepX
                val y = size.height - (normalized * size.height)
                Offset(x, y)
            }

            val fillPath = Path().apply {
                moveTo(coords.first().x, size.height)
                coords.forEach { lineTo(it.x, it.y) }
                lineTo(coords.last().x, size.height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(fillColor, Color.Transparent)
                )
            )

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    lineTo(coords[i].x, coords[i].y)
                }
            }
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            coords.forEach { point ->
                drawCircle(
                    color = Color.White,
                    radius = 4.5.dp.toPx(),
                    center = point
                )
                drawCircle(
                    color = dotColor,
                    radius = 2.8.dp.toPx(),
                    center = point
                )
            }
        }
    }
}
