package com.example.game

import kotlin.random.Random

object LevelDefinitions {

    val levels: List<LevelConfig> = listOf(
        LevelConfig(
            number = 1,
            title = "First Balance",
            platformWidth = 5.6f,
            platformMode = PlatformMode.STATIC,
            shapes = listOf(
                ShapeKind.RECT_WIDE,
                ShapeKind.SQUARE,
                ShapeKind.SQUARE,
                ShapeKind.RECT_WIDE,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 2.5f,
            targetScoreTwoStar = 650,
            targetScoreThreeStar = 950
        ),
        LevelConfig(
            number = 2,
            title = "Twin Pillars",
            platformWidth = 5.2f,
            platformMode = PlatformMode.STATIC,
            shapes = listOf(
                ShapeKind.RECT_TALL,
                ShapeKind.RECT_TALL,
                ShapeKind.RECT_WIDE,
                ShapeKind.SQUARE,
                ShapeKind.HEXAGON,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 2.8f,
            targetScoreTwoStar = 900,
            targetScoreThreeStar = 1300
        ),
        LevelConfig(
            number = 3,
            title = "Golden Weight",
            platformWidth = 5.0f,
            platformMode = PlatformMode.STATIC,
            shapes = listOf(
                ShapeKind.RECT_WIDE,
                ShapeKind.HEAVY_GOLD,
                ShapeKind.SQUARE,
                ShapeKind.RECT_TALL,
                ShapeKind.HEAVY_GOLD,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.0f,
            targetScoreTwoStar = 1100,
            targetScoreThreeStar = 1550
        ),
        LevelConfig(
            number = 4,
            title = "The Seesaw",
            platformWidth = 5.6f,
            platformMode = PlatformMode.SEESAW,
            seesawStiffness = 3.8f,
            shapes = listOf(
                ShapeKind.SQUARE,
                ShapeKind.SQUARE,
                ShapeKind.RECT_WIDE,
                ShapeKind.HEXAGON,
                ShapeKind.HEAVY_GOLD,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.0f,
            targetScoreTwoStar = 1150,
            targetScoreThreeStar = 1650
        ),
        LevelConfig(
            number = 5,
            title = "Breeze Valley",
            platformWidth = 5.0f,
            platformMode = PlatformMode.STATIC,
            windStrength = 2.6f,
            windIntervalSec = 4.6f,
            shapes = listOf(
                ShapeKind.RECT_WIDE,
                ShapeKind.SQUARE,
                ShapeKind.RECT_TALL,
                ShapeKind.RECT_WIDE,
                ShapeKind.HEXAGON,
                ShapeKind.SQUARE,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.0f,
            targetScoreTwoStar = 1350,
            targetScoreThreeStar = 1850
        ),
        LevelConfig(
            number = 6,
            title = "Narrow Ledge",
            platformWidth = 3.6f,
            platformMode = PlatformMode.STATIC,
            shapes = listOf(
                ShapeKind.HEAVY_GOLD,
                ShapeKind.RECT_WIDE,
                ShapeKind.RECT_TALL,
                ShapeKind.RECT_TALL,
                ShapeKind.SQUARE,
                ShapeKind.DIAMOND,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.0f,
            targetScoreTwoStar = 1400,
            targetScoreThreeStar = 1950
        ),
        LevelConfig(
            number = 7,
            title = "Rubber & Gems",
            platformWidth = 4.8f,
            platformMode = PlatformMode.STATIC,
            shapes = listOf(
                ShapeKind.BOUNCY_PAD,
                ShapeKind.HEXAGON,
                ShapeKind.RECT_WIDE,
                ShapeKind.BOUNCY_PAD,
                ShapeKind.HEXAGON,
                ShapeKind.SQUARE,
                ShapeKind.DIAMOND,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.0f,
            targetScoreTwoStar = 1550,
            targetScoreThreeStar = 2150
        ),
        LevelConfig(
            number = 8,
            title = "Swaying Stage",
            platformWidth = 4.6f,
            platformMode = PlatformMode.SWAYING,
            swayAmplitude = 1.45f,
            swaySpeed = 1.05f,
            shapes = listOf(
                ShapeKind.RECT_WIDE,
                ShapeKind.SQUARE,
                ShapeKind.HEAVY_GOLD,
                ShapeKind.RECT_WIDE,
                ShapeKind.RECT_TALL,
                ShapeKind.HEXAGON,
                ShapeKind.DIAMOND,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.2f,
            targetScoreTwoStar = 1650,
            targetScoreThreeStar = 2300
        ),
        LevelConfig(
            number = 9,
            title = "Heavy Seesaw",
            platformWidth = 5.4f,
            platformMode = PlatformMode.SEESAW,
            seesawStiffness = 3.2f,
            shapes = listOf(
                ShapeKind.HEAVY_GOLD,
                ShapeKind.HEAVY_GOLD,
                ShapeKind.RECT_WIDE,
                ShapeKind.RECT_TALL,
                ShapeKind.RECT_TALL,
                ShapeKind.HEXAGON,
                ShapeKind.BOUNCY_PAD,
                ShapeKind.DIAMOND,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.2f,
            targetScoreTwoStar = 1900,
            targetScoreThreeStar = 2600
        ),
        LevelConfig(
            number = 10,
            title = "Gale Force",
            platformWidth = 4.3f,
            platformMode = PlatformMode.SWAYING,
            swayAmplitude = 1.6f,
            swaySpeed = 1.25f,
            windStrength = 4.1f,
            windIntervalSec = 3.8f,
            shapes = listOf(
                ShapeKind.HEAVY_GOLD,
                ShapeKind.RECT_WIDE,
                ShapeKind.SQUARE,
                ShapeKind.RECT_TALL,
                ShapeKind.HEXAGON,
                ShapeKind.RECT_WIDE,
                ShapeKind.BOUNCY_PAD,
                ShapeKind.DIAMOND,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.4f,
            targetScoreTwoStar = 2050,
            targetScoreThreeStar = 2850
        ),
        LevelConfig(
            number = 11,
            title = "Orbital Cradle",
            platformWidth = 5.0f,
            platformMode = PlatformMode.STATIC,
            shapes = listOf(
                ShapeKind.RECT_WIDE,
                ShapeKind.SQUARE,
                ShapeKind.SQUARE,
                ShapeKind.ORB,
                ShapeKind.RECT_WIDE,
                ShapeKind.HEXAGON,
                ShapeKind.ORB,
                ShapeKind.HEAVY_GOLD,
                ShapeKind.DIAMOND,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.4f,
            targetScoreTwoStar = 2250,
            targetScoreThreeStar = 3100
        ),
        LevelConfig(
            number = 12,
            title = "Grand Citadel",
            platformWidth = 4.7f,
            platformMode = PlatformMode.SEESAW_WIND,
            seesawStiffness = 3.4f,
            windStrength = 3.6f,
            windIntervalSec = 4.2f,
            shapes = listOf(
                ShapeKind.HEAVY_GOLD,
                ShapeKind.RECT_WIDE,
                ShapeKind.RECT_TALL,
                ShapeKind.RECT_TALL,
                ShapeKind.RECT_WIDE,
                ShapeKind.BOUNCY_PAD,
                ShapeKind.HEXAGON,
                ShapeKind.ORB,
                ShapeKind.DIAMOND,
                ShapeKind.SQUARE,
                ShapeKind.HEAVY_GOLD,
                ShapeKind.TRIANGLE
            ),
            holdSeconds = 3.8f,
            targetScoreTwoStar = 2800,
            targetScoreThreeStar = 3850
        )
    )

    fun endlessConfig(): LevelConfig = LevelConfig(
        number = 0,
        title = "Endless Rush",
        platformWidth = 5.2f,
        platformMode = PlatformMode.STATIC,
        windStrength = 0f,
        windIntervalSec = 5.0f,
        shapes = emptyList(),
        holdSeconds = 0f
    )

    fun nextEndlessShape(stackedCount: Int): ShapeKind {
        return when {
            stackedCount == 0 -> ShapeKind.RECT_WIDE
            stackedCount < 4 -> listOf(
                ShapeKind.SQUARE,
                ShapeKind.RECT_WIDE,
                ShapeKind.HEXAGON
            ).random()
            stackedCount < 8 -> listOf(
                ShapeKind.SQUARE,
                ShapeKind.RECT_WIDE,
                ShapeKind.RECT_TALL,
                ShapeKind.TRIANGLE,
                ShapeKind.HEXAGON,
                ShapeKind.HEAVY_GOLD
            ).random()
            else -> {
                val roll = Random.nextInt(100)
                when {
                    roll < 15 -> ShapeKind.RECT_WIDE
                    roll < 30 -> ShapeKind.SQUARE
                    roll < 44 -> ShapeKind.RECT_TALL
                    roll < 56 -> ShapeKind.HEXAGON
                    roll < 68 -> ShapeKind.HEAVY_GOLD
                    roll < 80 -> ShapeKind.TRIANGLE
                    roll < 88 -> ShapeKind.BOUNCY_PAD
                    roll < 95 -> ShapeKind.DIAMOND
                    else -> ShapeKind.ORB
                }
            }
        }
    }

    fun levelTitleRes(levelNumber: Int): Int = when (levelNumber) {
        1 -> com.example.R.string.level_title_1
        2 -> com.example.R.string.level_title_2
        3 -> com.example.R.string.level_title_3
        4 -> com.example.R.string.level_title_4
        5 -> com.example.R.string.level_title_5
        6 -> com.example.R.string.level_title_6
        7 -> com.example.R.string.level_title_7
        8 -> com.example.R.string.level_title_8
        9 -> com.example.R.string.level_title_9
        10 -> com.example.R.string.level_title_10
        11 -> com.example.R.string.level_title_11
        12 -> com.example.R.string.level_title_12
        else -> com.example.R.string.level_title_endless
    }
}
