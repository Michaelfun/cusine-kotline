package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val WarmDarkColorScheme = darkColorScheme(
    primary = AccentAmber,
    onPrimary = OnAccent,
    primaryContainer = AccentAmberSoft,
    onPrimaryContainer = AccentAmber,
    secondary = TextSecondary,
    onSecondary = AppBackground,
    secondaryContainer = SheetSurface,
    onSecondaryContainer = TextPrimary,
    tertiary = SystemSuccess,
    onTertiary = AppBackground,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = SheetSurface,
    onSurfaceVariant = TextSecondary,
    outline = SeparatorWarm,
    outlineVariant = SeparatorWarm,
    error = SystemDanger,
    onError = AppBackground
)

@Composable
fun CuisineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarmDarkColorScheme,
        typography = CuisineTypography,
        shapes = CuisineShapes,
        content = content
    )
}
