package com.mizajiyoon.fantasy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.R

val PitchGreen = Color(0xFF00E676)
val PitchDark = Color(0xFF0D1B1E)
val CardSurface = Color(0xFF15272B)
val CardSurfaceElevated = Color(0xFF1D3439)
val GoldAccent = Color(0xFFFFC107)
val DangerRed = Color(0xFFFF5252)
val TextPrimary = Color(0xFFF5F7F7)
val TextSecondary = Color(0xFFA7B7BA)

val IbmPlexArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

private val MizajiyoonTypography = Typography(
    displayLarge = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Bold, fontSize = 32.sp),
    headlineMedium = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Bold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Normal, fontSize = 11.sp)
)

private val MizajiyoonColorScheme = darkColorScheme(
    primary = PitchGreen,
    onPrimary = Color(0xFF062114),
    secondary = GoldAccent,
    background = PitchDark,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = DangerRed
)

@Composable
fun MizajiyoonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MizajiyoonColorScheme,
        typography = MizajiyoonTypography,
        content = content
    )
}
