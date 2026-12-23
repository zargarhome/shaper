package com.example.data

import com.example.game.LevelDefinitions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShaperRepository(private val dao: ShaperDao) {

    val topEndlessScores: Flow<List<ScoreEntry>> = dao.observeTopEndlessScores()

    val bestEndlessScore: Flow<Int> = dao.observeBestEndlessScore().map { it ?: 0 }

    val recentPlayerNames: Flow<List<String>> = dao.observeRecentPlayerNames()

    val campaignLeaderboard: Flow<List<CampaignPlayerSummary>> = dao.observeCampaignScores()
        .map { entries ->
            // Aggregate best score and best stars per (playerName, levelNumber)
            entries
                .groupBy { it.playerName.trim().lowercase() }
                .map { (_, playerEntries) ->
                    val latest = playerEntries.maxByOrNull { it.createdAt } ?: playerEntries.first()
                    val bestByLevel = playerEntries.groupBy { it.levelNumber }
                        .mapValues { (_, lvlEntries) ->
                            val bestScore = lvlEntries.maxOf { it.score }
                            val bestStars = lvlEntries.maxOf { it.stars }
                            bestScore to bestStars
                        }
                    CampaignPlayerSummary(
                        playerName = latest.playerName,
                        avatarColorIndex = latest.avatarColorIndex,
                        totalScore = bestByLevel.values.sumOf { it.first },
                        totalStars = bestByLevel.values.sumOf { it.second },
                        levelsCleared = bestByLevel.size
                    )
                }
                .sortedWith(
                    compareByDescending<CampaignPlayerSummary> { it.totalStars }
                        .thenByDescending { it.totalScore }
                )
        }

    val levelProgressMap: Flow<Map<Int, LevelProgress>> = dao.observeAllLevelProgress()
        .map { list ->
            val map = list.associateBy { it.levelNumber }.toMutableMap()
            LevelDefinitions.levels.forEach { lvl ->
                if (!map.containsKey(lvl.number)) {
                    map[lvl.number] = LevelProgress(
                        levelNumber = lvl.number,
                        unlocked = lvl.number == 1,
                        bestScore = 0,
                        bestStars = 0,
                        completions = 0
                    )
                }
            }
            map
        }

    val playerProfile: Flow<PlayerProfile> = dao.observePlayerProfile()
        .map { it ?: PlayerProfile() }

    suspend fun recordEndlessScore(
        playerName: String,
        avatarColorIndex: Int,
        score: Int,
        shapesStacked: Int,
        towerHeightCm: Int,
        maxCombo: Int
    ): Boolean {
        val currentBest = dao.getLevelProgress(0)?.bestScore ?: 0
        val cleanName = playerName.trim().ifEmpty { "Player 1" }.take(18)
        if (score > 0) {
            dao.insertScore(
                ScoreEntry(
                    playerName = cleanName,
                    avatarColorIndex = avatarColorIndex,
                    mode = "ENDLESS",
                    levelNumber = 0,
                    score = score,
                    shapesStacked = shapesStacked,
                    towerHeightCm = towerHeightCm,
                    maxCombo = maxCombo,
                    stars = 0
                )
            )
        }
        val isNewRecord = score > currentBest && score > 0
        if (isNewRecord) {
            dao.upsertLevelProgress(
                LevelProgress(
                    levelNumber = 0,
                    unlocked = true,
                    bestScore = score,
                    bestStars = 0,
                    completions = (dao.getLevelProgress(0)?.completions ?: 0) + 1
                )
            )
        }
        return isNewRecord
    }

    suspend fun recordLevelWin(
        playerName: String,
        avatarColorIndex: Int,
        levelNumber: Int,
        score: Int,
        stars: Int,
        shapesStacked: Int,
        towerHeightCm: Int,
        maxCombo: Int
    ): Boolean {
        val cleanName = playerName.trim().ifEmpty { "Player 1" }.take(18)
        val existing = dao.getLevelProgress(levelNumber)
        val isNewRecord = score > (existing?.bestScore ?: 0)

        dao.insertScore(
            ScoreEntry(
                playerName = cleanName,
                avatarColorIndex = avatarColorIndex,
                mode = "CAMPAIGN",
                levelNumber = levelNumber,
                score = score,
                shapesStacked = shapesStacked,
                towerHeightCm = towerHeightCm,
                maxCombo = maxCombo,
                stars = stars
            )
        )

        dao.upsertLevelProgress(
            LevelProgress(
                levelNumber = levelNumber,
                unlocked = true,
                bestScore = maxOf(score, existing?.bestScore ?: 0),
                bestStars = maxOf(stars, existing?.bestStars ?: 0),
                completions = (existing?.completions ?: 0) + 1
            )
        )

        // Unlock next level
        val nextLevelNum = levelNumber + 1
        if (nextLevelNum <= LevelDefinitions.levels.size) {
            val nextExisting = dao.getLevelProgress(nextLevelNum)
            if (nextExisting == null || !nextExisting.unlocked) {
                dao.upsertLevelProgress(
                    LevelProgress(
                        levelNumber = nextLevelNum,
                        unlocked = true,
                        bestScore = nextExisting?.bestScore ?: 0,
                        bestStars = nextExisting?.bestStars ?: 0,
                        completions = nextExisting?.completions ?: 0
                    )
                )
            }
        }
        return isNewRecord
    }

    suspend fun updateProfile(profile: PlayerProfile) {
        val sanitized = profile.copy(
            id = 1,
            playerName = profile.playerName.trim().ifEmpty { "Player 1" }.take(18)
        )
        dao.upsertPlayerProfile(sanitized)
    }

    suspend fun clearAllScores() {
        dao.clearAllScores()
    }
}
