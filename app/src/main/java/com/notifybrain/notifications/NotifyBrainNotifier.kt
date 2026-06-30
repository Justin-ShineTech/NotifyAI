package com.notifybrain.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.notifybrain.MainActivity
import com.notifybrain.R
import com.notifybrain.data.NotificationHistoryEntity
import com.notifybrain.settings.UserSettings
import kotlin.math.absoluteValue

class NotifyBrainNotifier(
    private val context: Context,
) {
    fun ensureChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_REWRITES,
            context.getString(R.string.notification_channel_rewrites_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notification_channel_rewrites_description)
        }

        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")
    fun showReplacement(history: NotificationHistoryEntity, settings: UserSettings) {
        if (!canPostNotifications()) {
            return
        }

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REWRITES)
            .setSmallIcon(settings.icon.drawableRes)
            .setColor(settings.color.argb)
            .setContentTitle(history.replacedTitle)
            .setContentText(history.replacedContent.lineSequence().firstOrNull().orEmpty())
            .setStyle(NotificationCompat.BigTextStyle().bigText(history.replacedContent))
            .setSubText(settings.sourceName)
            .setWhen(history.timestamp)
            .setShowWhen(true)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context)
            .notify(notificationId(history), notification)
    }

    private fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }

        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun notificationId(history: NotificationHistoryEntity): Int {
        val stable = if (history.id > 0) history.id else history.timestamp
        return stable.hashCode().absoluteValue
    }

    companion object {
        const val CHANNEL_REWRITES = "notifybrain_rewrites"
    }
}
