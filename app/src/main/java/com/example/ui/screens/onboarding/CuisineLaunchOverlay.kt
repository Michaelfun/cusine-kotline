package com.example.ui.screens.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedClocheLogo
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen warm animated launch/splash screen shown on cold start.
 * Transitions smoothly into Home or Welcome once preferences finish loading.
 */
@Composable
fun CuisineLaunchOverlay(
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()

    val wordmarkAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val wordmarkOffsetY = remember { Animatable(if (reduceMotion) 0f else 18f) }
    val ruleScaleX = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val sloganAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            wordmarkAlpha.snapTo(1f)
            wordmarkOffsetY.snapTo(0f)
            ruleScaleX.snapTo(1f)
            sloganAlpha.snapTo(1f)
        } else {
            delay(180L)
            launch { wordmarkAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
            launch { wordmarkOffsetY.animateTo(0f, tween(420, easing = FastOutSlowInEasing)) }
            delay(140L)
            launch { ruleScaleX.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
            delay(90L)
            launch { sloganAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
        }
    }

    val infinite = rememberInfiniteTransition(label = "launch_atmosphere")
    val motePhase by if (reduceMotion) {
        remember { mutableFloatStateOf(0.4f) }
    } else {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "launch_motes"
        )
    }

    val progressSweep by if (reduceMotion) {
        remember { mutableFloatStateOf(0.5f) }
    } else {
        infinite.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "launch_progress"
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Warm atmospheric backdrop with soft radial terracotta glow and drifting spice motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFDF8F1),
                        AppBackground,
                        Color(0xFFEDE1D2)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.maxDimension * 0.62f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AccentAmber.copy(alpha = 0.13f),
                        AccentAmber.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.43f),
                    radius = size.minDimension * 0.52f
                ),
                radius = size.minDimension * 0.52f,
                center = Offset(size.width * 0.5f, size.height * 0.43f)
            )

            // Gentle floating warm motes
            val motes = listOf(
                Triple(0.16f, 0.25f, 3.5.dp.toPx()),
                Triple(0.84f, 0.28f, 4.dp.toPx()),
                Triple(0.24f, 0.72f, 3.dp.toPx()),
                Triple(0.78f, 0.66f, 4.5.dp.toPx()),
                Triple(0.38f, 0.18f, 2.5.dp.toPx()),
                Triple(0.66f, 0.80f, 3.dp.toPx())
            )
            motes.forEachIndexed { idx, (fx, fy, radius) ->
                val p = (motePhase + idx * 0.17f) % 1f
                val driftY = -size.height * 0.08f * p
                val driftX = sin((p * 2f * PI) + idx).toFloat() * 10.dp.toPx()
                val alpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.24f
                drawCircle(
                    color = AccentAmber.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(size.width * fx + driftX, size.height * fy + driftY)
                )
            }
        }

        // Centered brand lockup
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedClocheLogo(
                clocheWidth = 108.dp,
                showSteam = true,
                showHalo = true,
                interactive = false
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Cuisine",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp
                ),
                color = TextPrimary,
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha.value
                    translationY = wordmarkOffsetY.value.dp.toPx()
                }
            )

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(2.5.dp)
                    .graphicsLayer {
                        scaleX = ruleScaleX.value
                        alpha = ruleScaleX.value
                    }
                    .clip(CircleShape)
                    .background(AccentAmber)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "HOME COOKING, MADE SIMPLE",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.8.sp
                ),
                color = TextSecondary,
                modifier = Modifier.graphicsLayer {
                    alpha = sloganAlpha.value
                }
            )
        }

        // Subtle warm animated shimmer indicator along bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 36.dp)
                .width(96.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(SeparatorWarm)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barW = size.width * 0.42f
                val startX = (size.width * progressSweep) - barW / 2f
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, AccentAmber, Color.Transparent),
                        startX = startX,
                        endX = startX + barW
                    )
                )
            }
        }
    }
}
