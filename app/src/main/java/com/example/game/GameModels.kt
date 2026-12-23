package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.BubblegumPink
import com.example.ui.theme.CoralBlaze
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CyanDeep
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintPulse
import com.example.ui.theme.OrchidDeep
import com.example.ui.theme.PinkDeep
import com.example.ui.theme.RoyalOrchid
import com.example.ui.theme.SkyDeep
import com.example.ui.theme.SkyPulse
import com.example.ui.theme.SolarAmber
import kotlin.math.cos
import kotlin.math.sin

data class Vec2(val x: Float = 0f, val y: Float = 0f) {
    operator fun plus(o: Vec2) = Vec2(x + o.x, y + o.y)
    operator fun minus(o: Vec2) = Vec2(x - o.x, y - o.y)
    operator fun times(s: Float) = Vec2(x * s, y * s)
    operator fun unaryMinus() = Vec2(-x, -y)
    infix fun dot(o: Vec2) = x * o.x + y * o.y
    infix fun cross(o: Vec2) = x * o.y - y * o.x
    fun lengthSq() = x * x + y * y
    fun length() = kotlin.math.sqrt(lengthSq())
    fun normalized(): Vec2 {
        val len = length()
        return if (len > 1e-6f) Vec2(x / len, y / len) else Vec2(0f, 1f)
    }
    fun perp() = Vec2(-y, x)
}

fun rotateVec(v: Vec2, angle: Float): Vec2 {
    val c = cos(angle)
    val s = sin(angle)
    return Vec2(v.x * c - v.y * s, v.x * s + v.y * c)
}

enum class ShapeKind(
    val displayName: String,
    val baseWidth: Float,
    val baseHeight: Float,
    val density: Float,
    val friction: Float,
    val restitution: Float,
    val isCircle: Boolean = false,
    val isHeavy: Boolean = false,
    val isBouncy: Boolean = false,
    val primaryColor: Color,
    val darkColor: Color,
    val basePoints: Int
) {
    SQUARE(
        displayName = "Cube",
        baseWidth = 1.15f,
        baseHeight = 1.15f,
        density = 1.0f,
        friction = 0.62f,
        restitution = 0.08f,
        primaryColor = CoralBlaze,
        darkColor = CoralDeep,
        basePoints = 100
    ),
    RECT_WIDE(
        displayName = "Beam",
        baseWidth = 2.6f,
        baseHeight = 0.56f,
        density = 0.78f,
        friction = 0.68f,
        restitution = 0.06f,
        primaryColor = ElectricCyan,
        darkColor = CyanDeep,
        basePoints = 130
    ),
    RECT_TALL(
        displayName = "Pillar",
        baseWidth = 0.74f,
        baseHeight = 1.95f,
        density = 0.95f,
        friction = 0.60f,
        restitution = 0.07f,
        primaryColor = SkyPulse,
        darkColor = SkyDeep,
        basePoints = 150
    ),
    TRIANGLE(
        displayName = "Prism",
        baseWidth = 1.38f,
        baseHeight = 1.22f,
        density = 0.92f,
        friction = 0.56f,
        restitution = 0.08f,
        primaryColor = MintPulse,
        darkColor = MintDeep,
        basePoints = 160
    ),
    HEXAGON(
        displayName = "Hex Gem",
        baseWidth = 1.32f,
        baseHeight = 1.16f,
        density = 1.15f,
        friction = 0.50f,
        restitution = 0.10f,
        primaryColor = RoyalOrchid,
        darkColor = OrchidDeep,
        basePoints = 175
    ),
    DIAMOND(
        displayName = "Diamond",
        baseWidth = 1.18f,
        baseHeight = 1.18f,
        density = 1.05f,
        friction = 0.58f,
        restitution = 0.09f,
        primaryColor = BubblegumPink,
        darkColor = PinkDeep,
        basePoints = 185
    ),
    HEAVY_GOLD(
        displayName = "Gold",
        baseWidth = 1.16f,
        baseHeight = 1.02f,
        density = 2.65f,
        friction = 0.74f,
        restitution = 0.03f,
        isHeavy = true,
        primaryColor = SolarAmber,
        darkColor = AmberDeep,
        basePoints = 220
    ),
    BOUNCY_PAD(
        displayName = "Rubber",
        baseWidth = 1.48f,
        baseHeight = 0.70f,
        density = 0.85f,
        friction = 0.88f,
        restitution = 0.56f,
        isBouncy = true,
        primaryColor = BubblegumPink,
        darkColor = PinkDeep,
        basePoints = 170
    ),
    ORB(
        displayName = "Orb",
        baseWidth = 1.06f,
        baseHeight = 1.06f,
        density = 1.75f,
        friction = 0.34f,
        restitution = 0.24f,
        isCircle = true,
        primaryColor = SolarAmber,
        darkColor = CoralDeep,
        basePoints = 240
    );

    fun localVertices(): List<Vec2> {
        val hw = baseWidth * 0.5f
        val hh = baseHeight * 0.5f
        return when (this) {
            SQUARE, RECT_WIDE, RECT_TALL, HEAVY_GOLD, BOUNCY_PAD -> listOf(
                Vec2(-hw, -hh),
                Vec2(hw, -hh),
                Vec2(hw, hh),
                Vec2(-hw, hh)
            )
            TRIANGLE -> listOf(
                Vec2(-hw, -hh * 0.72f),
                Vec2(hw, -hh * 0.72f),
                Vec2(0f, hh * 1.18f)
            )
            HEXAGON -> (0 until 6).map { i ->
                val a = (i * Math.PI / 3.0).toFloat()
                Vec2(cos(a) * hw, sin(a) * (hh * 1.02f))
            }
            DIAMOND -> listOf(
                Vec2(0f, -hh * 1.06f),
                Vec2(hw * 1.06f, 0f),
                Vec2(0f, hh * 1.06f),
                Vec2(-hw * 1.06f, 0f)
            )
            ORB -> emptyList()
        }
    }

    val radius: Float get() = baseWidth * 0.5f
}

