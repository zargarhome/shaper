package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ScoreEntry::class, LevelProgress::class, PlayerProfile::class],
    version = 1,
    exportSchema = false
)
abstract class ShaperDatabase : RoomDatabase() {
    abstract fun shaperDao(): ShaperDao

    companion object {
        @Volatile
        private var instance: ShaperDatabase? = null

        fun getInstance(context: Context): ShaperDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShaperDatabase::class.java,
                    "shaper_game.db"
                ).build().also { instance = it }
            }
        }
    }
}
