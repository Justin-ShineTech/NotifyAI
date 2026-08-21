package com.notifybrain.notifications

import com.notifybrain.rules.RawNotification
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class NotificationForwarder(
    private val configProvider: () -> NotificationForwardingConfig,
) {
    suspend fun forward(raw: RawNotification) {
        val config = configProvider()
        if (!config.canForward) {
            return
        }

        withContext(Dispatchers.IO) {
            postNotification(config, raw)
        }
    }

    private fun postNotification(
        config: NotificationForwardingConfig,
        raw: RawNotification,
    ) {
        val payload = JSONObject()
            .put("key", raw.key)
            .put("packageName", raw.packageName)
            .put("title", raw.title)
            .put("content", raw.content)
            .put("timestamp", raw.timestamp)
            .put("forwardedAt", System.currentTimeMillis())
            .toString()

        val connection = (URL(config.apiUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = config.connectTimeoutMs
            readTimeout = config.readTimeoutMs
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "NotifyBrain/0.1")
            if (config.bearerToken.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer ${config.bearerToken}")
            }
        }

        connection.use {
            outputStream.use { stream ->
                stream.write(payload.toByteArray(Charsets.UTF_8))
            }
            if (responseCode !in 200..299) {
                error("Notification forwarding API responded with HTTP $responseCode")
            }
        }
    }

    private inline fun <T> HttpURLConnection.use(block: HttpURLConnection.() -> T): T {
        return try {
            block()
        } finally {
            disconnect()
        }
    }
}
