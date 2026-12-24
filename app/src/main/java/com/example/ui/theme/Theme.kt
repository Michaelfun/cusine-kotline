package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ObsidianEmberColorScheme = darkColorScheme(
    primary = Ember,
    onPrimary = PureWhite,
    primaryContainer = EmberSoft,
    onPrimaryContainer = Ember,
    secondary = GoldAmber,
    onSecondary = ObsidianBg,
    secondaryContainer = GraphiteElevated,
    onSecondaryContainer = IvoryInk,
    tertiary = MintLive,
    onTertiary = ObsidianBg,
    tertiaryContainer = MintSoft,
    onTertiaryContainer = MintLive,
    background = ObsidianBg,
    onBackground = IvoryInk,
    surface = SmokedCard,
    onSurface = IvoryInk,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = StoneMuted,
    outline = HairlineBorder,
    outlineVariant = GlassHighlight,
    error = ErrorCrimson,
    onError = PureWhite
)

@Composable
fun CuisineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ObsidianEmberColorScheme,
        typography = CuisineTypography,
        shapes = CuisineShapes,
        content = content
    )
}
