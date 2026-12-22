package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedChannelEntity::class,
        FavoriteEntity::class,
        WatchHistoryEntity::class,
        UserAccountEntity::class,
        PlaylistSourceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShreyankDatabase : RoomDatabase() {
    abstract fun shreyankDao(): ShreyankDao

    companion object {
        @Volatile
        private var INSTANCE: ShreyankDatabase? = null

        fun getInstance(context: Context): ShreyankDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShreyankDatabase::class.java,
                    "shreyank_tv.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
