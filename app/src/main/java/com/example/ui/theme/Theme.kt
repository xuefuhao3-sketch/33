package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TacticalDarkColorScheme = darkColorScheme(
    primary = TacEmerald,
    onPrimary = TacObsidian,
    primaryContainer = TacEmeraldContainer,
    onPrimaryContainer = TacEmeraldMuted,
    secondary = TacCyan,
    onSecondary = TacObsidian,
    secondaryContainer = TacCyanContainer,
    onSecondaryContainer = TacTextPrimary,
    tertiary = TacAmber,
    onTertiary = TacObsidian,
    tertiaryContainer = TacAmberContainer,
    onTertiaryContainer = TacTextPrimary,
    error = TacCrimson,
    onError = TacTextPrimary,
    errorContainer = TacCrimsonContainer,
    onErrorContainer = TacTextPrimary,
    background = TacObsidian,
    onBackground = TacTextPrimary,
    surface = TacObsidianSurface,
    onSurface = TacTextPrimary,
    surfaceVariant = TacArmorPanel,
    onSurfaceVariant = TacTextSecondary,
    surfaceContainerLowest = TacObsidian,
    surfaceContainerLow = TacObsidianSurface,
    surfaceContainer = TacArmorPanel,
    surfaceContainerHigh = TacArmorElevated,
    outline = TacGridBorder,
    outlineVariant = TacGridBorder
)

val TacticalShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun DeltaTacTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TacticalDarkColorScheme,
        typography = TacticalTypography,
        shapes = TacticalShapes,
        content = content
    )
}
