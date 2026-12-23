package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WidthNormal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.LevelConfig
import com.example.game.LevelDefinitions
import com.example.ui.GameViewModel
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.MintPulse
import com.example.ui.theme.NightVoid
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.RoyalOrchid
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LevelSelectScreen(
    viewModel: GameViewModel,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    val progressMap by viewModel.levelProgressMap.collectAsStateWithLifecycle()
    val totalStars = progressMap.values.filter { it.levelNumber > 0 }.sumOf { it.bestStars }
    val maxStars = LevelDefinitions.levels.size * 3

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NightVoid, DeepIndigo, Color(0xFF141E42))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = SlateSurface,
                border = BorderStroke(1.dp, OutlineGlow.copy(alpha = 0.7f))
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("levels_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = TextPrimary
                    )
                }
            }

            Text(
                text = stringResource(R.string.title_levels),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = SlateSurface,
                border = BorderStroke(1.dp, GoldMedal.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldMedal, modifier = Modifier.size(16.dp))
                    Text(
                        text = stringResource(R.string.label_stars_count, totalStars, maxStars),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        // Level Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 108.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(LevelDefinitions.levels, key = { it.number }) { cfg ->
                val progress = progressMap[cfg.number]
                val unlocked = progress?.unlocked ?: (cfg.number == 1)
                val stars = progress?.bestStars ?: 0
                val bestScore = progress?.bestScore ?: 0
                LevelTile(
                    config = cfg,
                    unlocked = unlocked,
                    stars = stars,
                    bestScore = bestScore,
                    onClick = { if (unlocked) onSelectLevel(cfg.number) }
                )
            }
        }
    }
}

@Composable
private fun LevelTile(
    config: LevelConfig,
    unlocked: Boolean,
    stars: Int,
    bestScore: Int,
    onClick: () -> Unit
) {
    val accent = when {
        !unlocked -> OutlineGlow.copy(alpha = 0.4f)
        stars == 3 -> GoldMedal
        config.isSeesaw -> SolarAmber
        config.hasWind -> ElectricCyan
        config.isSwaying -> RoyalOrchid
        else -> MintPulse
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (unlocked) SlateSurface else GlassPanel.copy(alpha = 0.42f),
        border = BorderStroke(if (unlocked) 1.5.dp else 1.dp, accent.copy(alpha = if (unlocked) 0.65f else 0.3f)),
        shadowElevation = if (unlocked) 6.dp else 0.dp,
        modifier = Modifier
            .height(142.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("level_tile_${config.number}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (unlocked) Brush.verticalGradient(
                        colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent)
                    ) else Brush.verticalGradient(colors = listOf(Color.Transparent, Color.Transparent))
                )
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (!unlocked) {
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.cd_locked_level),
                    tint = TextMuted.copy(alpha = 0.6f),
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = "${config.number}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextMuted.copy(alpha = 0.65f)
                )
                Spacer(modifier = Modifier.weight(1f))
            } else {
                // Mode mini badge row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (config.isSeesaw) ModeMiniIcon(Icons.Rounded.Balance, SolarAmber)
                    if (config.hasWind) ModeMiniIcon(Icons.Rounded.Air, ElectricCyan)
                    if (config.isSwaying) ModeMiniIcon(Icons.Rounded.SwapHoriz, RoyalOrchid)
                    if (config.isNarrow) ModeMiniIcon(Icons.Rounded.WidthNormal, MintPulse)
                    if (!config.isSeesaw && !config.hasWind && !config.isSwaying && !config.isNarrow) {
                        Text(
                            text = stringResource(R.string.label_pcs_format, config.shapes.size),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TextMuted
                        )
                    }
                }

                // Level number + title
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${config.number}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(LevelDefinitions.levelTitleRes(config.number)),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                // Stars + best score
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 1..3) {
                            val earned = i <= stars
                            Icon(
                                imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = stringResource(
                                    if (earned) R.string.cd_star_earned else R.string.cd_star_empty
                                ),
                                tint = if (earned) GoldMedal else TextMuted.copy(alpha = 0.45f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (bestScore > 0) {
                        Text(
                            text = "$bestScore",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeMiniIcon(icon: ImageVector, tint: Color) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(14.dp)
    )
}
