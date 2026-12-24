package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// Soft Warm Light Mode Tokens (Apple HIG Inspired, WCAG AA >= 4.5:1)
// =============================================================================
val WarmCanvas = Color(0xFFF6F4F1)            // Soft warm off-white page background
val SurfaceCard = Color(0xFFFCFCFB)           // Gentle matte card surface (no harsh glare)
val SurfaceMuted = Color(0xFFECE9E4)          // Subtle inset fields & quiet pills
val SurfaceBarTranslucent = Color(0xE0F6F4F1) // ~88% frosted top/bottom bar tint
val SeparatorHairline = Color(0xFFDEDAD4)     // Whisper-thin divider inside grouped lists

val InkPrimary = Color(0xFF1C1C1E)            // Primary text (~15.7:1 on #F6F4F1)
val InkSecondary = Color(0xFF636366)          // Secondary text (~5.6:1 on #F6F4F1)
val InkTertiary = Color(0xFF6E6E73)           // Accessible muted caption (~4.7:1 on #F6F4F1)

val AccentTerracotta = Color(0xFFB84D24)      // Single warm accent (~5.1:1 with white & on card)
val AccentTerracottaDeep = Color(0xFF963B18)  // Pressed state anchor
val AccentTerracottaSoft = Color(0x18B84D24)  // Subtle selected tint wash
val OnAccent = Color(0xFFFFFFFF)              // Crisp ink on terracotta accent buttons

val SystemSuccess = Color(0xFF2B6E4A)         // Accessible calm green for confirmations
val SystemDanger = Color(0xFFC62828)          // Accessible calm red for destructive actions

val ShadowSoftAmbient = Color(0x12000000)     // Very soft ambient shadow
val ShadowSoftSpot = Color(0x18000000)        // Very soft directional shadow

// =============================================================================
// Legacy Dark Tokens (Retained temporarily so not-yet-redesigned screens stay
// 100% legible and intact while we polish one screen at a time)
// =============================================================================
val ObsidianBg = Color(0xFF0C0B09)
val SmokedCard = Color(0xFF151310)
val GraphiteElevated = Color(0xFF1D1915)
val GraphiteInset = Color(0xFF231F1A)
val HairlineBorder = Color(0xFF2E2924)
val GlassHighlight = Color(0x18FFFFFF)

val Ember = AccentTerracotta
val EmberDeep = AccentTerracottaDeep
val EmberSoft = AccentTerracottaSoft
val EmberGlow = Color(0x38B84D24)

val GoldAmber = Color(0xFFF5A623)
val GoldSoft = Color(0x24F5A623)

val IvoryInk = Color(0xFFFAF7F2)
val PureWhite = Color(0xFFFFFFFF)
val StoneMuted = Color(0xFF9E948A)
val StoneSubtle = Color(0xFF6B6259)

val MintLive = Color(0xFF3DD68C)
val MintSoft = Color(0x223DD68C)
val ErrorCrimson = Color(0xFFFF5C5C)
