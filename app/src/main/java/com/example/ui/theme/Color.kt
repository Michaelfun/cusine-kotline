package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// Warm Dark Apple-Style Theme Tokens (No pure black)
// =============================================================================
val AppBackground = Color(0xFF1C1A19)          // Solid warm charcoal canvas
val CardSurface = Color(0xFF292624)            // Elevated card & bottom bar surface
val SheetSurface = Color(0xFF35312E)           // Sheets, menus, and subtle inputs
val BarTranslucent = Color(0xEB1C1A19)         // Clean top bar tint when scrolled
val SeparatorWarm = Color(0xFF3D3834)          // Subtle warm divider hairline

val TextPrimary = Color(0xFFF5F1EC)            // Warm crisp primary text
val TextSecondary = Color(0xFFB5ADA5)          // Warm muted secondary text

val AccentAmber = Color(0xFFF28C38)            // Single warm signature accent
val AccentAmberDeep = Color(0xFFD67424)        // Pressed anchor
val AccentAmberSoft = Color(0x26F28C38)        // Subtle selected wash
val OnAccent = Color(0xFF1C1A19)               // #1C1A19 content on top of #F28C38

val SystemSuccess = Color(0xFF4CC38A)          // Calm confirmation green
val SystemDanger = Color(0xFFFF6B6B)           // Calm error/destructive red

val ShadowSoftAmbient = Color(0x2412100F)      // Soft warm shadow (no pure black)
val ShadowSoftSpot = Color(0x3612100F)         // Soft directional warm shadow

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
val GlassHighlight = Color(0x16F5F1EC)

val Ember = AccentAmber
val EmberDeep = AccentAmberDeep
val EmberSoft = AccentAmberSoft
val EmberGlow = Color(0x38F28C38)

val GoldAmber = AccentAmber
val GoldSoft = AccentAmberSoft

val IvoryInk = TextPrimary
val PureWhite = TextPrimary
val StoneMuted = TextSecondary
val StoneSubtle = TextSecondary

val MintLive = AccentAmber
val MintSoft = AccentAmberSoft
val ErrorCrimson = SystemDanger
