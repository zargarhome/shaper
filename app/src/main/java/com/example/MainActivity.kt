package com.example

import android.content.Context
import android.content.res.Configuration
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameViewModel
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.theme.NightVoid
import com.example.ui.theme.ShaperTheme
import java.util.Locale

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
            ShaperRoot()
        }
    }
}

@Composable
fun ShaperRoot(viewModel: GameViewModel = viewModel()) {
    val profile by viewModel.playerProfile.collectAsStateWithLifecycle()
    val baseContext = LocalContext.current
    val systemConfig = LocalConfiguration.current

    val effectiveLang = when (profile.languageCode) {
        "fa" -> "fa"
        "en" -> "en"
        else -> systemConfig.locales[0]?.language ?: "en"
    }
    val usePersian = effectiveLang == "fa"
    val layoutDirection = if (usePersian) LayoutDirection.Rtl else LayoutDirection.Ltr

    val localizedContext: Context = remember(baseContext, effectiveLang) {
        val locale = Locale(effectiveLang)
        val config = Configuration(baseContext.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        baseContext.createConfigurationContext(config)
    }

    val localizedConfig: Configuration = remember(localizedContext) {
        localizedContext.resources.configuration
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig,
        LocalLayoutDirection provides layoutDirection
    ) {
        ShaperTheme(usePersian = usePersian) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = NightVoid
            ) {
                ShaperApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ShaperApp(viewModel: GameViewModel) {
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
