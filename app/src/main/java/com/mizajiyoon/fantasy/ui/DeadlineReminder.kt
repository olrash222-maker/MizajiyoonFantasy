package com.mizajiyoon.fantasy.ui

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.mizajiyoon.fantasy.MainActivity
import com.mizajiyoon.fantasy.R
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private const val CHANNEL_ID = "deadline_reminders"
private const val EXTRA_EVENT_ID = "extra_event_id"
private const val EXTRA_EVENT_NAME = "extra_event_name"
private const val EXTRA_HOURS_BEFORE = "extra_hours_before"

class DeadlineReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val eventName = intent.getStringExtra(EXTRA_EVENT_NAME) ?: "الجولة القادمة"
        val eventId = intent.getIntExtra(EXTRA_EVENT_ID, 0)
        val hoursBefore = intent.getIntExtra(EXTRA_HOURS_BEFORE, 1)

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تنبيهات الديدلاين",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيه قبل إغلاق الديدلاين بـ 3 ساعات وبساعة واحدة"
            }
            nm.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val requestCode = eventId * 10 + hoursBefore
        val contentIntent = PendingIntent.getActivity(
            context,
            requestCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeText = if (hoursBefore == 1) "ساعة واحدة" else "$hoursBefore ساعات"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("الديدلاين قرب يقفل — $eventName")
            .setContentText("متبقٍ $timeText على قفل الديدلاين. لا تنسَ ضبط تشكيلتك والكابتن.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        nm.notify(1000 + requestCode, notification)
    }
}

fun scheduleDeadlineReminderTwoHoursBefore(
    context: Context,
    eventId: Int,
    eventName: String,
    deadlineIso: String
) {
    val deadlineMillis = parseIsoDeadlineMillis(deadlineIso) ?: return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val now = System.currentTimeMillis()

    listOf(3, 1).forEach { hoursBefore ->
        val triggerAtMillis = deadlineMillis - (hoursBefore * 60 * 60 * 1000L)
        if (triggerAtMillis <= now) return@forEach

        val requestCode = eventId * 10 + hoursBefore
        val intent = Intent(context, DeadlineReminderReceiver::class.java).apply {
            putExtra(EXTRA_EVENT_ID, eventId)
            putExtra(EXTRA_EVENT_NAME, eventName)
            putExtra(EXTRA_HOURS_BEFORE, hoursBefore)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } catch (_: Exception) {
            // Ignore if alarm permission is restricted
        }
    }
}

fun parseIsoDeadlineMillis(iso: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        sdf.parse(iso)?.time
    } catch (_: Exception) {
        null
    }
}
