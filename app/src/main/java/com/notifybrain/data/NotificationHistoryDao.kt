package com.notifybrain.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationHistoryDao {
    @Query("SELECT * FROM NotificationHistory ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<NotificationHistoryEntity>>

    @Insert
    suspend fun insert(history: NotificationHistoryEntity): Long

    @Query("DELETE FROM NotificationHistory")
    suspend fun clear()
}
