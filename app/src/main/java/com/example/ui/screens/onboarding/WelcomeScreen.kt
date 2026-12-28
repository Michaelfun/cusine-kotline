package com.example.ui.screens.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Living warm light Welcome screen featuring background3:
 * - Subtle Ken Burns pan & zoom keeps the simmering tomato skillet feeling alive
 * - Soft ambient steam motes drift gently across the open skillet window
 * - Interactive animated cloche emblem (drop-in, float, steam wisps, tilt, tap-to-bounce)
 * - Light #F5EDE4 top fade keeps dark status bar icons and wordmark crisp
 * - Warm espresso #241C18 bottom fade keeps headline, subtitle, dots, and Skip readable
 * - Terracotta accent CTA (#C2461F) with a calm periodic sheen and nudging arrow
 */
@Composable
fun WelcomeScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val infinite = rememberInfiniteTransition(label = "welcome_life")

    // Slow cinematic Ken Burns drift on the simmering skillet photo
    val bgScale by if (reduceMotion) {
        remember { mutableFloatStateOf(1.02f) }
    } else {
        infinite.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.085f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "welcome_bg_scale"
        )
    }

    val bgShiftY by if (reduceMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        infinite.animateFloat(
            initialValue = 8f,
            targetValue = -14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "welcome_bg_shift"
        )
    }

    // Ambient rising steam & warm spice motes in the open middle window
    val moteCycle by if (reduceMotion) {
        remember { mutableFloatStateOf(0.5f) }
    } else {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "welcome_steam_motes"
        )
    }

    // Calm periodic light sheen across the primary Get Started pill
    val ctaSheen by if (reduceMotion) {
        remember { mutableFloatStateOf(-1f) }
    } else {
        infinite.animateFloat(
            initialValue = -0.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 4200
                    -0.5f at 0
                    -0.5f at 2200
                    1.5f at 3150 using FastOutSlowInEasing
                    1.5f at 4200
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "welcome_cta_sheen"
        )
    }

    // Gentle forward nudge on the Get Started chevron
    val arrowNudge by if (reduceMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 4.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "welcome_arrow_nudge"
        )
    }

    // Soft pulse on the kicker status dot
    val kickerPulse by if (reduceMotion) {
        remember { mutableFloatStateOf(0.85f) }
    } else {
        infinite.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "welcome_kicker_pulse"
        )
    }

    // Accent underline reveal beneath slogan
    val ruleScale = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            ruleScale.snapTo(1f)
        } else {
            delay(360L)
            ruleScale.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Animated hero skillet photo
        Image(
            painter = painterResource(id = R.drawable.img_welcome_bg3),
            contentDescription = "Simmering tomato skillet with fresh herbs",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgScale
                    scaleY = bgScale
                    translationY = bgShiftY.dp.toPx()
                }
        )

        // Cream top fade + espresso bottom fade for crisp contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to AppBackground.copy(alpha = 0.97f),
                            0.20f to AppBackground.copy(alpha = 0.90f),
                            0.39f to Color.Transparent,
                            0.58f to Color.Transparent,
                            0.74f to Color(0xCC241C18),
                            0.89f to Color(0xF0241C18),
                            1.0f to Color(0xFF241C18)
                        )
                    )
                )
        )

        // Subtle rising steam puffs & warm ember motes drifting from the skillet
        if (!reduceMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft curling steam puffs rising through the center window
                val puffs = listOf(
                    Triple(0.54f, 0.60f, 38.dp.toPx()),
                    Triple(0.46f, 0.56f, 30.dp.toPx()),
                    Triple(0.60f, 0.54f, 34.dp.toPx()),
                    Triple(0.52f, 0.52f, 26.dp.toPx())
                )
                puffs.forEachIndexed { idx, (fx, startFy, baseR) ->
                    val p = (moteCycle + idx * 0.25f) % 1f
                    val y = size.height * (startFy - 0.22f * p)
                    val x = size.width * fx + sin((p * 2f * PI) + idx * 1.4).toFloat() * 14.dp.toPx()
                    val r = baseR * (0.7f + 0.65f * p)
                    val a = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.095f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AppBackground.copy(alpha = a),
                                Color.Transparent
                            ),
                            center = Offset(x, y),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(x, y)
                    )
                }

                // Tiny warm amber sparks floating upwards subtly
                val embers = listOf(
                    Pair(0.32f, 0.68f),
                    Pair(0.48f, 0.72f),
                    Pair(0.64f, 0.66f),
                    Pair(0.74f, 0.74f),
                    Pair(0.40f, 0.63f)
                )
                embers.forEachIndexed { idx, (fx, startFy) ->
                    val p = (moteCycle * 1.2f + idx * 0.21f) % 1f
                    val y = size.height * (startFy - 0.25f * p)
                    val x = size.width * fx + sin((p * 2f * PI) + idx * 2.1).toFloat() * 9.dp.toPx()
                    val a = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.52f
                    val r = (1.8f + (idx % 2) * 0.9f).dp.toPx()
                    drawCircle(
                        color = Color(0xFFFFB58A).copy(alpha = a),
                        radius = r,
                        center = Offset(x, y)
                    )
                }
            }
        }

        // Centered animated brand lockup (interactive cloche + "Cuisine" + slogan)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_brand_cloche),
                contentDescription = "Cuisine cloche logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(top = 33.dp, bottom = 8.dp)
                    .width(76.dp)
                    .height(50.dp)
            )
            Text(
                text = "Cuisine",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                ),
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(2.dp)
                    .graphicsLayer {
                        scaleX = ruleScale.value
                        alpha = ruleScale.value
                    }
                    .clip(CircleShape)
                    .background(AccentAmber)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Home cooking, made simple",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.4.sp
                ),
                color = TextSecondary
            )
        }

        // Bottom content
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.Start
        ) {
            StaggeredEntrance(index = 0, onceKey = "welcome_kicker") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .graphicsLayer { alpha = kickerPulse }
                            .clip(CircleShape)
                            .background(Color(0xFFFF8C61))
                    )
                    Text(
                        text = "Savor every moment",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = AppBackground.copy(alpha = 0.90f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            StaggeredEntrance(index = 1, onceKey = "welcome_title") {
                Text(
                    text = "Your personal\ncooking studio.",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        letterSpacing = (-0.6).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = OnAccent
                )
            }

            Spacer(Modifier.height(10.dp))

            StaggeredEntrance(index = 2, onceKey = "welcome_subtitle") {
                Text(
                    text = "Curated recipes, effortless pantry matching, and thoughtful kitchen guidance.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        lineHeight = 23.sp
                    ),
                    color = AppBackground.copy(alpha = 0.84f)
                )
            }

            Spacer(Modifier.height(28.dp))

            StaggeredEntrance(index = 3, onceKey = "welcome_cta") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFCC4E24), AccentAmber, Color(0xFFB73F1A))
                            )
                        )
                        .drawWithContent {
                            drawContent()
                            if (!reduceMotion && ctaSheen > -0.3f && ctaSheen < 1.3f) {
                                val sheenW = size.width * 0.34f
                                val startX = (size.width * ctaSheen) - sheenW / 2f
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.22f),
                                            Color.Transparent
                                        ),
                                        startX = startX,
                                        endX = startX + sheenW
                                    )
                                )
                            }
                        }
                        .bouncyClickable(pressedScale = 0.97f, onClick = onNext)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .testTag("welcome_next_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Get Started",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnAccent
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = OnAccent,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer {
                                translationX = arrowNudge.dp.toPx()
                            }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "Step 1 of 5"
                    },
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(AccentAmber)
                    )
                    repeat(4) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(AppBackground.copy(alpha = 0.45f))
                        )
                    }
                }

                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .heightIn(min = CuisineTokens.TouchTargetMin)
                        .testTag("welcome_skip_button")
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = AppBackground.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

