package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scores")
data class ScoreEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerName: String,
    val avatarColorIndex: Int,
    val mode: String, // "ENDLESS" or "CAMPAIGN"
    val levelNumber: Int,
    val score: Int,
    val shapesStacked: Int,
    val towerHeightCm: Int,
    val maxCombo: Int,
    val stars: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "level_progress")
data class LevelProgress(
    @PrimaryKey val levelNumber: Int,
    val unlocked: Boolean,
    val bestScore: Int = 0,
    val bestStars: Int = 0,
    val completions: Int = 0
)

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val playerName: String = "Player 1",
    val avatarColorIndex: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val dropOnRelease: Boolean = true,
    val languageCode: String = "system" // "system", "en", or "fa"
)

data class CampaignPlayerSummary(
    val playerName: String,
    val avatarColorIndex: Int,
    val totalScore: Int,
    val totalStars: Int,
    val levelsCleared: Int
)
