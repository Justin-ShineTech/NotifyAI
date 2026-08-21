package com.notifybrain

import android.app.Application
import com.notifybrain.data.NotifyBrainDatabase
import com.notifybrain.data.NotificationRepository
import com.notifybrain.news.NewsRepository
import com.notifybrain.notifications.NotificationForwarder
import com.notifybrain.notifications.NotificationForwardingConfig
import com.notifybrain.settings.SettingsStore

class NotifyBrainApp : Application() {
    val database: NotifyBrainDatabase by lazy {
        NotifyBrainDatabase.getInstance(this)
    }

    val settingsStore: SettingsStore by lazy {
        SettingsStore(this)
    }

    val newsRepository: NewsRepository by lazy {
        NewsRepository()
    }

    val notificationForwardingConfig: NotificationForwardingConfig by lazy {
        NotificationForwardingConfig.load(this)
    }

    val notificationForwarder: NotificationForwarder by lazy {
        NotificationForwarder { notificationForwardingConfig }
    }

    val repository: NotificationRepository by lazy {
        NotificationRepository(
            historyDao = database.notificationHistoryDao(),
            ruleDao = database.ruleDao(),
        )
    }
}
