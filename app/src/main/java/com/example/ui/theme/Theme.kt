package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SoftLightColorScheme = lightColorScheme(
    primary = AccentTerracotta,
    onPrimary = OnAccent,
    primaryContainer = AccentTerracottaSoft,
    onPrimaryContainer = AccentTerracottaDeep,
    secondary = InkSecondary,
    onSecondary = OnAccent,
    secondaryContainer = SurfaceMuted,
    onSecondaryContainer = InkPrimary,
    tertiary = SystemSuccess,
    onTertiary = OnAccent,
    background = WarmCanvas,
    onBackground = InkPrimary,
    surface = SurfaceCard,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = SeparatorHairline,
    outlineVariant = SeparatorHairline,
    error = SystemDanger,
    onError = OnAccent
)

@Composable
fun CuisineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SoftLightColorScheme,
        typography = CuisineTypography,
        shapes = CuisineShapes,
        content = content
    )
}
