package com.notifybrain.notifications

import com.notifybrain.data.AppPackages
import com.notifybrain.rules.RawNotification
import com.notifybrain.settings.UserSettings

object NotificationFilter {
    fun shouldIntercept(raw: RawNotification, settings: UserSettings): Boolean {
        if (!settings.listeningEnabled) {
            return false
        }

        val senderFilter = when (raw.packageName) {
            AppPackages.WECHAT -> {
                if (!settings.weChatEnabled) return false
                settings.weChatSenderFilter
            }

            AppPackages.DOUYIN -> {
                if (!settings.douyinEnabled) return false
                settings.douyinSenderFilter
            }

            else -> return false
        }.trim()

        if (senderFilter.isBlank()) {
            return true
        }

        return raw.title.contains(senderFilter, ignoreCase = true) ||
            raw.content.contains(senderFilter, ignoreCase = true)
    }
}
