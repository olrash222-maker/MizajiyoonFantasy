package com.mizajiyoon.fantasy.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.R
import com.mizajiyoon.fantasy.data.StandingEntry
import com.mizajiyoon.fantasy.ui.theme.DeepTeal
import com.mizajiyoon.fantasy.ui.theme.ElectricCoral
import com.mizajiyoon.fantasy.ui.theme.RoyalPurple
import com.mizajiyoon.fantasy.ui.theme.SkyBlue
import com.mizajiyoon.fantasy.ui.theme.SunnyGold
import com.mizajiyoon.fantasy.ui.theme.VibrantEmerald
import kotlin.math.abs

@DrawableRes
fun resolveAvatarRes(entry: StandingEntry): Int? {
    val haystack = "${entry.playerName} ${entry.entryName}".lowercase()
    return when {
        haystack.contains("مهند") || haystack.contains("عطبراوي") || haystack.contains("mohannad") ||
            haystack.contains("mohanad") || haystack.contains("atbarawi") ->
            R.drawable.avatar_mohannad
        haystack.contains("عثمان") || haystack.contains("osman") || haystack.contains("othman") ->
            R.drawable.avatar_osman
        haystack.contains("محمد ابراهيم") || haystack.contains("محمد إبراهيم") ||
            (haystack.contains("moham") && haystack.contains("ibra")) ->
            R.drawable.avatar_mohammed_ibrahim
        haystack.contains("معمر") || haystack.contains("moamar") || haystack.contains("muamar") ||
            haystack.contains("moammar") || haystack.contains("muammar") ->
            R.drawable.avatar_moamar
        haystack.contains("علي الرشيد") || haystack.contains("على الرشيد") ||
            (haystack.contains("ali") && (haystack.contains("rash") || haystack.contains("rasheed") || haystack.contains("alrash"))) ->
            R.drawable.avatar_ali_alrasheed
        haystack.contains("مصعب") || haystack.contains("musab") || haystack.contains("mosaab") ||
            haystack.contains("mussab") ->
            R.drawable.avatar_musab
        haystack.contains("عامر") || haystack.contains("جاه النبي") || haystack.contains("amer") ||
            haystack.contains("amir") || haystack.contains("gah") ->
            R.drawable.avatar_amer
        haystack.contains("مرتضى") || haystack.contains("مرتضي") || haystack.contains("mortada") ||
            haystack.contains("murtada") ->
            R.drawable.avatar_mortada
        else -> null
    }
}

@Composable
fun ManagerAvatar(
    entry: StandingEntry,
    size: Dp = 44.dp,
    borderColor: Color = VibrantEmerald,
    borderWidth: Dp = 2.dp
) {
    val avatarRes = resolveAvatarRes(entry)
    val baseModifier = Modifier
        .size(size)
        .border(borderWidth, borderColor, CircleShape)
        .clip(CircleShape)

    if (avatarRes != null) {
        Image(
            painter = painterResource(id = avatarRes),
            contentDescription = entry.playerName,
            contentScale = ContentScale.Crop,
            modifier = baseModifier
        )
    } else {
        val palette = listOf(VibrantEmerald, SkyBlue, RoyalPurple, ElectricCoral, SunnyGold, DeepTeal)
        val bgColor = palette[abs(entry.entry) % palette.size]
        val initials = entry.playerName
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "م" }

        Box(
            modifier = baseModifier.background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp
            )
        }
    }
}
