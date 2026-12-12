package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PostEntity::class,
        CommentEntity::class,
        StoryEntity::class,
        UserProfileEntity::class,
        CreatorEntity::class,
        DirectMessageEntity::class,
        ActivityLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class ZippoDatabase : RoomDatabase() {
    abstract fun zippoDao(): ZippoDao

    companion object {
        @Volatile
        private var INSTANCE: ZippoDatabase? = null

        fun getInstance(context: Context): ZippoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZippoDatabase::class.java,
                    "zippo_local.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
