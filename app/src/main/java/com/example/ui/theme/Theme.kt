package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShreyankDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = JadeSecondary,
    onSecondary = OnEmeraldPrimary,
    secondaryContainer = JadeContainer,
    onSecondaryContainer = OnJadeContainer,
    tertiary = MintTertiary,
    onTertiary = OnEmeraldPrimary,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = TvTextPrimary,
    background = TvObsidian,
    onBackground = TvTextPrimary,
    surface = TvSurface,
    onSurface = TvTextPrimary,
    surfaceVariant = TvSurfaceCard,
    onSurfaceVariant = TvTextSecondary,
    surfaceContainerLowest = TvObsidian,
    surfaceContainerLow = TvSurface,
    surfaceContainer = TvSurfaceCard,
    surfaceContainerHigh = TvSurfaceElevated,
    surfaceContainerHighest = TvSurfaceFocused,
    outline = TvSurfaceBorder,
    outlineVariant = TvSurfaceElevated,
    error = ErrorRose,
    onError = OnEmeraldPrimary,
    errorContainer = ErrorContainerDark,
    onErrorContainer = TvTextPrimary
)

private val ShreyankShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShreyankTVTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShreyankDarkColorScheme,
        typography = ShreyankTypography,
        shapes = ShreyankShapes,
        content = content
    )
}
