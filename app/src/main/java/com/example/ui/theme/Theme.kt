package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShaperColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = NightVoid,
    primaryContainer = CyanDeep,
    onPrimaryContainer = TextPrimary,
    secondary = CoralBlaze,
    onSecondary = TextPrimary,
    secondaryContainer = CoralDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = SolarAmber,
    onTertiary = NightVoid,
    tertiaryContainer = AmberDeep,
    onTertiaryContainer = TextPrimary,
    background = NightVoid,
    onBackground = TextPrimary,
    surface = DeepIndigo,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NightVoid,
    surfaceContainerLow = DeepIndigo,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = GlassPanel,
    surfaceContainerHighest = OutlineGlow,
    outline = OutlineGlow,
    outlineVariant = GlassPanel,
    error = DangerRed,
    onError = TextPrimary
)

private val ShaperShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ShaperTheme(
    usePersian: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShaperColorScheme,
        typography = buildShaperTypography(usePersian = usePersian),
        shapes = ShaperShapes,
        content = content
    )
}
