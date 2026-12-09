package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EuniceDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = NavyDeep,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = CyanAccent,
    onSecondary = NavyDeep,
    secondaryContainer = NavySurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldBright,
    onTertiary = NavyDeep,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberStatus,
    background = NavyDeep,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = NavyDeep,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavySurfaceElevated,
    surfaceContainerHigh = NavySurfaceBright,
    outline = NavyBorder,
    outlineVariant = NavyBorder.copy(alpha = 0.6f),
    error = RoseError,
    onError = TextPrimary,
    errorContainer = RoseContainer,
    onErrorContainer = TextPrimary
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EuniceFindDeviceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EuniceDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
