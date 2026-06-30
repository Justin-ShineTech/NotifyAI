package com.notifybrain

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.notifybrain.data.NotificationHistoryEntity
import com.notifybrain.data.RuleEntity
import com.notifybrain.news.NewsFeedState
import com.notifybrain.notifications.NotificationAccessMonitor
import com.notifybrain.settings.NotificationColorOption
import com.notifybrain.settings.NotificationIconOption
import com.notifybrain.settings.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotifyBrainUiState(
    val settings: UserSettings = UserSettings(),
    val notificationAccessEnabled: Boolean = false,
    val history: List<NotificationHistoryEntity> = emptyList(),
    val rules: List<RuleEntity> = emptyList(),
    val newsFeed: NewsFeedState = NewsFeedState(),
)

class NotifyBrainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NotifyBrainApp
    private val notificationAccessEnabled = MutableStateFlow(
        NotificationAccessMonitor.isEnabled(application),
    )

    val uiState: StateFlow<NotifyBrainUiState> = combine(
        app.settingsStore.settings,
        notificationAccessEnabled,
        app.repository.history,
        app.repository.rules,
        app.newsRepository.newsState,
    ) { settings, accessEnabled, history, rules, newsFeed ->
        NotifyBrainUiState(
            settings = settings,
            notificationAccessEnabled = accessEnabled,
            history = history,
            rules = rules,
            newsFeed = newsFeed,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotifyBrainUiState(),
    )

    init {
        viewModelScope.launch {
            app.repository.ensureDefaultRules()
        }
        refreshNews()
    }

    fun refreshNotificationAccess() {
        notificationAccessEnabled.value = NotificationAccessMonitor.isEnabled(getApplication())
    }

    fun setListeningEnabled(enabled: Boolean) {
        app.settingsStore.setListeningEnabled(enabled)
    }

    fun setWeChatEnabled(enabled: Boolean) {
        app.settingsStore.setWeChatEnabled(enabled)
    }

    fun setDouyinEnabled(enabled: Boolean) {
        app.settingsStore.setDouyinEnabled(enabled)
    }

    fun setWeChatSenderFilter(sender: String) {
        app.settingsStore.setWeChatSenderFilter(sender)
    }

    fun setDouyinSenderFilter(sender: String) {
        app.settingsStore.setDouyinSenderFilter(sender)
    }

    fun setReplaceNotificationsWithNews(enabled: Boolean) {
        app.settingsStore.setReplaceNotificationsWithNews(enabled)
    }

    fun refreshNews() {
        viewModelScope.launch {
            app.newsRepository.refresh()
        }
    }

    fun setSourceName(sourceName: String) {
        app.settingsStore.setSourceName(sourceName)
    }

    fun setIcon(icon: NotificationIconOption) {
        app.settingsStore.setIcon(icon)
    }

    fun setColor(color: NotificationColorOption) {
        app.settingsStore.setColor(color)
    }

    fun upsertRule(rule: RuleEntity) {
        viewModelScope.launch {
            app.repository.upsertRule(rule)
        }
    }

    fun deleteRule(rule: RuleEntity) {
        viewModelScope.launch {
            app.repository.deleteRule(rule)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            app.repository.clearHistory()
        }
    }
}
