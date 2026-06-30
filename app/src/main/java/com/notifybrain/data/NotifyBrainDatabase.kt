package com.notifybrain.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        NotificationHistoryEntity::class,
        RuleEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class NotifyBrainDatabase : RoomDatabase() {
    abstract fun notificationHistoryDao(): NotificationHistoryDao
    abstract fun ruleDao(): RuleDao

    companion object {
        @Volatile
        private var instance: NotifyBrainDatabase? = null

        fun getInstance(context: Context): NotifyBrainDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NotifyBrainDatabase::class.java,
                    "notifybrain.db",
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE NotificationRule ADD COLUMN useNewsReplacement INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
