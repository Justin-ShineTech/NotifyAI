package com.notifybrain.notifications

import android.content.Context
import android.util.Log
import org.json.JSONObject

data class NotificationForwardingConfig(
    val enabled: Boolean = false,
    val apiUrl: String = "",
    val bearerToken: String = "",
    val connectTimeoutMs: Int = DEFAULT_TIMEOUT_MS,
    val readTimeoutMs: Int = DEFAULT_TIMEOUT_MS,
) {
    val canForward: Boolean
        get() = enabled && apiUrl.isNotBlank()

    companion object {
        private const val TAG = "NotificationForwarding"
        private const val CONFIG_FILE = "notification_forwarding.json"
        private const val DEFAULT_TIMEOUT_MS = 8_000

        fun load(context: Context): NotificationForwardingConfig {
            return runCatching {
                context.assets.open(CONFIG_FILE).bufferedReader(Charsets.UTF_8).use { reader ->
                    parse(reader.readText())
                }
            }.onFailure { error ->
                Log.e(TAG, "Failed to load $CONFIG_FILE", error)
            }.getOrDefault(NotificationForwardingConfig())
        }

        internal fun parse(json: String): NotificationForwardingConfig {
            val root = JSONObject(json)
            return NotificationForwardingConfig(
                enabled = root.optBoolean("enabled", false),
                apiUrl = root.optString("apiUrl").trim(),
                bearerToken = root.optString("bearerToken").trim(),
                connectTimeoutMs = root.optPositiveInt("connectTimeoutMs", DEFAULT_TIMEOUT_MS),
                readTimeoutMs = root.optPositiveInt("readTimeoutMs", DEFAULT_TIMEOUT_MS),
            )
        }

        private fun JSONObject.optPositiveInt(name: String, defaultValue: Int): Int {
            val value = optInt(name, defaultValue)
            return if (value > 0) value else defaultValue
        }
    }
}
