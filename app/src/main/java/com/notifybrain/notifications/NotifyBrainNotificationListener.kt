package com.notifybrain.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.notifybrain.NotifyBrainApp
import com.notifybrain.news.NewsArticle
import com.notifybrain.rules.ProcessedNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NotifyBrainNotificationListener : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var app: NotifyBrainApp
    private lateinit var notifier: NotifyBrainNotifier
    private lateinit var notificationForwarder: NotificationForwarder

    override fun onCreate() {
        super.onCreate()
        app = application as NotifyBrainApp
        notifier = NotifyBrainNotifier(this)
        notificationForwarder = app.notificationForwarder
        notifier.ensureChannels()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        notifier.ensureChannels()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) {
            return
        }

        val settings = app.settingsStore.current()
        val raw = NotificationPayloadExtractor.extract(sbn) ?: return
        if (!NotificationFilter.shouldIntercept(raw, settings)) {
            return
        }

        serviceScope.launch {
            runCatching {
                notificationForwarder.forward(raw)
            }.onFailure { error ->
                Log.e(TAG, "Failed to forward notification", error)
            }
        }

        serviceScope.launch {
            runCatching {
                val shouldLoadNews = settings.replaceNotificationsWithNews ||
                    app.repository.requiresDynamicNews(raw)
                val newsNotification = if (shouldLoadNews) {
                    app.newsRepository.randomOrRefresh()?.toProcessedNotification()
                } else {
                    null
                }
                val overrideNotification = if (settings.replaceNotificationsWithNews) newsNotification else null
                val history = app.repository.processIncomingNotification(
                    raw = raw,
                    overrideNotification = overrideNotification,
                    dynamicNewsNotification = newsNotification,
                )
                cancelNotification(raw.key)
                notifier.showReplacement(history, settings)
            }.onFailure { error ->
                Log.e(TAG, "Failed to rewrite notification", error)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "NotifyBrainListener"
    }
}

private fun NewsArticle.toProcessedNotification(): ProcessedNotification {
    val content = buildList {
        if (summary.isNotBlank()) {
            add(summary)
        }
        if (source.isNotBlank()) {
            add("来源：$source")
        }
        if (publishedAt.isNotBlank()) {
            add("时间：$publishedAt")
        }
    }.joinToString("\n").ifBlank { "实时新闻更新" }

    return ProcessedNotification(
        title = title.ifBlank { "实时新闻" },
        content = content,
    )
}
