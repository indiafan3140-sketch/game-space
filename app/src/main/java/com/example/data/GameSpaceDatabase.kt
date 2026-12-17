package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [GameProfile::class], version = 1, exportSchema = false)
abstract class GameSpaceDatabase : RoomDatabase() {
    abstract fun gameSpaceDao(): GameSpaceDao

    companion object {
        @Volatile
        private var INSTANCE: GameSpaceDatabase? = null

        fun getInstance(context: Context): GameSpaceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameSpaceDatabase::class.java,
                    "game_space_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
