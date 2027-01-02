package com.mizajiyoon.fantasy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.google.firebase.messaging.FirebaseMessaging
import com.mizajiyoon.fantasy.ui.MizajiyoonApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseMessaging.getInstance().subscribeToTopic(MizajiyoonMessagingService.TOPIC_LEAGUE)
        FirebaseMessaging.getInstance().subscribeToTopic("mizajiyoon_alerts")
        val initialTab = intent?.getIntExtra(com.mizajiyoon.fantasy.ui.EXTRA_TARGET_TAB, -1) ?: -1
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MizajiyoonApp(initialTab = initialTab)
            }
        }
    }
}
