package com.secureurl.plus.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.secureurl.plus.data.local.dao.AnalyticsDao
import com.secureurl.plus.data.local.dao.ShortUrlDao
import com.secureurl.plus.data.local.entity.AnalyticsEntity
import com.secureurl.plus.data.local.entity.ShortUrlEntity

@Database(
    entities = [ShortUrlEntity::class, AnalyticsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shortUrlDao(): ShortUrlDao
    abstract fun analyticsDao(): AnalyticsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "secureurl_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
