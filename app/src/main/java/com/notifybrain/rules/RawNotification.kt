package com.notifybrain.rules

data class RawNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val content: String,
    val timestamp: Long,
)
