package com.mizajiyoon.fantasy.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizajiyoon.fantasy.BuildConfig
import com.mizajiyoon.fantasy.R
import com.mizajiyoon.fantasy.ui.LeagueUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeagueTopBar(
    state: LeagueUiState,
    myEntryId: Int,
    onLogoTap: () -> Unit,
    onPickMeClick: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onAboutClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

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
                        .clickable { onLogoTap() }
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
            IconButton(onClick = onRefreshClick) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "تحديث",
                    tint = topBarTextColor
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "خيارات",
                        tint = topBarTextColor
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("اختر فريقك") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                tint = if (myEntryId > 0) AppColors.GoldAchievement else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onPickMeClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (state.isDarkMode) "الوضع الفاتح" else "الوضع الداكن") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleDarkMode()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("عن التطبيق") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onAboutClick()
                        }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
        ),
        modifier = Modifier.background(
            Brush.horizontalGradient(
                if (state.isDarkMode) {
                    listOf(AppColors.EmeraldHeaderDark, MaterialTheme.colorScheme.surface)
                } else {
                    listOf(AppColors.EmeraldHeaderLight, Color(0xFF006B5E))
                }
            )
        )
    )
}
