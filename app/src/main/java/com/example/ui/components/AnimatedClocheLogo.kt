package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.rememberReduceMotion
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.launch

/**
 * Lively animated Cuisine cloche emblem featuring:
 * - Playful drop-in & serve-settle entrance spring
 * - Gentle continuous hover with responsive ground shadow
 * - Soft pulsing warm halo rings
 * - Staggered curling steam wisps rising above the dome knob
 * - Periodic subtle "ready to serve" tilt & optional tap-to-bounce burst
 *
 * Automatically settles to a calm static frame when Reduce Motion is enabled.
 */
@Composable
fun AnimatedClocheLogo(
    modifier: Modifier = Modifier,
    clocheWidth: Dp = 84.dp,
    showSteam: Boolean = true,
    showHalo: Boolean = true,
    interactive: Boolean = true,
    steamTint: Color = AccentAmber,
    haloTint: Color = AccentAmber,
    shadowTint: Color = TextPrimary,
    contentDescriptionText: String = "Cuisine cloche logo",
    onTap: (() -> Unit)? = null
) {
    val reduceMotion = rememberReduceMotion()
    val scope = rememberCoroutineScope()

    // One-shot entrance animation
    val entranceOffsetY = remember { Animatable(if (reduceMotion) 0f else -28f) }
    val entranceScale = remember { Animatable(if (reduceMotion) 1f else 0.72f) }
    val entranceAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val entranceTilt = remember { Animatable(if (reduceMotion) 0f else -10f) }

    // Interactive tap bounce burst
    val tapLiftY = remember { Animatable(0f) }
    val tapScale = remember { Animatable(1f) }
    val tapTilt = remember { Animatable(0f) }
    val steamBurst = remember { Animatable(0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            entranceOffsetY.snapTo(0f)
            entranceScale.snapTo(1f)
            entranceAlpha.snapTo(1f)
            entranceTilt.snapTo(0f)
        } else {
            launch { entranceAlpha.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
            launch {
                entranceOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                entranceScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                entranceTilt.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 760
                        -10f at 0
                        6f at 220 using FastOutSlowInEasing
                        -3f at 420 using FastOutSlowInEasing
                        1.2f at 580 using FastOutSlowInEasing
                        0f at 760
                    }
                )
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "cloche_life")

    // Continuous gentle bobbing hover
    val floatProgress by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "cloche_float"
        )
    }

    // Periodic welcoming lift & tilt ("dinner is served")
    val idleTilt by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 4400
                    0f at 0
                    0f at 2700
                    -6f at 2920 using FastOutSlowInEasing
                    5f at 3140 using FastOutSlowInEasing
                    -2.5f at 3340 using FastOutSlowInEasing
                    0.8f at 3520 using FastOutSlowInEasing
                    0f at 3700
                    0f at 4400
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "cloche_idle_tilt"
        )
    }

    val idleHop by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 4400
                    0f at 0
                    0f at 2700
                    -5.5f at 2960 using FastOutSlowInEasing
                    0f at 3300 using FastOutSlowInEasing
                    0f at 4400
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "cloche_idle_hop"
        )
    }

    // Halo breathing pulse
    val haloPhase by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.35f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cloche_halo_phase"
        )
    }

    // Steam loop phase (0..1 continuous)
    val steamPhase by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cloche_steam_phase"
        )
    }

    fun triggerBounce() {
        onTap?.invoke()
        if (reduceMotion) return
        scope.launch {
            launch {
                tapLiftY.snapTo(0f)
                tapLiftY.animateTo(-14f, tween(130, easing = FastOutSlowInEasing))
                tapLiftY.animateTo(
                    0f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                tapScale.snapTo(0.94f)
                tapScale.animateTo(1.12f, tween(120, easing = FastOutSlowInEasing))
                tapScale.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                tapTilt.animateTo(
                    0f,
                    keyframes {
                        durationMillis = 620
                        0f at 0
                        -11f at 110 using FastOutSlowInEasing
                        9f at 260 using FastOutSlowInEasing
                        -4f at 400 using FastOutSlowInEasing
                        1.5f at 510 using FastOutSlowInEasing
                        0f at 620
                    }
                )
            }
            launch {
                steamBurst.snapTo(1f)
                steamBurst.animateTo(0f, tween(900, easing = FastOutSlowInEasing))
            }
        }
    }

    // Visual proportions matching ic_brand_cloche.png (530x351 ≈ 1.51:1)
    val clocheHeight = clocheWidth * 0.662f
    val steamZoneHeight = if (showSteam) clocheWidth * 0.44f else 0.dp
    val canvasWidth = clocheWidth * 1.65f
    val totalHeight = steamZoneHeight + clocheHeight + clocheWidth * 0.24f

    val bobDp = if (reduceMotion) 0f else (-3.5f * floatProgress)
    val totalOffsetYDp = entranceOffsetY.value + bobDp + idleHop + tapLiftY.value
    val heightFactor = (1f - ((-totalOffsetYDp).coerceIn(0f, 18f) / 42f)).coerceIn(0.62f, 1.0f)

    Box(
        modifier = modifier
            .width(canvasWidth)
            .height(totalHeight)
            .semantics {
                contentDescription = contentDescriptionText
                if (interactive) role = Role.Image
            }
            .then(
                if (interactive) {
                    Modifier
                        .testTag("animated_cloche_logo")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { triggerBounce() }
                        )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Warm breathing halo rings behind the cloche
        if (showHalo) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (steamZoneHeight * 0.34f))
                    .size(clocheWidth * 1.52f)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = size.minDimension * 0.30f

                // Soft constant warm radial glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            haloTint.copy(alpha = 0.16f + 0.08f * steamBurst.value),
                            haloTint.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.50f
                    ),
                    radius = size.minDimension * 0.50f,
                    center = center
                )

                if (!reduceMotion) {
                    // Two staggered expanding gentle pulse rings
                    repeat(2) { idx ->
                        val p = (haloPhase + idx * 0.5f) % 1f
                        val ringRadius = baseRadius + (size.minDimension * 0.21f * p)
                        val ringAlpha = (1f - p) * (0.24f + 0.16f * steamBurst.value)
                        drawCircle(
                            color = haloTint.copy(alpha = ringAlpha),
                            radius = ringRadius,
                            center = center,
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                } else {
                    drawCircle(
                        color = haloTint.copy(alpha = 0.16f),
                        radius = baseRadius * 1.32f,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }
        }

        // Ground shadow reacting to cloche lift height
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-clocheWidth * 0.04f))
                .width(clocheWidth * 0.90f)
                .height(clocheWidth * 0.13f)
        ) {
            val shadowW = size.width * (0.86f * heightFactor)
            val shadowH = size.height * heightFactor
            val left = (size.width - shadowW) / 2f
            val top = (size.height - shadowH) / 2f
            drawOval(
                color = shadowTint.copy(alpha = 0.16f * heightFactor * entranceAlpha.value),
                topLeft = Offset(left, top),
                size = Size(shadowW, shadowH)
            )
        }

        // Curling organic steam wisps rising above the dome knob
        if (showSteam) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(clocheWidth * 0.96f)
                    .height(steamZoneHeight + clocheWidth * 0.16f)
                    .offset(y = (4.dp + (totalOffsetYDp * 0.25f).dp))
            ) {
                val centerX = size.width / 2f
                val wispCount = 3
                val burstBoost = 1f + steamBurst.value * 0.55f
                val strokeBase = (2.6.dp.toPx() * (clocheWidth.value / 84f)).coerceIn(2f, 8f)

                for (i in 0 until wispCount) {
                    val phase = (steamPhase + i / wispCount.toFloat()) % 1f
                    // Fade in softly at bottom, linger in middle, dissolve at top
                    val alphaCurve = sin(phase * PI).toFloat().coerceIn(0f, 1f)
                    val wispAlpha = (alphaCurve * (0.58f + 0.30f * steamBurst.value) * entranceAlpha.value)
                        .coerceIn(0f, 0.85f)

                    if (wispAlpha > 0.02f) {
                        val xSpread = (i - 1) * (size.width * 0.18f)
                        val rise = phase * (size.height * 0.84f)
                        val startY = size.height - 6.dp.toPx() - rise * 0.38f
                        val endY = startY - (size.height * 0.38f * burstBoost)
                        val sway = sin((phase * 2f * PI) + i * 1.9).toFloat() * (size.width * 0.085f)
                        val baseX = centerX + xSpread * (0.65f + 0.55f * phase)

                        val path = Path().apply {
                            moveTo(baseX - sway * 0.25f, startY)
                            cubicTo(
                                baseX + sway,
                                startY - (startY - endY) * 0.34f,
                                baseX - sway * 0.85f,
                                startY - (startY - endY) * 0.72f,
                                baseX + sway * 0.45f,
                                endY
                            )
                        }

                        drawPath(
                            path = path,
                            color = steamTint.copy(alpha = wispAlpha),
                            style = Stroke(
                                width = strokeBase * (1f - 0.22f * phase),
                                cap = StrokeCap.Round
                            )
                        )
                    }
                }
            }
        }

        // The actual Cuisine cloche mark
        Image(
            painter = painterResource(id = R.drawable.ic_brand_cloche),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-clocheWidth * 0.10f))
                .width(clocheWidth)
                .height(clocheHeight)
                .graphicsLayer {
                    translationY = totalOffsetYDp.dp.toPx()
                    val combinedScale = entranceScale.value * tapScale.value
                    scaleX = combinedScale
                    scaleY = combinedScale
                    alpha = entranceAlpha.value
                    rotationZ = entranceTilt.value + idleTilt + tapTilt.value
                    transformOrigin = TransformOrigin(0.5f, 0.82f)
                }
        )
    }
}
