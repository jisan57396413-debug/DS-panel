package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CrimsonDarkColorScheme = darkColorScheme(
    primary = CrimsonNeon,
    onPrimary = TextPrimary,
    primaryContainer = CrimsonMuted,
    onPrimaryContainer = CrimsonBright,
    secondary = CyberAmber,
    onSecondary = ObsidianBlack,
    secondaryContainer = Color(0xFF33240A),
    onSecondaryContainer = CyberAmber,
    tertiary = CyberCyan,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderActive,
    error = CrimsonBright,
    onError = ObsidianBlack
)

private val CrimsonShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun CrimsonHudTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CrimsonDarkColorScheme,
        typography = CrimsonTypography,
        shapes = CrimsonShapes,
        content = content
    )
}
