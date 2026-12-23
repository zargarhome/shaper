package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.GameMode
import com.example.game.GamePhase
import com.example.game.GameRenderState
import com.example.ui.GameViewModel
import com.example.ui.components.GameCanvas
import com.example.ui.components.ShapePreviewIcon
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.CoralBlaze
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.MintPulse
import com.example.ui.theme.NightVoid
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun GamePlayScreen(
    viewModel: GameViewModel,
    onHome: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    val state by viewModel.gameState.collectAsStateWithLifecycle()
    val profile by viewModel.playerProfile.collectAsStateWithLifecycle()

    var centerPx by remember { mutableFloatStateOf(500f) }
    var pxPerUnit by remember { mutableFloatStateOf(100f) }

    // Frame-synced simulation loop
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nowNanos ->
                if (lastNanos != 0L) {
                    val dt = (nowNanos - lastNanos) / 1_000_000_000f
                    viewModel.onFrame(dt)
                }
                lastNanos = nowNanos
            }
        }
    }

    BackHandler {
        if (state.phase == GamePhase.PAUSED || state.phase == GamePhase.LEVEL_CLEAR || state.phase == GamePhase.GAME_OVER) {
            onHome()
        } else {
            viewModel.togglePause()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightVoid)
    ) {
        // Full-bleed interactive physics canvas
        GameCanvas(
            state = state,
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_canvas")
                .pointerInput(profile.dropOnRelease) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (pxPerUnit > 0f) {
                                viewModel.moveAim((offset.x - centerPx) / pxPerUnit)
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            if (pxPerUnit > 0f) {
                                viewModel.moveAim((change.position.x - centerPx) / pxPerUnit)
                            }
                        },
                        onDragEnd = {
                            if (profile.dropOnRelease) {
                                viewModel.dropActiveShape()
                            }
                        }
                    )
                },
            onWorldWidthReady = { cx, ppu ->
                centerPx = cx
                pxPerUnit = ppu
            }
        )

        // Top HUD overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pause button
                Surface(
                    shape = CircleShape,
                    color = SlateSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, OutlineGlow.copy(alpha = 0.7f))
                ) {
                    IconButton(
                        onClick = { viewModel.togglePause() },
                        modifier = Modifier.testTag("pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.cd_pause),
                            tint = TextPrimary
                        )
                    }
                }

                // Center Score + Level/Wave badge
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.score.toString(),
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp),
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = GlassPanel.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (state.mode == GameMode.ENDLESS) {
                                    "${stringResource(R.string.label_wave)} ${state.endlessWave}"
                                } else {
                                    stringResource(R.string.label_level_format, state.levelConfig.number)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        if (state.combo >= 2) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = SolarAmber.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = stringResource(R.string.label_combo_format, state.combo),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NightVoid,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Sound toggle button
                Surface(
                    shape = CircleShape,
                    color = SlateSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, OutlineGlow.copy(alpha = 0.7f))
                ) {
                    IconButton(
                        onClick = { viewModel.toggleSound() },
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (profile.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            tint = if (profile.soundEnabled) ElectricCyan else TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary HUD Row: Upcoming Queue + Wind Indicator + Remaining Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // NEXT shape queue tray
                if (state.nextQueue.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SlateSurface.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, OutlineGlow.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.label_next),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            state.nextQueue.forEach { shapeKind ->
                                ShapePreviewIcon(kind = shapeKind, size = 24.dp)
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Active Wind Gauge
                if (abs(state.currentWind) > 0.25f) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElectricCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            val arrow = if (state.currentWind > 0f) "→" else "←"
                            Text(
                                text = "$arrow ${(abs(state.currentWind) * 10).toInt() / 10f}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                        }
                    }
                }

                // Tower Height & Progress pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SlateSurface.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, OutlineGlow.copy(alpha = 0.6f))
                ) {
                    val label = if (state.mode == GameMode.CAMPAIGN && state.totalShapesInLevel > 0) {
                        "${state.shapesStacked}/${state.totalShapesInLevel}"
                    } else {
                        "${state.towerHeightCm}cm"
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MintPulse,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Dramatic HOLD STEADY ring when final shape dropped
        AnimatedVisibility(
            visible = state.phase == GamePhase.HOLD_COUNTDOWN,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 140.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = NightVoid.copy(alpha = 0.82f),
                border = BorderStroke(2.dp, MintPulse.copy(alpha = 0.7f)),
                modifier = Modifier.size(124.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val progress = (state.holdRemainingSec / state.holdTotalSec).coerceIn(0f, 1f)
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(110.dp),
                        color = MintPulse,
                        trackColor = MintPulse.copy(alpha = 0.2f),
                        strokeWidth = 7.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%.1f", state.holdRemainingSec),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MintPulse
                        )
                        Text(
                            text = stringResource(R.string.label_hold),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Bottom Controls Dock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.phase == GamePhase.AIMING && state.shapesStacked == 0) {
                Text(
                    text = stringResource(R.string.label_drag_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Row(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rotate Left
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SlateSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, OutlineGlow),
                    shadowElevation = 6.dp
                ) {
                    IconButton(
                        onClick = { viewModel.rotateActiveBy(15f) },
                        modifier = Modifier
                            .size(width = 64.dp, height = 58.dp)
                            .testTag("rotate_left_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.RotateLeft,
                            contentDescription = stringResource(R.string.cd_rotate_left),
                            tint = ElectricCyan,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                // Big tactile DROP button
                Button(
                    onClick = { viewModel.dropActiveShape() },
                    enabled = state.phase == GamePhase.AIMING,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = NightVoid,
                        disabledContainerColor = GlassPanel.copy(alpha = 0.6f),
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("drop_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = stringResource(R.string.cd_drop_shape),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_drop),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    )
                }

                // Rotate Right
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SlateSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, OutlineGlow),
                    shadowElevation = 6.dp
                ) {
                    IconButton(
                        onClick = { viewModel.rotateActiveBy(-15f) },
                        modifier = Modifier
                            .size(width = 64.dp, height = 58.dp)
                            .testTag("rotate_right_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                            contentDescription = stringResource(R.string.cd_rotate_right),
                            tint = ElectricCyan,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Active player indicator pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val dotColor = AvatarPalette.getOrElse(profile.avatarColorIndex) { ElectricCyan }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = profile.playerName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.8f)
                )
            }
        }

        // PAUSE Overlay
        if (state.phase == GamePhase.PAUSED) {
            GameOverlayCard(
                title = stringResource(R.string.title_paused),
                accentColor = ElectricCyan
            ) {
                Button(
                    onClick = { viewModel.togglePause() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("resume_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightVoid)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { viewModel.restartCurrent() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_restart_button"),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, OutlineGlow)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = TextPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_retry), color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_home_button"),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, OutlineGlow)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = TextSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_home), color = TextSecondary)
                }
            }
        }

        // LEVEL CLEAR Overlay
        if (state.phase == GamePhase.LEVEL_CLEAR) {
            GameOverlayCard(
                title = stringResource(R.string.title_level_clear),
                accentColor = MintPulse,
                isNewRecord = state.isNewRecord
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    for (i in 1..3) {
                        val earned = i <= state.starsEarned
                        Icon(
                            imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = stringResource(
                                if (earned) R.string.cd_star_earned else R.string.cd_star_empty
                            ),
                            tint = if (earned) GoldMedal else TextMuted.copy(alpha = 0.5f),
                            modifier = Modifier.size(if (i == 2) 52.dp else 42.dp)
                        )
                    }
                }
                Text(
                    text = "${state.score}",
                    style = MaterialTheme.typography.displayMedium,
                    color = SolarAmber
                )
                Spacer(modifier = Modifier.height(12.dp))
                StatsStrip(state)
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = { viewModel.nextLevel() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("next_level_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintPulse, contentColor = NightVoid)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_next_level), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { viewModel.restartCurrent() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("win_retry_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, OutlineGlow)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = onHome,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("win_home_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, OutlineGlow)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, tint = TextPrimary)
                    }
                }
            }
        }

        // GAME OVER Overlay
        if (state.phase == GamePhase.GAME_OVER) {
            GameOverlayCard(
                title = if (state.mode == GameMode.ENDLESS) {
                    stringResource(R.string.title_endless_over)
                } else {
                    stringResource(R.string.title_game_over)
                },
                accentColor = if (state.mode == GameMode.ENDLESS) SolarAmber else CoralBlaze,
                isNewRecord = state.isNewRecord
            ) {
                Text(
                    text = "${state.score}",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (state.mode == GameMode.ENDLESS) SolarAmber else TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                StatsStrip(state)
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = { viewModel.restartCurrent() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("retry_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightVoid)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_retry), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onOpenLeaderboard,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gameover_leaderboard_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, OutlineGlow)
                    ) {
                        Text(stringResource(R.string.btn_leaderboard), color = SolarAmber, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onHome,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gameover_home_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, OutlineGlow)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, tint = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsStrip(state: GameRenderState) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NightVoid.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, OutlineGlow.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(stringResource(R.string.stat_stacked), "${state.shapesStacked}")
            StatItem(stringResource(R.string.stat_max_combo), "×${state.maxCombo.coerceAtLeast(1)}")
            StatItem(stringResource(R.string.stat_tower_height), "${state.towerHeightCm}cm")
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun GameOverlayCard(
    title: String,
    accentColor: Color,
    isNewRecord: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightVoid.copy(alpha = 0.68f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = SlateSurface,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.6f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accentColor.copy(alpha = 0.14f), Color.Transparent)
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isNewRecord) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = SolarAmber,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.new_record_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = NightVoid,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = accentColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                content()
            }
        }
    }
}
