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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.GameViewModel
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.BronzeMedal
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.MintPulse
import com.example.ui.theme.NightVoid
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.SilverMedal
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LeaderboardScreen(
    viewModel: GameViewModel,
    onPlayNow: () -> Unit,
    onBack: () -> Unit
) {
    val endlessScores by viewModel.topEndlessScores.collectAsStateWithLifecycle()
    val campaignScores by viewModel.campaignLeaderboard.collectAsStateWithLifecycle()
    val profile by viewModel.playerProfile.collectAsStateWithLifecycle()
    val recentNames by viewModel.recentPlayerNames.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Endless, 1 = Campaign
    var showSwitchDialog by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NightVoid, DeepIndigo, Color(0xFF141E42))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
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
                    modifier = Modifier.testTag("leaderboard_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = TextPrimary
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.title_leaderboard),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(R.string.label_local_ranks_badge),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = ElectricCyan
                )
            }

            Surface(
                shape = CircleShape,
                color = SlateSurface,
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.6f))
            ) {
                IconButton(
                    onClick = { showSwitchDialog = true },
                    modifier = Modifier.testTag("switch_player_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = stringResource(R.string.cd_add_player),
                        tint = SolarAmber
                    )
                }
            }
        }

        // Honest cloud-sync status banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GlassPanel.copy(alpha = 0.68f),
            border = BorderStroke(1.dp, OutlineGlow.copy(alpha = 0.7f)),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
                Text(
                    text = stringResource(R.string.cloud_quota_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Segmented Tabs
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateSurface,
            border = BorderStroke(1.dp, OutlineGlow.copy(alpha = 0.6f)),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                TabChip(
                    label = stringResource(R.string.tab_endless),
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_endless")
                )
                TabChip(
                    label = stringResource(R.string.tab_campaign),
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_campaign")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Content List
        val isEmpty = if (selectedTab == 0) endlessScores.isEmpty() else campaignScores.isEmpty()
        if (isEmpty) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = SlateSurface,
                        border = BorderStroke(1.5.dp, SolarAmber.copy(alpha = 0.5f)),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = SolarAmber,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.empty_leaderboard_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_leaderboard_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onPlayNow,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = NightVoid
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("empty_leaderboard_play_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_play_now), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                if (selectedTab == 0) {
                    itemsIndexed(endlessScores, key = { _, item -> item.id }) { index, entry ->
                        LeaderboardRow(
                            rank = index + 1,
                            name = entry.playerName,
                            subtitle = stringResource(
                                R.string.label_endless_subtitle,
                                entry.shapesStacked,
                                entry.towerHeightCm,
                                entry.maxCombo.coerceAtLeast(1)
                            ),
                            scoreText = entry.score.toString(),
                            avatarColorIndex = entry.avatarColorIndex,
                            isActivePlayer = entry.playerName.equals(profile.playerName, ignoreCase = true)
                        )
                    }
                } else {
                    itemsIndexed(campaignScores, key = { _, item -> item.playerName }) { index, summary ->
                        LeaderboardRow(
                            rank = index + 1,
                            name = summary.playerName,
                            subtitle = stringResource(R.string.label_levels_cleared_format, summary.levelsCleared),
                            scoreText = summary.totalScore.toString(),
                            starsCount = summary.totalStars,
                            avatarColorIndex = summary.avatarColorIndex,
                            isActivePlayer = summary.playerName.equals(profile.playerName, ignoreCase = true)
                        )
                    }
                }
            }
        }
    }

    if (showSwitchDialog) {
        SwitchPlayerDialog(
            currentName = profile.playerName,
            currentColorIndex = profile.avatarColorIndex,
            recentNames = recentNames,
            onDismiss = { showSwitchDialog = false },
            onConfirm = { newName, colorIdx ->
                viewModel.switchPlayerName(newName, colorIdx)
                showSwitchDialog = false
            }
        )
    }
}

@Composable
private fun TabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ElectricCyan else Color.Transparent,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) NightVoid else TextSecondary
            )
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    name: String,
    subtitle: String,
    scoreText: String,
    avatarColorIndex: Int,
    isActivePlayer: Boolean,
    starsCount: Int? = null
) {
    val rankColor = when (rank) {
        1 -> GoldMedal
        2 -> SilverMedal
        3 -> BronzeMedal
        else -> TextMuted
    }
    val avatarColor = AvatarPalette.getOrElse(avatarColorIndex) { ElectricCyan }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isActivePlayer) GlassPanel else SlateSurface,
        border = BorderStroke(
            width = if (rank <= 3 || isActivePlayer) 1.4.dp else 1.dp,
            color = if (rank <= 3) rankColor.copy(alpha = 0.65f) else if (isActivePlayer) ElectricCyan.copy(alpha = 0.55f) else OutlineGlow.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank number / medal badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (rank <= 3) rankColor.copy(alpha = 0.2f) else NightVoid.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelMedium,
                    color = rankColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Avatar initial
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.firstOrNull()?.uppercase() ?: "P",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NightVoid
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = scoreText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (rank == 1) SolarAmber else MintPulse
                )
                if (starsCount != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GoldMedal,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "$starsCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldMedal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchPlayerDialog(
    currentName: String,
    currentColorIndex: Int,
    recentNames: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }
    var colorIndex by remember { mutableIntStateOf(currentColorIndex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        titleContentColor = TextPrimary,
        title = {
            Text(
                text = stringResource(R.string.title_switch_player),
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 18) nameInput = it },
                    label = { Text(stringResource(R.string.label_player_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    AvatarPalette.forEachIndexed { idx, color ->
                        Surface(
                            shape = CircleShape,
                            color = color,
                            border = if (idx == colorIndex) BorderStroke(3.dp, TextPrimary) else null,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable { colorIndex = idx }
                        ) {}
                    }
                }

                if (recentNames.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        recentNames.take(3).forEach { recent ->
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = GlassPanel,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { nameInput = recent }
                            ) {
                                Text(
                                    text = recent,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(nameInput, colorIndex) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightVoid),
                modifier = Modifier.testTag("save_player_button")
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel), color = TextSecondary)
            }
        }
    )
}
