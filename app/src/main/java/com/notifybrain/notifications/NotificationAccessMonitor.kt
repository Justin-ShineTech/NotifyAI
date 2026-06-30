package com.notifybrain.notifications

import android.content.ComponentName
import android.content.Context
import android.provider.Settings

object NotificationAccessMonitor {
    fun isEnabled(context: Context): Boolean {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners",
        ) ?: return false

        val componentName = ComponentName(
            context,
            NotifyBrainNotificationListener::class.java,
        )
        val flattened = componentName.flattenToString()
        val shortFlattened = componentName.flattenToShortString()

        return enabledListeners
            .split(":")
            .any { it.equals(flattened, ignoreCase = true) || it.equals(shortFlattened, ignoreCase = true) }
    }
}
