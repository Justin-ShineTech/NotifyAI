package com.notifybrain.notifications

import android.app.Notification
import android.service.notification.StatusBarNotification
import com.notifybrain.rules.RawNotification

object NotificationPayloadExtractor {
    fun extract(sbn: StatusBarNotification): RawNotification? {
        val notification = sbn.notification ?: return null
        val extras = notification.extras
        val title = firstNonBlank(
            extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE),
            extras.getCharSequence(Notification.EXTRA_TITLE),
            extras.getCharSequence(Notification.EXTRA_TITLE_BIG),
        )
        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.mapNotNull { it?.toString()?.takeIf(String::isNotBlank) }
            .orEmpty()
        val content = when {
            textLines.isNotEmpty() -> textLines.joinToString("\n")
            else -> firstNonBlank(
                extras.getCharSequence(Notification.EXTRA_BIG_TEXT),
                extras.getCharSequence(Notification.EXTRA_TEXT),
                extras.getCharSequence(Notification.EXTRA_SUB_TEXT),
            )
        }

        if (title.isBlank() && content.isBlank()) {
            return null
        }

        return RawNotification(
            key = sbn.key,
            packageName = sbn.packageName,
            title = title,
            content = content,
            timestamp = sbn.postTime,
        )
    }

    private fun firstNonBlank(vararg values: CharSequence?): String {
        return values
            .asSequence()
            .mapNotNull { it?.toString()?.trim() }
            .firstOrNull { it.isNotBlank() }
            .orEmpty()
    }
}
