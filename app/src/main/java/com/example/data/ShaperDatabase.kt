package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ScoreEntry::class, LevelProgress::class, PlayerProfile::class],
    version = 2,
    exportSchema = false
)
abstract class ShaperDatabase : RoomDatabase() {
    abstract fun shaperDao(): ShaperDao

    companion object {
        @Volatile
        private var instance: ShaperDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE player_profile ADD COLUMN languageCode TEXT NOT NULL DEFAULT 'system'"
                )
            }
        }

        fun getInstance(context: Context): ShaperDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShaperDatabase::class.java,
                    "shaper_game.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
