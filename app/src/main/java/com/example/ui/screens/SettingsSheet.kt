package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.GameViewModel
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NightVoid
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    viewModel: GameViewModel,
    onDismiss: () -> Unit
) {
    val profile by viewModel.playerProfile.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nameInput by remember(profile.playerName) { mutableStateOf(profile.playerName) }
    var colorIdx by remember(profile.avatarColorIndex) { mutableIntStateOf(profile.avatarColorIndex) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.title_settings),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )

            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 18) nameInput = it },
                label = { Text(stringResource(R.string.setting_player)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_player_name_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.setting_avatar_color),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AvatarPalette.forEachIndexed { idx, color ->
                        Surface(
                            shape = CircleShape,
                            color = color,
                            border = if (idx == colorIdx) BorderStroke(3.dp, TextPrimary) else null,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { colorIdx = idx }
                        ) {}
                    }
                }
            }

            HorizontalDivider(color = OutlineGlow.copy(alpha = 0.45f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.setting_language),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(
                        "system" to stringResource(R.string.lang_system),
                        "en" to stringResource(R.string.lang_english),
                        "fa" to stringResource(R.string.lang_persian)
                    )
                    options.forEach { (code, label) ->
                        val selected = profile.languageCode == code
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ElectricCyan else com.example.ui.theme.GlassPanel,
                            border = BorderStroke(
                                1.dp,
                                if (selected) ElectricCyan else OutlineGlow.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.setLanguage(code) }
                                .testTag("lang_option_$code")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) NightVoid else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = OutlineGlow.copy(alpha = 0.45f))

            SettingToggleRow(
                icon = Icons.Rounded.VolumeUp,
                title = stringResource(R.string.setting_sound),
                description = stringResource(R.string.setting_sound_desc),
                checked = profile.soundEnabled,
                onCheckedChange = { viewModel.updateProfile(profile.copy(soundEnabled = it)) },
                testTag = "toggle_sound"
            )

            SettingToggleRow(
                icon = Icons.Rounded.Vibration,
                title = stringResource(R.string.setting_haptics),
                description = stringResource(R.string.setting_haptics_desc),
                checked = profile.hapticsEnabled,
                onCheckedChange = { viewModel.updateProfile(profile.copy(hapticsEnabled = it)) },
                testTag = "toggle_haptics"
            )

            SettingToggleRow(
                icon = Icons.Rounded.TouchApp,
                title = stringResource(R.string.setting_auto_drop),
                description = stringResource(R.string.setting_auto_drop_desc),
                checked = profile.dropOnRelease,
                onCheckedChange = { viewModel.updateProfile(profile.copy(dropOnRelease = it)) },
                testTag = "toggle_drop_on_release"
            )

            Button(
                onClick = {
                    viewModel.switchPlayerName(nameInput, colorIdx)
                    onDismiss()
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightVoid),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("settings_save_button")
            ) {
                Text(stringResource(R.string.btn_save), style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = { viewModel.clearAllLocalScores() },
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("clear_scores_button")
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(stringResource(R.string.clear_scores), color = DangerRed)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = NightVoid,
                checkedTrackColor = ElectricCyan
            )
        )
    }
}
