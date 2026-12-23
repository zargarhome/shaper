package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameViewModel
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.theme.NightVoid
import com.example.ui.theme.ShaperTheme

sealed interface ShaperRoute {
    data object Home : ShaperRoute
    data object Levels : ShaperRoute
    data object Leaderboard : ShaperRoute
    data object Playing : ShaperRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NightVoid.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(NightVoid.toArgb())
        )
        setContent {
            ShaperTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = NightVoid
                ) {
                    ShaperApp()
                }
            }
        }
    }
}

@Composable
fun ShaperApp(viewModel: GameViewModel = viewModel()) {
    var route by remember { mutableStateOf<ShaperRoute>(ShaperRoute.Home) }
    var showSettings by remember { mutableStateOf(false) }

    Crossfade(
        targetState = route,
        animationSpec = tween(220),
        label = "shaperNav"
    ) { current ->
        when (current) {
            ShaperRoute.Home -> HomeScreen(
                viewModel = viewModel,
                onPlayNextLevel = { lvl ->
                    viewModel.startLevel(lvl)
                    route = ShaperRoute.Playing
                },
                onPlayEndless = {
                    viewModel.startEndless()
                    route = ShaperRoute.Playing
                },
                onOpenLevels = { route = ShaperRoute.Levels },
                onOpenLeaderboard = { route = ShaperRoute.Leaderboard },
                onOpenSettings = { showSettings = true }
            )

            ShaperRoute.Levels -> LevelSelectScreen(
                viewModel = viewModel,
                onSelectLevel = { lvl ->
                    viewModel.startLevel(lvl)
                    route = ShaperRoute.Playing
                },
                onBack = { route = ShaperRoute.Home }
            )

            ShaperRoute.Leaderboard -> LeaderboardScreen(
                viewModel = viewModel,
                onPlayNow = {
                    viewModel.startEndless()
                    route = ShaperRoute.Playing
                },
                onBack = { route = ShaperRoute.Home }
            )

            ShaperRoute.Playing -> GamePlayScreen(
                viewModel = viewModel,
                onHome = { route = ShaperRoute.Home },
                onOpenLeaderboard = { route = ShaperRoute.Leaderboard }
            )
        }
    }

    if (showSettings) {
        SettingsSheet(
            viewModel = viewModel,
            onDismiss = { showSettings = false }
        )
    }
}
