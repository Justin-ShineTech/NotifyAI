package com.notifybrain.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "notifybrain_settings",
        Context.MODE_PRIVATE,
    )

    private val mutableSettings = MutableStateFlow(readSettings())
    val settings: StateFlow<UserSettings> = mutableSettings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        mutableSettings.value = readSettings()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun current(): UserSettings = mutableSettings.value

    fun setListeningEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LISTENING_ENABLED, enabled).apply()
    }

    fun setWeChatEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WECHAT_ENABLED, enabled).apply()
    }

    fun setDouyinEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DOUYIN_ENABLED, enabled).apply()
    }

    fun setWeChatSenderFilter(sender: String) {
        prefs.edit().putString(KEY_WECHAT_SENDER_FILTER, sender.trim()).apply()
    }

    fun setDouyinSenderFilter(sender: String) {
        prefs.edit().putString(KEY_DOUYIN_SENDER_FILTER, sender.trim()).apply()
    }

    fun setReplaceNotificationsWithNews(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REPLACE_WITH_NEWS, enabled).apply()
    }

    fun setSourceName(sourceName: String) {
        prefs.edit().putString(KEY_SOURCE_NAME, sourceName.ifBlank { DEFAULT_SOURCE_NAME }).apply()
    }

    fun setIcon(icon: NotificationIconOption) {
        prefs.edit().putString(KEY_ICON, icon.name).apply()
    }

    fun setColor(color: NotificationColorOption) {
        prefs.edit().putString(KEY_COLOR, color.name).apply()
    }

    private fun readSettings(): UserSettings {
        return UserSettings(
            listeningEnabled = prefs.getBoolean(KEY_LISTENING_ENABLED, true),
            weChatEnabled = prefs.getBoolean(KEY_WECHAT_ENABLED, true),
            douyinEnabled = prefs.getBoolean(KEY_DOUYIN_ENABLED, false),
            weChatSenderFilter = prefs.getString(KEY_WECHAT_SENDER_FILTER, "").orEmpty(),
            douyinSenderFilter = prefs.getString(KEY_DOUYIN_SENDER_FILTER, "").orEmpty(),
            replaceNotificationsWithNews = prefs.getBoolean(KEY_REPLACE_WITH_NEWS, false),
            sourceName = prefs.getString(KEY_SOURCE_NAME, DEFAULT_SOURCE_NAME) ?: DEFAULT_SOURCE_NAME,
            icon = NotificationIconOption.fromName(prefs.getString(KEY_ICON, NotificationIconOption.AI.name)),
            color = NotificationColorOption.fromName(prefs.getString(KEY_COLOR, NotificationColorOption.BLUE.name)),
        )
    }

    companion object {
        private const val DEFAULT_SOURCE_NAME = "NotifyBrain"
        private const val KEY_LISTENING_ENABLED = "listening_enabled"
        private const val KEY_WECHAT_ENABLED = "wechat_enabled"
        private const val KEY_DOUYIN_ENABLED = "douyin_enabled"
        private const val KEY_WECHAT_SENDER_FILTER = "wechat_sender_filter"
        private const val KEY_DOUYIN_SENDER_FILTER = "douyin_sender_filter"
        private const val KEY_REPLACE_WITH_NEWS = "replace_with_news"
        private const val KEY_SOURCE_NAME = "source_name"
        private const val KEY_ICON = "icon"
        private const val KEY_COLOR = "color"
    }
}
