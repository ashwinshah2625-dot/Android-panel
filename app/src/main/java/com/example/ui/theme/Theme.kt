package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HeadshotDarkColorScheme = darkColorScheme(
    primary = NeonRed,
    onPrimary = TacticalWhite,
    primaryContainer = DeepCrimson,
    onPrimaryContainer = TacticalWhite,
    secondary = NeonRedGlow,
    onSecondary = ObsidianBlack,
    secondaryContainer = DarkCrimsonSurface,
    onSecondaryContainer = TacticalWhite,
    tertiary = TelemetryEmerald,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TacticalWhite,
    surface = CarbonSurface,
    onSurface = TacticalWhite,
    surfaceVariant = CarbonElevated,
    onSurfaceVariant = TacticalSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = CarbonElevated,
    surfaceContainerHigh = CarbonHighest,
    outline = CrimsonOutline,
    outlineVariant = ColorTokens.SubtleBorder,
    error = TelemetryCrimsonAlert,
    onError = TacticalWhite
)

private object ColorTokens {
    val SubtleBorder = androidx.compose.ui.graphics.Color(0xFF262634)
}

val HeadshotShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HeadshotPanelTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HeadshotDarkColorScheme,
        typography = AppTypography,
        shapes = HeadshotShapes,
        content = content
    )
}
