package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampaignPlayerSummary
import com.example.data.LevelProgress
import com.example.data.PlayerProfile
import com.example.data.ScoreEntry
import com.example.data.ShaperDatabase
import com.example.data.ShaperRepository
import com.example.game.FloatingText
import com.example.game.GameMode
import com.example.game.GamePhase
import com.example.game.GameRenderState
import com.example.game.LevelConfig
import com.example.game.LevelDefinitions
import com.example.game.Particle
import com.example.game.PlatformMode
import com.example.game.ShapeKind
import com.example.game.ShapePhysicsEngine
import com.example.game.SoundEngine
import com.example.game.WindStreak
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MintPulse
import com.example.ui.theme.SolarAmber
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

class GameViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ShaperRepository(
        ShaperDatabase.getInstance(application).shaperDao()
    )
    private val physics = ShapePhysicsEngine()
    val soundEngine = SoundEngine()

    val playerProfile: StateFlow<PlayerProfile> = repository.playerProfile
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerProfile())

    val levelProgressMap: StateFlow<Map<Int, LevelProgress>> = repository.levelProgressMap
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val topEndlessScores: StateFlow<List<ScoreEntry>> = repository.topEndlessScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val campaignLeaderboard: StateFlow<List<CampaignPlayerSummary>> = repository.campaignLeaderboard
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bestEndlessScore: StateFlow<Int> = repository.bestEndlessScore
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val recentPlayerNames: StateFlow<List<String>> = repository.recentPlayerNames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _gameState = MutableStateFlow(GameRenderState())
    val gameState: StateFlow<GameRenderState> = _gameState.asStateFlow()

    // Mutable simulation fields
    private var currentMode = GameMode.CAMPAIGN
    private var currentLevelConfig = LevelDefinitions.levels.first()
    private var currentPhase = GamePhase.AIMING
    private var prePausePhase = GamePhase.AIMING
    private val queue = ArrayDeque<ShapeKind>()
    private var activeShape: ShapeKind? = null
    private var activeX = 0f
    private var targetX = 0f
    private var activeY = 5.8f
    private var activeAngle = 0f
    private var targetAngle = 0f
    private var score = 0
    private var combo = 0
    private var maxCombo = 0
    private var shapesStacked = 0
    private var totalShapesInLevel = 0
    private var holdRemainingSec = 3.0f
    private var lastTickSecond = -1
    private var cameraY = 2.8f
    private var shakeIntensity = 0f
    private var settleCooldownSec = 0f
    private var lastDropTimeMs = 0L
    private var reflexTimerSec = 0f
    private var endlessWave = 1
    private var timeSec = 0f
    private var nextFloatingId = 1
    private var particles = mutableListOf<Particle>()
    private var floatingTexts = mutableListOf<FloatingText>()
    private var windStreaks = mutableListOf<WindStreak>()
    private var starsEarned = 0
    private var isNewRecord = false
    private var resultRecorded = false
    private var lastImpactSoundMs = 0L

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        application.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    init {
        viewModelScope.launch {
            playerProfile.collect { profile ->
                soundEngine.enabled = profile.soundEnabled
            }
        }
        setupPhysicsCallbacks()
        initWindStreaks()
    }

    private fun setupPhysicsCallbacks() {
        physics.onCollision = { event ->
            val now = System.currentTimeMillis()
            if (event.impactSpeed > 1.4f) {
                if (now - lastImpactSoundMs > 70L) {
                    lastImpactSoundMs = now
                    val heavy = event.bodyA.kind.isHeavy || event.bodyB.kind.isHeavy
                    val bouncy = event.bodyA.kind.isBouncy || event.bodyB.kind.isBouncy
                    soundEngine.playImpact(event.impactSpeed, isHeavy = heavy, isBouncy = bouncy)
                    if (event.impactSpeed > 4.2f) {
                        haptic(if (heavy) 32L else 18L)
                        shakeIntensity = max(shakeIntensity, ((event.impactSpeed - 3.5f) * 0.045f).coerceAtMost(0.32f))
                    }
                }
                spawnImpactParticles(
                    x = event.point.x,
                    y = event.point.y,
                    color = if (!event.bodyA.isPlatform) event.bodyA.kind.primaryColor else event.bodyB.kind.primaryColor,
                    count = (event.impactSpeed * 1.8f).toInt().coerceIn(4, 14)
                )
            }

            if (event.isFirstLanding && currentPhase != GamePhase.GAME_OVER && currentPhase != GamePhase.LEVEL_CLEAR) {
                val landedBody = when {
                    !event.bodyA.isPlatform && !event.bodyA.isStatic && event.bodyA.hasLanded -> event.bodyA
                    !event.bodyB.isPlatform && !event.bodyB.isStatic && event.bodyB.hasLanded -> event.bodyB
                    else -> null
                }
                if (landedBody != null) {
                    scoreLanding(landedBody.x, landedBody.y, landedBody.kind)
                }
            }
        }

        physics.onBodyFell = { body ->
            if (currentPhase != GamePhase.GAME_OVER && currentPhase != GamePhase.LEVEL_CLEAR) {
                triggerGameOver(body.x, body.y)
            }
        }
    }

    private fun scoreLanding(bx: Float, by: Float, kind: ShapeKind) {
        val elapsedSinceDrop = (System.currentTimeMillis() - lastDropTimeMs).coerceAtLeast(250L)
        val isReflexFast = elapsedSinceDrop < 2800L
        val offsetFromCenter = abs(bx - physics.platformX)
        val isPrecise = offsetFromCenter < 0.65f

        combo += 1
        maxCombo = max(maxCombo, combo)

        val basePts = kind.basePoints
        val precisionBonus = if (isPrecise) 60 else 0
        val reflexBonus = if (isReflexFast) 50 else 0
        val comboMult = 1f + ((combo - 1).coerceAtMost(6) * 0.18f)
        val earned = ((basePts + precisionBonus + reflexBonus) * comboMult).roundToInt()

        score += earned
        shapesStacked += 1

        val label = when {
            isPrecise && combo >= 3 -> localizedString(com.example.R.string.float_perfect, earned)
            isPrecise -> localizedString(com.example.R.string.float_centered, earned)
            combo >= 2 -> "+$earned ×$combo"
            else -> "+$earned"
        }
        val color = when {
            isPrecise -> SolarAmber
            combo >= 3 -> MintPulse
            else -> ElectricCyan
        }
        addFloatingText(label, bx, by + 0.85f, color, scale = if (isPrecise) 1.18f else 1.0f)
        if (combo >= 2) soundEngine.playCombo(combo)
    }

    fun startLevel(levelNumber: Int) {
        val cfg = LevelDefinitions.levels.find { it.number == levelNumber }
            ?: LevelDefinitions.levels.first()
        currentMode = GameMode.CAMPAIGN
        currentLevelConfig = cfg
        resetWorld()
        queue.clear()
        queue.addAll(cfg.shapes)
        totalShapesInLevel = cfg.shapes.size
        pullNextShape()
        pushSnapshot()
    }

    fun startEndless() {
        currentMode = GameMode.ENDLESS
        currentLevelConfig = LevelDefinitions.endlessConfig()
        resetWorld()
        queue.clear()
        repeat(4) { i ->
            queue.addLast(LevelDefinitions.nextEndlessShape(i))
        }
        totalShapesInLevel = 0
        endlessWave = 1
        pullNextShape()
        pushSnapshot()
    }

    fun restartCurrent() {
        if (currentMode == GameMode.ENDLESS) {
            startEndless()
        } else {
            startLevel(currentLevelConfig.number)
        }
    }

    fun nextLevel() {
        val nextNum = currentLevelConfig.number + 1
        if (nextNum <= LevelDefinitions.levels.size) {
            startLevel(nextNum)
        } else {
            startEndless()
        }
    }

    private fun resetWorld() {
        physics.reset(currentLevelConfig)
        currentPhase = GamePhase.AIMING
        prePausePhase = GamePhase.AIMING
        score = 0
        combo = 0
        maxCombo = 0
        shapesStacked = 0
        holdRemainingSec = currentLevelConfig.holdSeconds
        lastTickSecond = -1
        activeX = 0f
        targetX = 0f
        activeAngle = 0f
        targetAngle = 0f
        activeY = 5.4f
        cameraY = 2.6f
        shakeIntensity = 0f
        settleCooldownSec = 0f
        reflexTimerSec = 0f
        starsEarned = 0
        isNewRecord = false
        resultRecorded = false
        particles.clear()
        floatingTexts.clear()
        initWindStreaks()
    }

    private fun pullNextShape() {
        activeShape = queue.removeFirstOrNull()
        if (currentMode == GameMode.ENDLESS) {
            while (queue.size < 4) {
                queue.addLast(LevelDefinitions.nextEndlessShape(shapesStacked + queue.size + 1))
            }
            updateEndlessDifficulty()
        }
        if (activeShape != null) {
            val topY = physics.highestTowerY()
            activeY = max(5.6f, topY + 3.1f)
            activeX = 0f
            targetX = 0f
            activeAngle = 0f
            targetAngle = 0f
            currentPhase = GamePhase.AIMING
            reflexTimerSec = 0f
        } else {
            // All campaign shapes placed -> wait briefly to settle then start hold countdown
            currentPhase = GamePhase.HOLD_COUNTDOWN
            holdRemainingSec = currentLevelConfig.holdSeconds
            lastTickSecond = holdRemainingSec.toInt() + 1
        }
    }

    private fun updateEndlessDifficulty() {
        val newWave = (shapesStacked / 5) + 1
        if (newWave != endlessWave) {
            endlessWave = newWave
            addFloatingText(
                localizedString(com.example.R.string.float_wave, newWave),
                0f,
                physics.highestTowerY() + 2.2f,
                SolarAmber,
                scale = 1.4f
            )
            soundEngine.playCombo(newWave + 1)
            haptic(26L)
        }
        // Progressive difficulty curve for endless rush
        physics.windStrength = when {
            endlessWave < 2 -> 0f
            else -> ((endlessWave - 1) * 0.85f).coerceAtMost(4.8f)
        }
        physics.windIntervalSec = (5.0f - endlessWave * 0.25f).coerceAtLeast(2.8f)
        when {
            endlessWave >= 4 && physics.platformMode == PlatformMode.STATIC -> {
                physics.platformMode = PlatformMode.SWAYING
                physics.swayAmplitude = 1.2f
                physics.swaySpeed = 0.9f
            }
            endlessWave >= 6 -> {
                physics.swayAmplitude = (1.2f + (endlessWave - 4) * 0.14f).coerceAtMost(1.9f)
                physics.swaySpeed = (0.9f + (endlessWave - 4) * 0.08f).coerceAtMost(1.45f)
            }
        }
    }

    fun moveAim(worldX: Float) {
        if (currentPhase != GamePhase.AIMING) return
        val maxAim = 3.9f
        targetX = worldX.coerceIn(-maxAim, maxAim)
    }

    fun rotateActiveBy(deltaDegrees: Float) {
        if (currentPhase != GamePhase.AIMING || activeShape == null) return
        targetAngle += (deltaDegrees * PI / 180.0).toFloat()
        soundEngine.playRotate()
        haptic(10L)
    }

    fun dropActiveShape() {
        if (currentPhase != GamePhase.AIMING) return
        val shape = activeShape ?: return
        val now = System.currentTimeMillis()
        lastDropTimeMs = now
        val spawnY = max(activeY, physics.highestTowerY() + 2.4f)
        physics.spawnBody(shape, activeX, spawnY, activeAngle, now)
        activeShape = null
        currentPhase = GamePhase.SETTLING
        settleCooldownSec = 0.45f
        soundEngine.playDrop()
        haptic(16L)
        spawnImpactParticles(activeX, spawnY - 0.2f, shape.primaryColor, 5)
        pushSnapshot()
    }

    fun togglePause() {
        if (currentPhase == GamePhase.PAUSED) {
            currentPhase = prePausePhase
        } else if (currentPhase == GamePhase.AIMING || currentPhase == GamePhase.SETTLING || currentPhase == GamePhase.HOLD_COUNTDOWN) {
            prePausePhase = currentPhase
            currentPhase = GamePhase.PAUSED
        }
        pushSnapshot()
    }

    fun onFrame(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.04f)
        timeSec += dt

        if (currentPhase == GamePhase.PAUSED) return

        // Smooth input interpolation for buttery controls
        activeX += (targetX - activeX) * (dt * 18f).coerceAtMost(1f)
        activeAngle += (targetAngle - activeAngle) * (dt * 16f).coerceAtMost(1f)

        // Step physics simulation
        if (currentPhase != GamePhase.LEVEL_CLEAR) {
            physics.step(dt)
        }

        // Track settling after drop
        if (currentPhase == GamePhase.SETTLING) {
            settleCooldownSec -= dt
            val readyForNext = !physics.hasActiveFallingBody() &&
                (settleCooldownSec <= 0f || (physics.isTowerStable() && settleCooldownSec <= 0.2f))
            if (readyForNext) {
                pullNextShape()
            }
        } else if (currentPhase == GamePhase.AIMING) {
            reflexTimerSec += dt
            val desiredY = max(5.6f, physics.highestTowerY() + 3.1f)
            activeY += (desiredY - activeY) * (dt * 5.0f).coerceAtMost(1f)
        } else if (currentPhase == GamePhase.HOLD_COUNTDOWN) {
            holdRemainingSec = (holdRemainingSec - dt).coerceAtLeast(0f)
            val tick = holdRemainingSec.toInt() + 1
            if (tick != lastTickSecond && holdRemainingSec > 0f && tick <= 3) {
                lastTickSecond = tick
                soundEngine.playCountdownTick(finalTick = tick == 1)
                haptic(14L)
            }
            if (holdRemainingSec <= 0f) {
                triggerLevelClear()
            }
        }

        // Smoothly track camera upward as tower grows
        val towerTop = physics.highestTowerY()
        val desiredCamY = max(2.6f, towerTop * 0.65f + 2.2f)
        cameraY += (desiredCamY - cameraY) * (dt * 3.2f).coerceAtMost(1f)

        // Decay screen shake
        shakeIntensity = (shakeIntensity - dt * 1.4f).coerceAtLeast(0f)

        // Update particles & floating texts
        updateParticles(dt)
        updateFloatingTexts(dt)
        updateWindStreaks(dt)

        pushSnapshot()
    }

    private fun triggerLevelClear() {
        if (resultRecorded) return
        resultRecorded = true
        currentPhase = GamePhase.LEVEL_CLEAR

        // Award height bonus + clear bonus
        val heightCm = (physics.highestTowerY() * 25f).roundToInt().coerceAtLeast(0)
        score += heightCm * 2 + 250

        starsEarned = when {
            score >= currentLevelConfig.targetScoreThreeStar -> 3
            score >= currentLevelConfig.targetScoreTwoStar -> 2
            else -> 1
        }

        soundEngine.playWinFanfare()
        haptic(45L)
        repeat(32) {
            val angle = Random.nextFloat() * PI.toFloat() * 2f
            val spd = 2f + Random.nextFloat() * 5f
            particles.add(
                Particle(
                    x = (Random.nextFloat() - 0.5f) * 3f,
                    y = physics.highestTowerY() * 0.7f + 1.2f,
                    vx = kotlin.math.cos(angle) * spd,
                    vy = kotlin.math.sin(angle) * spd + 3f,
                    size = 0.14f + Random.nextFloat() * 0.14f,
                    color = listOf(ElectricCyan, SolarAmber, MintPulse, Color(0xFFFF5E62)).random(),
                    life = 1.4f,
                    maxLife = 1.4f
                )
            )
        }

        val profile = playerProfile.value
        viewModelScope.launch {
            isNewRecord = repository.recordLevelWin(
                playerName = profile.playerName,
                avatarColorIndex = profile.avatarColorIndex,
                levelNumber = currentLevelConfig.number,
                score = score,
                stars = starsEarned,
                shapesStacked = shapesStacked,
                towerHeightCm = heightCm,
                maxCombo = maxCombo
            )
            pushSnapshot()
        }
    }

    private fun triggerGameOver(fallX: Float, fallY: Float) {
        if (resultRecorded) return
        resultRecorded = true
        currentPhase = GamePhase.GAME_OVER
        activeShape = null
        shakeIntensity = 0.45f
        soundEngine.playFail()
        haptic(60L)
        spawnImpactParticles(fallX, fallY.coerceAtLeast(-2.6f), Color(0xFFFF4B6E), 18)

        if (currentMode == GameMode.ENDLESS && score > 0) {
            val profile = playerProfile.value
            val heightCm = (physics.highestTowerY() * 25f).roundToInt().coerceAtLeast(0)
            viewModelScope.launch {
                isNewRecord = repository.recordEndlessScore(
                    playerName = profile.playerName,
                    avatarColorIndex = profile.avatarColorIndex,
                    score = score,
                    shapesStacked = shapesStacked,
                    towerHeightCm = heightCm,
                    maxCombo = maxCombo
                )
                pushSnapshot()
            }
        }
    }

    private fun spawnImpactParticles(x: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = Random.nextFloat() * PI.toFloat() * 2f
            val speed = 1.2f + Random.nextFloat() * 3.8f
            val life = 0.35f + Random.nextFloat() * 0.35f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed + 1.2f,
                    size = 0.08f + Random.nextFloat() * 0.09f,
                    color = color,
                    life = life,
                    maxLife = life
                )
            )
        }
        if (particles.size > 90) {
            particles = particles.takeLast(90).toMutableList()
        }
    }

    private fun addFloatingText(text: String, x: Float, y: Float, color: Color, scale: Float = 1f) {
        floatingTexts.add(
            FloatingText(
                id = nextFloatingId++,
                text = text,
                x = x.coerceIn(-3.2f, 3.2f),
                y = y,
                color = color,
                life = 1.05f,
                maxLife = 1.05f,
                scale = scale
            )
        )
    }

    private fun updateParticles(dt: Float) {
        val updated = mutableListOf<Particle>()
        for (p in particles) {
            val newLife = p.life - dt
            if (newLife > 0f) {
                updated.add(
                    p.copy(
                        x = p.x + p.vx * dt,
                        y = p.y + p.vy * dt,
                        vy = p.vy - 9.2f * dt,
                        life = newLife
                    )
                )
            }
        }
        particles = updated
    }

    private fun updateFloatingTexts(dt: Float) {
        val updated = mutableListOf<FloatingText>()
        for (ft in floatingTexts) {
            val newLife = ft.life - dt
            if (newLife > 0f) {
                updated.add(ft.copy(y = ft.y + dt * 1.1f, life = newLife))
            }
        }
        floatingTexts = updated
    }

    private fun initWindStreaks() {
        windStreaks = (0 until 14).map {
            WindStreak(
                x = (Random.nextFloat() - 0.5f) * 12f,
                y = Random.nextFloat() * 12f - 1f,
                length = 1.0f + Random.nextFloat() * 1.8f,
                speed = 4.0f + Random.nextFloat() * 5.0f,
                alpha = 0.2f + Random.nextFloat() * 0.45f
            )
        }.toMutableList()
    }

    private fun updateWindStreaks(dt: Float) {
        val wind = physics.currentWind
        if (abs(wind) < 0.25f) return
        val dir = if (wind >= 0f) 1f else -1f
        val mag = abs(wind)
        for (i in windStreaks.indices) {
            val s = windStreaks[i]
            var nx = s.x + dir * (s.speed + mag * 1.8f) * dt
            if (nx > 7.5f) nx = -7.5f
            if (nx < -7.5f) nx = 7.5f
            windStreaks[i] = s.copy(x = nx)
        }
    }

    private fun pushSnapshot() {
        val shape = activeShape
        val landingY = if (shape != null) {
            physics.computeDropLandingY(activeX, shape, activeAngle)
        } else 0f
        val maxWind = max(currentLevelConfig.windStrength, if (currentMode == GameMode.ENDLESS) 4.8f else 0.1f)

        _gameState.value = GameRenderState(
            mode = currentMode,
            levelConfig = currentLevelConfig,
            phase = currentPhase,
            bodies = physics.snapshotBodies(),
            platformX = physics.platform.x,
            platformY = physics.platform.y,
            platformAngle = physics.platform.angle,
            platformWidth = physics.platformBaseWidth,
            activeShape = shape,
            activeX = activeX,
            activeY = activeY,
            activeAngle = activeAngle,
            guideLandingY = landingY,
            nextQueue = queue.take(3),
            score = score,
            combo = combo,
            maxCombo = maxCombo,
            shapesStacked = shapesStacked,
            totalShapesInLevel = totalShapesInLevel,
            towerHeightCm = (physics.highestTowerY() * 25f).roundToInt().coerceAtLeast(0),
            holdRemainingSec = holdRemainingSec,
            holdTotalSec = currentLevelConfig.holdSeconds.coerceAtLeast(0.1f),
            currentWind = physics.currentWind,
            windNormalized = (physics.currentWind / maxWind).coerceIn(-1f, 1f),
            cameraY = cameraY,
            shakeIntensity = shakeIntensity,
            starsEarned = starsEarned,
            isNewRecord = isNewRecord,
            endlessWave = endlessWave,
            reflexTimerSec = reflexTimerSec,
            particles = particles.toList(),
            floatingTexts = floatingTexts.toList(),
            windStreaks = windStreaks.toList(),
            timeSec = timeSec
        )
    }

    fun updateProfile(profile: PlayerProfile) {
        viewModelScope.launch {
            repository.updateProfile(profile)
        }
    }

    fun toggleSound() {
        val current = playerProfile.value
        updateProfile(current.copy(soundEnabled = !current.soundEnabled))
    }

    fun switchPlayerName(name: String, avatarColorIndex: Int? = null) {
        val current = playerProfile.value
        updateProfile(
            current.copy(
                playerName = name.trim().ifEmpty { "Player 1" }.take(18),
                avatarColorIndex = avatarColorIndex ?: current.avatarColorIndex
            )
        )
    }

    fun setLanguage(languageCode: String) {
        val current = playerProfile.value
        updateProfile(current.copy(languageCode = languageCode))
    }

    private fun localizedString(resId: Int, vararg args: Any): String {
        val app = getApplication<Application>()
        val code = playerProfile.value.languageCode
        val ctx = if (code == "fa" || code == "en") {
            val config = android.content.res.Configuration(app.resources.configuration)
            config.setLocale(java.util.Locale(code))
            app.createConfigurationContext(config)
        } else {
            app
        }
        return ctx.getString(resId, *args)
    }

    fun clearAllLocalScores() {
        viewModelScope.launch {
            repository.clearAllScores()
        }
    }

    private fun haptic(durationMs: Long) {
        if (!playerProfile.value.hapticsEnabled) return
        try {
            vibrator?.let { v ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(durationMs)
                }
            }
        } catch (_: Exception) {
            // Safe fallback on devices without vibrator service
        }
    }
}