enum class PlatformMode {
    STATIC,
    SEESAW,
    SWAYING,
    SEESAW_WIND
}

data class LevelConfig(
    val number: Int,
    val title: String,
    val platformWidth: Float,
    val platformMode: PlatformMode,
    val shapes: List<ShapeKind>,
    val windStrength: Float = 0f,
    val windIntervalSec: Float = 5.0f,
    val swayAmplitude: Float = 0f,
    val swaySpeed: Float = 0f,
    val seesawStiffness: Float = 3.8f,
    val holdSeconds: Float = 3.0f,
    val targetScoreTwoStar: Int = 850,
    val targetScoreThreeStar: Int = 1250
) {
    val isNarrow: Boolean get() = platformWidth < 4.5f
    val hasWind: Boolean get() = windStrength > 0.05f
    val isSeesaw: Boolean get() = platformMode == PlatformMode.SEESAW || platformMode == PlatformMode.SEESAW_WIND
    val isSwaying: Boolean get() = platformMode == PlatformMode.SWAYING
}

class RigidBody(
    val id: Int,
    val kind: ShapeKind,
    var x: Float,
    var y: Float,
    var angle: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var omega: Float = 0f,
    val isStatic: Boolean = false,
    val customWidth: Float = kind.baseWidth,
    val customHeight: Float = kind.baseHeight,
    val localVerts: List<Vec2> = kind.localVertices(),
    val isPlatform: Boolean = false
) {
    val radius: Float = if (kind.isCircle) customWidth * 0.5f else 0f
    val area: Float = if (kind.isCircle) {
        (Math.PI * radius * radius).toFloat()
    } else {
        polygonArea(localVerts)
    }
    val mass: Float = if (isStatic) 0f else (area * kind.density).coerceAtLeast(0.4f)
    val invMass: Float = if (isStatic) 0f else 1f / mass
    val inertia: Float = if (isStatic) 0f else {
        if (kind.isCircle) {
            0.5f * mass * radius * radius
        } else {
            mass * (customWidth * customWidth + customHeight * customHeight) / 10.5f
        }
    }
    val invInertia: Float = if (isStatic) 0f else 1f / inertia
    val friction: Float = if (isPlatform) 0.78f else kind.friction
    val restitution: Float = if (isPlatform) 0.05f else kind.restitution

    var hasLanded: Boolean = false
    var settleTimer: Float = 0f
    var impactFlash: Float = 0f
    var fallen: Boolean = false
    var dropTimestampMs: Long = 0L

    fun worldVertices(): List<Vec2> {
        val c = cos(angle)
        val s = sin(angle)
        return localVerts.map { v ->
            Vec2(x + v.x * c - v.y * s, y + v.x * s + v.y * c)
        }
    }

    fun maxY(): Float {
        return if (kind.isCircle) {
            y + radius
        } else {
            val c = cos(angle)
            val s = sin(angle)
            localVerts.maxOf { v -> y + v.x * s + v.y * c }
        }
    }

    fun minY(): Float {
        return if (kind.isCircle) {
            y - radius
        } else {
            val c = cos(angle)
            val s = sin(angle)
            localVerts.minOf { v -> y + v.x * s + v.y * c }
        }
    }

    companion object {
        fun polygonArea(verts: List<Vec2>): Float {
            if (verts.size < 3) return 1f
            var sum = 0f
            for (i in verts.indices) {
                val a = verts[i]
                val b = verts[(i + 1) % verts.size]
                sum += (a.x * b.y - b.x * a.y)
            }
            return kotlin.math.abs(sum) * 0.5f
        }
    }
}

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class FloatingText(
    val id: Int,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float,
    val scale: Float = 1f
)

