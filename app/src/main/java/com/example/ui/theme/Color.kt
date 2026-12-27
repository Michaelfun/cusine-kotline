package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// Warm Light Theme Tokens
// =============================================================================
val AppBackground = Color(0xFFF5EDE4)          // Warm cream canvas
val CardSurface = Color(0xFFFBF7EE)            // Cards & bottom bar surface
val SheetSurface = Color(0xFFEFE6DA)           // Sheets, menus, and subtle inputs
val BarTranslucent = Color(0xEBF5EDE4)         // Clean top bar tint when scrolled
val SeparatorWarm = Color(0xFFE3D8CA)          // Subtle warm divider hairline

val TextPrimary = Color(0xFF241C18)            // Warm espresso primary text
val TextSecondary = Color(0xFF6B5D54)          // Warm muted secondary text

val AccentAmber = Color(0xFFC2461F)            // Terracotta signature accent (fills & buttons; 5.01:1 with white)
val AccentAmberDeep = Color(0xFFA33918)        // Pressed anchor
val AccentText = AccentAmberDeep               // AA-safe accent text on light surfaces (5.02:1–6.22:1)
val AccentAmberSoft = Color(0x1AC2461F)        // Subtle selected wash
val OnAccent = Color(0xFFFFFFFF)               // White content on #C2461F

val SystemSuccess = Color(0xFF2E7D52)          // Confirmation green (light contrast)
val SystemDanger = Color(0xFFB83227)           // Error/destructive red (light contrast)

val ShadowSoftAmbient = Color(0x0E241C18)      // Soft, shallow warm shadow
val ShadowSoftSpot = Color(0x16241C18)         // Soft directional warm shadow

// =============================================================================
// Shared Token Aliases (Keep every screen synchronized via theme files)
// =============================================================================
val WarmCanvas = AppBackground
val SurfaceCard = CardSurface
val SurfaceMuted = SheetSurface
val SurfaceBarTranslucent = BarTranslucent
val SeparatorHairline = SeparatorWarm

val InkPrimary = TextPrimary
val InkSecondary = TextSecondary
val InkTertiary = TextSecondary

val AccentTerracotta = AccentAmber
val AccentTerracottaDeep = AccentAmberDeep
val AccentTerracottaSoft = AccentAmberSoft

val ObsidianBg = AppBackground
val SmokedCard = CardSurface
val GraphiteElevated = SheetSurface
val GraphiteInset = SheetSurface
val HairlineBorder = SeparatorWarm
val GlassHighlight = Color(0x14241C18)

val Ember = AccentAmber
val EmberDeep = AccentAmberDeep
val EmberSoft = AccentAmberSoft
val EmberGlow = Color.Transparent

val GoldAmber = AccentAmber
val GoldSoft = AccentAmberSoft

val IvoryInk = TextPrimary
val PureWhite = TextPrimary
val StoneMuted = TextSecondary
val StoneSubtle = TextSecondary

val MintLive = AccentAmber
val MintSoft = AccentAmberSoft
val ErrorCrimson = SystemDanger
