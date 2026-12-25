package com.example.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Shared layout, spacing, radius, shadow, and motion tokens following Apple HIG.
 * Built on an 8dp grid with 20dp screen margins, 16dp card padding, 24-32dp section gaps.
 */
object CuisineTokens {
    // 8dp Spacing Grid
    val SpaceXs = 8.dp
    val SpaceSm = 12.dp
    val SpaceMd = 16.dp
    val SpaceLg = 24.dp
    val SpaceXl = 32.dp

    val ScreenMargin = 20.dp
    val CardPadding = 16.dp
    val SectionGap = 28.dp
    val GridGap = 16.dp
    val TouchTargetMin = 48.dp // Exceeds Apple HIG 44pt & Android 48dp

    // Corner Radii (16dp - 20dp calm curves)
    val RadiusSm = 12.dp
    val RadiusInner = 16.dp
    val RadiusCard = 20.dp
    val RadiusSheet = 24.dp
    val RadiusPill = 50.dp

    // Soft, Shallow Elevation Shadows (no glows)
    val ShadowCard = 3.dp
    val ShadowDeck = 5.dp
    val ShadowBar = 4.dp

    // Fluid Motion Timing (200 - 350ms)
    const val DurationFastMs = 200
    const val DurationStandardMs = 260
    const val DurationSpringMs = 320
    const val DurationSheetMs = 300

    fun <T> softSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.82f,
        stiffness = 380f
    )

    fun <T> bouncySpring(): SpringSpec<T> = spring(
        dampingRatio = 0.56f,
        stiffness = 460f
    )

    fun <T> motionSpec(reduceMotion: Boolean, durationMs: Int = DurationStandardMs): AnimationSpec<T> =
        if (reduceMotion) tween(durationMillis = 0) else tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
}

/**
 * Reads the device's system Animator Duration Scale so animations respect "Reduce Motion".
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
}
