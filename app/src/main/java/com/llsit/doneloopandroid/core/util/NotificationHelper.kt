package com.llsit.doneloopandroid.core.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.llsit.doneloopandroid.R
import com.llsit.doneloopandroid.core.toHoursMinutes

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_LIMITS  = "limits_channel"
        const val CHANNEL_SUMMARY = "summary_channel"
    }

    fun createChannels() {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_LIMITS, "Limit alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts when app limits are close or reached"
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_SUMMARY, "Daily summary",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Evening recap of your screen time"
            }
        )
    }

    fun sendWarningNotification(packageName: String, remainingMs: Long) {
        val appName = getAppLabel(packageName)
        send(
            id      = packageName.hashCode(),
            channel = CHANNEL_LIMITS,
            title   = "$appName limit warning",
            body    = "${remainingMs.toHoursMinutes()} remaining today"
        )
    }

    fun sendLimitReachedNotification(packageName: String) {
        val appName = getAppLabel(packageName)
        send(
            id      = packageName.hashCode() + 1,
            channel = CHANNEL_LIMITS,
            title   = "Time's up · $appName",
            body    = "You've reached your daily limit"
        )
    }

    fun sendDailySummaryNotification(totalMs: Long, topApp: String) {
        send(
            id      = 9999,
            channel = CHANNEL_SUMMARY,
            title   = "Today: ${totalMs.toHoursMinutes()} total",
            body    = "Most used: $topApp"
        )
    }

    private fun send(id: Int, channel: String, title: String, body: String) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    private fun getAppLabel(packageName: String): String = try {
        val info = context.packageManager.getApplicationInfo(packageName, 0)
        context.packageManager.getApplicationLabel(info).toString()
    } catch (e: Exception) { packageName }
}