data class WindStreak(
    val x: Float,
    val y: Float,
    val length: Float,
    val speed: Float,
    val alpha: Float
)

enum class GameMode {
    CAMPAIGN,
    ENDLESS
}

enum class GamePhase {
    AIMING,
    SETTLING,
    HOLD_COUNTDOWN,
    PAUSED,
    LEVEL_CLEAR,
    GAME_OVER
}

data class BodySnapshot(
    val id: Int,
    val kind: ShapeKind,
    val x: Float,
    val y: Float,
    val angle: Float,
    val customWidth: Float,
    val customHeight: Float,
    val isPlatform: Boolean,
    val impactFlash: Float,
    val localVerts: List<Vec2>
)

data class GameRenderState(
    val mode: GameMode = GameMode.CAMPAIGN,
    val levelConfig: LevelConfig = LevelDefinitions.levels.first(),
    val phase: GamePhase = GamePhase.AIMING,
    val bodies: List<BodySnapshot> = emptyList(),
    val platformX: Float = 0f,
    val platformY: Float = 0f,
    val platformAngle: Float = 0f,
    val platformWidth: Float = 5.4f,
    val activeShape: ShapeKind? = null,
    val activeX: Float = 0f,
    val activeY: Float = 5.8f,
    val activeAngle: Float = 0f,
    val guideLandingY: Float = 0f,
    val nextQueue: List<ShapeKind> = emptyList(),
    val score: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val shapesStacked: Int = 0,
    val totalShapesInLevel: Int = 0,
    val towerHeightCm: Int = 0,
    val holdRemainingSec: Float = 3.0f,
    val holdTotalSec: Float = 3.0f,
    val currentWind: Float = 0f,
    val windNormalized: Float = 0f,
    val cameraY: Float = 2.8f,
    val shakeIntensity: Float = 0f,
    val starsEarned: Int = 0,
    val isNewRecord: Boolean = false,
    val endlessWave: Int = 1,
    val reflexTimerSec: Float = 0f,
    val particles: List<Particle> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val windStreaks: List<WindStreak> = emptyList(),
    val timeSec: Float = 0f
)
