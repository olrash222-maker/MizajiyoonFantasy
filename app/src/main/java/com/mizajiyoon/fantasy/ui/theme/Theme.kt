package com.mizajiyoon.fantasy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.R

// Unified Mizajiyoon brand palette (Crimson Red x Obsidian Black x Crisp White)
val EmeraldLight = Color(0xFFC81E2B)   // Primary Crimson Red for Light Mode
val EmeraldDark = Color(0xFFE11D2A)    // Signature Crimson Red for Dark Mode
val EmeraldOnDarkText = Color(0xFFFFFFFF)
val VibrantEmerald = Color(0xFF10B981) // Kept for positive stats/rank gains
val DeepTeal = Color(0xFF14161A)       // Obsidian Charcoal accent
val SunnyGold = Color(0xFFF59E0B)
val GoldLight = Color(0xFFB45309)
val ElectricCoral = Color(0xFFF43F5E)
val SkyBlue = Color(0xFF2196F3)
val RoyalPurple = Color(0xFF7C4DFF)
val PurpleDark = Color(0xFFA78BFA)

val AppBackground = Color(0xFFF6F7F9)
val CardSurface = Color(0xFFFFFFFF)
val CardSurfaceTint = Color(0xFFFDECEF)
val TextPrimary = Color(0xFF14161A)
val TextSecondary = Color(0xFF5A6270)

val DarkBackground = Color(0xFF0F1115)
val DarkCardSurface = Color(0xFF171A21)
val DarkCardSurfaceTint = Color(0xFF222631)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFF9CA3AF)

val ChangaFont = FontFamily(
    Font(R.font.changa_bold, FontWeight.Bold),
    Font(R.font.changa_extrabold, FontWeight.ExtraBold)
)

val IbmPlexArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

private val MizajiyoonTypography = Typography(
    displayLarge = TextStyle(fontFamily = ChangaFont, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 38.sp, fontFeatureSettings = "tnum"),
    displayMedium = TextStyle(fontFamily = ChangaFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 32.sp, fontFeatureSettings = "tnum"),
    displaySmall = TextStyle(fontFamily = ChangaFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, fontFeatureSettings = "tnum"),
    headlineLarge = TextStyle(fontFamily = ChangaFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp, fontFeatureSettings = "tnum"),
    headlineMedium = TextStyle(fontFamily = ChangaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, fontFeatureSettings = "tnum"),
    headlineSmall = TextStyle(fontFamily = ChangaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp, fontFeatureSettings = "tnum"),
    titleLarge = TextStyle(fontFamily = ChangaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp, fontFeatureSettings = "tnum"),
    titleMedium = TextStyle(fontFamily = ChangaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp, fontFeatureSettings = "tnum"),
    titleSmall = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, fontFeatureSettings = "tnum"),
    bodyLarge = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp, fontFeatureSettings = "tnum"),
    bodyMedium = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp, fontFeatureSettings = "tnum"),
    bodySmall = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum"),
    labelLarge = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp, fontFeatureSettings = "tnum"),
    labelMedium = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum"),
    labelSmall = TextStyle(fontFamily = IbmPlexArabic, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 14.sp, fontFeatureSettings = "tnum")
)

private val MizajiyoonLightColorScheme = lightColorScheme(
    primary = EmeraldLight,
    onPrimary = Color.White,
    secondary = GoldLight,
    onSecondary = Color.White,
    tertiary = RoyalPurple,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceTint,
    onSurfaceVariant = TextSecondary,
    error = ElectricCoral
)

private val MizajiyoonDarkColorScheme = darkColorScheme(
    primary = EmeraldDark,
    onPrimary = EmeraldOnDarkText,
    secondary = SunnyGold,
    onSecondary = Color(0xFF2B1E00),
    tertiary = PurpleDark,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardSurfaceTint,
    onSurfaceVariant = DarkTextSecondary,
    error = ElectricCoral
)

@Composable
fun MizajiyoonTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) MizajiyoonDarkColorScheme else MizajiyoonLightColorScheme,
            typography = MizajiyoonTypography,
            content = content
        )
    }
}
