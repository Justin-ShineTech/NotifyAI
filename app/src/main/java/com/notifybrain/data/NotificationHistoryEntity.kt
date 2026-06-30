package com.notifybrain.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "NotificationHistory")
data class NotificationHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val packageName: String,
    val originalTitle: String,
    val originalContent: String,
    val replacedTitle: String,
    val replacedContent: String,
    val timestamp: Long,
)
