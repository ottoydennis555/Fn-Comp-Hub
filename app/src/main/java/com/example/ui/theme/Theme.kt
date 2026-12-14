package com.example.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorLightPurple = androidx.compose.ui.graphics.Color(0xFFE0AAFF)
private val ColorOutlineMuted = androidx.compose.ui.graphics.Color(0xFF1F2A3C)

// 150ms cubic-bezier(0.16, 1, 0.3, 1) para micro-transiciones a 60 FPS
const val HudTransitionMs = 150
val HudEaseOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

private val EsportsDarkColorScheme = darkColorScheme(
    primary = CyanElectric,
    onPrimary = ObsidianBg,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanElectric,
    secondary = VictoryGold,
    onSecondary = ObsidianBg,
    secondaryContainer = VictoryGoldContainer,
    onSecondaryContainer = VictoryGold,
    tertiary = StormPurple,
    onTertiary = TextPrimary,
    tertiaryContainer = StormPurpleContainer,
    onTertiaryContainer = ColorLightPurple,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = TacticalSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSlate,
    outlineVariant = ColorOutlineMuted,
    error = DangerCoral,
    onError = TextPrimary,
    errorContainer = DangerContainer,
    onErrorContainer = DangerCoral
)

// Radios de borde consistentes: 8dp botones/inputs, 12dp tarjetas, 999dp insignias/chips
val PillShape = RoundedCornerShape(999.dp)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun FnCompHubTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsportsDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
