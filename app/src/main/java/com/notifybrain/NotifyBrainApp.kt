package com.notifybrain

import android.app.Application
import com.notifybrain.data.NotifyBrainDatabase
import com.notifybrain.data.NotificationRepository
import com.notifybrain.news.NewsRepository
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

    val repository: NotificationRepository by lazy {
        NotificationRepository(
            historyDao = database.notificationHistoryDao(),
            ruleDao = database.ruleDao(),
        )
    }
}
