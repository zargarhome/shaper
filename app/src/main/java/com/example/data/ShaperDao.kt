package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShaperDao {
    @Query("SELECT * FROM scores WHERE mode = 'ENDLESS' ORDER BY score DESC, createdAt DESC LIMIT 50")
    fun observeTopEndlessScores(): Flow<List<ScoreEntry>>

    @Query("SELECT * FROM scores WHERE mode = 'CAMPAIGN' ORDER BY score DESC, createdAt DESC LIMIT 100")
    fun observeCampaignScores(): Flow<List<ScoreEntry>>

    @Query("SELECT MAX(score) FROM scores WHERE mode = 'ENDLESS'")
    fun observeBestEndlessScore(): Flow<Int?>

    @Query("SELECT DISTINCT playerName FROM scores ORDER BY createdAt DESC LIMIT 20")
    fun observeRecentPlayerNames(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(entry: ScoreEntry)

    @Query("DELETE FROM scores")
    suspend fun clearAllScores()

    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun observeAllLevelProgress(): Flow<List<LevelProgress>>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :levelNumber LIMIT 1")
    suspend fun getLevelProgress(levelNumber: Int): LevelProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelProgress(progress: LevelProgress)

    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    fun observePlayerProfile(): Flow<PlayerProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerProfile(profile: PlayerProfile)
}
