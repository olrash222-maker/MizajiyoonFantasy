package com.mizajiyoon.fantasy.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class JerseyPalette(
    val body: Color,
    val sleeves: Color = body,
    val collar: Color = Color.White,
    val text: Color = Color.White
)

private fun teamJerseyPalette(teamShort: String, isGoalkeeper: Boolean): JerseyPalette {
    if (isGoalkeeper) {
        return JerseyPalette(
            body = Color(0xFFFFEA00),
            sleeves = Color(0xFFD5C400),
            collar = Color(0xFF102A2E),
            text = Color(0xFF102A2E)
        )
    }

    return when (teamShort.uppercase()) {
        "ARS" -> JerseyPalette(Color(0xFFEF0107), Color.White, Color.White, Color.White)
        "AVL" -> JerseyPalette(Color(0xFF670E36), Color(0xFF95BFE5), Color(0xFF95BFE5), Color.White)
        "BOU" -> JerseyPalette(Color(0xFFDA291C), Color(0xFF111111), Color(0xFF111111), Color.White)
        "BRE" -> JerseyPalette(Color(0xFFD20000), Color.White, Color(0xFF111111), Color.White)
        "BHA" -> JerseyPalette(Color(0xFF0057B8), Color.White, Color.White, Color.White)
        "BUR" -> JerseyPalette(Color(0xFF6C1D45), Color(0xFF99D6EA), Color(0xFF99D6EA), Color.White)
        "CHE" -> JerseyPalette(Color(0xFF034694), Color(0xFF034694), Color.White, Color.White)
        "COV" -> JerseyPalette(Color(0xFF5DB7DE), Color.White, Color.White, Color(0xFF0D2B45))
        "CRY" -> JerseyPalette(Color(0xFF1B458F), Color(0xFFC4122E), Color(0xFFC4122E), Color.White)
        "EVE" -> JerseyPalette(Color(0xFF003399), Color(0xFF003399), Color.White, Color.White)
        "FUL" -> JerseyPalette(Color.White, Color(0xFF111111), Color(0xFFCC0000), Color(0xFF111111))
        "HUL" -> JerseyPalette(Color(0xFFF5A623), Color(0xFF111111), Color(0xFF111111), Color(0xFF111111))
        "IPS" -> JerseyPalette(Color(0xFF0033A0), Color(0xFF0033A0), Color.White, Color.White)
        "LEE" -> JerseyPalette(Color.White, Color(0xFF1D428A), Color(0xFFFFCD00), Color(0xFF1D428A))
        "LEI" -> JerseyPalette(Color(0xFF003090), Color(0xFF003090), Color(0xFFFDBE11), Color.White)
        "LIV" -> JerseyPalette(Color(0xFFC8102E), Color(0xFFC8102E), Color.White, Color.White)
        "MCI" -> JerseyPalette(Color(0xFF6CABDD), Color(0xFF6CABDD), Color.White, Color(0xFF0D2B45))
        "MUN" -> JerseyPalette(Color(0xFFDA291C), Color(0xFFDA291C), Color.White, Color.White)
        "NEW" -> JerseyPalette(Color(0xFF1A1A1A), Color.White, Color(0xFF1A1A1A), Color.White)
        "NFO" -> JerseyPalette(Color(0xFFDD0000), Color(0xFFDD0000), Color.White, Color.White)
        "SOU" -> JerseyPalette(Color(0xFFD71920), Color.White, Color(0xFF111111), Color.White)
        "SUN" -> JerseyPalette(Color(0xFFEB172B), Color.White, Color(0xFF111111), Color.White)
        "TOT" -> JerseyPalette(Color.White, Color.White, Color(0xFF132257), Color(0xFF132257))
        "WHU" -> JerseyPalette(Color(0xFF7A263A), Color(0xFF1BB1E7), Color(0xFF1BB1E7), Color.White)
        "WOL" -> JerseyPalette(Color(0xFFFDB913), Color(0xFFFDB913), Color(0xFF231F20), Color(0xFF231F20))
        else -> JerseyPalette(Color(0xFF00B87C), Color(0xFF007A6E), Color.White, Color.White)
    }
}

@Composable
fun JerseyIcon(
    teamShort: String,
    isGoalkeeper: Boolean = false,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val palette = teamJerseyPalette(teamShort, isGoalkeeper)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height

            // Full jersey silhouette for sleeves + torso
            val fullShirt = Path().apply {
                // Collar left
                moveTo(w * 0.34f, h * 0.12f)
                // Left shoulder to sleeve tip
                lineTo(w * 0.05f, h * 0.30f)
                lineTo(w * 0.18f, h * 0.48f)
                // Left armpit
                lineTo(w * 0.26f, h * 0.40f)
                // Left torso down
                lineTo(w * 0.24f, h * 0.92f)
                // Bottom hem
                lineTo(w * 0.76f, h * 0.92f)
                // Right torso up
                lineTo(w * 0.74f, h * 0.40f)
                // Right sleeve bottom to tip
                lineTo(w * 0.82f, h * 0.48f)
                lineTo(w * 0.95f, h * 0.30f)
                // Right shoulder to collar right
                lineTo(w * 0.66f, h * 0.12f)
                // Collar curve
                quadraticTo(w * 0.50f, h * 0.24f, w * 0.34f, h * 0.12f)
                close()
            }

            // Torso overlay (so sleeves can have a distinct club color)
            val torso = Path().apply {
                moveTo(w * 0.34f, h * 0.12f)
                lineTo(w * 0.26f, h * 0.40f)
                lineTo(w * 0.24f, h * 0.92f)
                lineTo(w * 0.76f, h * 0.92f)
                lineTo(w * 0.74f, h * 0.40f)
                lineTo(w * 0.66f, h * 0.12f)
                quadraticTo(w * 0.50f, h * 0.24f, w * 0.34f, h * 0.12f)
                close()
            }

            // Draw sleeves base
            drawPath(path = fullShirt, color = palette.sleeves)
            // Draw torso
            drawPath(path = torso, color = palette.body)
            // Draw collar accent
            val collar = Path().apply {
                moveTo(w * 0.34f, h * 0.12f)
                quadraticTo(w * 0.50f, h * 0.25f, w * 0.66f, h * 0.12f)
            }
            drawPath(
                path = collar,
                color = palette.collar,
                style = Stroke(width = w * 0.065f, join = StrokeJoin.Round)
            )
            // Subtle crisp outline
            drawPath(
                path = fullShirt,
                color = Color.Black.copy(alpha = 0.28f),
                style = Stroke(width = w * 0.03f, join = StrokeJoin.Round)
            )
        }

        Text(
            text = teamShort.take(3).uppercase(),
            color = palette.text,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 8.5.sp,
            letterSpacing = 0.3.sp
        )
    }
}
