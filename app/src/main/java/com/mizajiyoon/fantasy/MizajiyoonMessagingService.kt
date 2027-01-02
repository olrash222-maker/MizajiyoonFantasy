package com.mizajiyoon.fantasy

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MizajiyoonMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "فانتازي المزاجيين"
        val body = message.notification?.body ?: message.data["body"] ?: return
        val targetTab = resolveTargetTab(message.data["target_tab"] ?: message.data["screen"])
        showNotification(title, body, targetTab)
    }

    private fun resolveTargetTab(screen: String?): Int = when (screen?.lowercase()) {
        "fixtures", "gameweek", "deadline" -> 1
        "scout" -> 2
        "challenges", "compare", "awards" -> 3
        "squads" -> 5
        else -> 0
    }

    private fun showNotification(title: String, body: String, targetTab: Int = 0) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "إشعارات فانتازي المزاجيين",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إعلانات الجولة، توصيات الكابتن، وتنبيهات الديدلاين"
            }
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(com.mizajiyoon.fantasy.ui.EXTRA_TARGET_TAB, targetTab)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            targetTab,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    companion object {
        const val CHANNEL_ID = "mizajiyoon_alerts"
        const val TOPIC_LEAGUE = "mizajiyoon_league"
    }
}
