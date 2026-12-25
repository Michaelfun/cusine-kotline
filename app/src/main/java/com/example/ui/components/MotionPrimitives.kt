package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDeep
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ShadowSoftAmbient
import com.example.ui.theme.ShadowSoftSpot
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.SystemSuccess
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion
import kotlinx.coroutines.delay

/**
 * Calm warm-dark card surface: matte #292624 fill, 20dp corner radius,
 * very soft diffuse shadow, and zero harsh borders.
 */
fun Modifier.softCard(
    cornerRadius: Dp = CuisineTokens.RadiusCard,
    fillColor: Color = CardSurface,
    elevation: Dp = CuisineTokens.ShadowCard
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = RoundedCornerShape(cornerRadius),
        ambientColor = ShadowSoftAmbient,
        spotColor = ShadowSoftSpot
    )
    .clip(RoundedCornerShape(cornerRadius))
    .background(fillColor)

/**
 * Soft loading skeleton block. Animation runs ONLY while a loading placeholder is shown
 * and stays completely static under Reduce Motion.
 */
@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CuisineTokens.RadiusInner
) {
    val reduceMotion = rememberReduceMotion()
    val alpha = if (reduceMotion) {
        0.7f
    } else {
        val infinite = rememberInfiniteTransition(label = "skeleton_shimmer")
        val anim by infinite.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "skeleton_alpha"
        )
        anim
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(SheetSurface.copy(alpha = alpha))
    )
}

/**
 * Image with warm dark placeholder backdrop and calm fade-in (260ms).
 * Automatically skips animation when Reduce Motion is enabled.
 */
@Composable
fun SoftFadeImage(
    resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val reduceMotion = rememberReduceMotion()
    var loaded by remember(resId) { mutableStateOf(reduceMotion) }
    LaunchedEffect(resId, reduceMotion) {
        if (!reduceMotion) {
            delay(32L)
            loaded = true
        }
    }
    val imgAlpha by animateFloatAsState(
        targetValue = if (loaded) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else CuisineTokens.DurationStandardMs,
            easing = FastOutSlowInEasing
        ),
        label = "image_fade_in"
    )
    Box(modifier = modifier.background(SheetSurface)) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = imgAlpha }
        )
    }
}

/**
 * Legacy card helper aligned to shared warm dark tokens for screens awaiting redesign.
 */
fun Modifier.obsidianCard(
    cornerRadius: Dp = CuisineTokens.RadiusCard,
    fillColor: Color = CardSurface,
    borderColor: Color = HairlineBorder,
    borderWidth: Dp = 0.75.dp
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(fillColor)
    .border(
        width = borderWidth,
        color = borderColor.copy(alpha = 0.5f),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Legacy input helper aligned to shared warm dark tokens for screens awaiting redesign.
 */
fun Modifier.obsidianInput(
    cornerRadius: Dp = CuisineTokens.RadiusPill,
    fillColor: Color = GraphiteInset,
    borderColor: Color = HairlineBorder
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(fillColor)
    .border(
        width = 0.75.dp,
        color = borderColor.copy(alpha = 0.5f),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Gentle spring scale press feedback for cards and buttons (respects Reduce Motion).
 */
@Composable
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    onClick: () -> Unit
): Modifier {
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reduceMotion) pressedScale else 1f,
        animationSpec = CuisineTokens.softSpring(),
        label = "soft_press_scale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Light one-time staggered entrance (240–320ms).
 * Remembers seen keys across scrolls/navigation so items enter once only.
 * Under Reduce Motion, uses a simple quick fade without vertical movement.
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    baseDelayMs: Long = 35L,
    onceKey: String? = null,
    content: @Composable () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val registry = LocalEntranceRegistry.current
    val effectiveKey = onceKey
    val alreadySeenLocal = rememberSaveable(effectiveKey ?: index) {
        mutableStateOf(effectiveKey != null && registry.hasSeen(effectiveKey))
    }

    if (alreadySeenLocal.value) {
        Box(modifier = modifier) { content() }
        return
    }

    var visible by rememberSaveable(effectiveKey ?: index) { mutableStateOf(false) }
    LaunchedEffect(effectiveKey ?: index) {
        if (!visible) {
            if (!reduceMotion) {
                delay((index.coerceAtMost(6)) * baseDelayMs)
            }
            visible = true
            alreadySeenLocal.value = true
            if (effectiveKey != null) {
                registry.markSeen(effectiveKey)
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduceMotion) {
            fadeIn(animationSpec = tween(durationMillis = 140))
        } else {
            fadeIn(
                animationSpec = tween(
                    durationMillis = CuisineTokens.DurationStandardMs,
                    easing = FastOutSlowInEasing
                )
            ) + slideInVertically(
                animationSpec = tween(
                    durationMillis = CuisineTokens.DurationSpringMs,
                    easing = FastOutSlowInEasing
                ),
                initialOffsetY = { it / 12 }
            )
        }
    ) {
        content()
    }
}

/**
 * Modern Cuisine generated emblem logo badge.
 */
@Composable
fun BrandLogoMark(
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(AppBackground)
            .border(1.dp, AccentAmber.copy(alpha = 0.35f), RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_cuisine_brand_logo),
            contentDescription = "Cuisine logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Animated radial progress gauge responding to live timer or progress state.
 */
@Composable
fun RadialProgressGauge(
    progress: Float,
    centerLabel: String,
    subLabel: String,
    accentColor: Color = AccentAmber,
    size: Dp = 92.dp,
    strokeWidth: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0f, 1f)) * 360f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 320, easing = FastOutSlowInEasing),
        label = "gauge_sweep"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = HairlineBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(AccentAmberDeep, accentColor, accentColor)
                ),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = TextPrimary
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 13.sp),
                color = TextSecondary
            )
        }
    }
}

/**
 * Heart button with a crisp transient spring pop when toggled saved,
 * settling cleanly back to 1f scale. Guarantees >= 48.dp touch target.
 */
@Composable
fun AnimatedHeartButton(
    isSaved: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SheetSurface.copy(alpha = 0.88f),
    tintSaved: Color = AccentAmber,
    tintUnsaved: Color = TextPrimary
) {
    val reduceMotion = rememberReduceMotion()
    val popScale = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(isSaved, reduceMotion) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        if (reduceMotion) {
            popScale.snapTo(1f)
        } else if (isSaved) {
            popScale.snapTo(0.84f)
            popScale.animateTo(1.24f, animationSpec = tween(110, easing = FastOutSlowInEasing))
            popScale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f))
        } else {
            popScale.animateTo(0.88f, animationSpec = tween(90))
            popScale.animateTo(1f, animationSpec = CuisineTokens.softSpring())
        }
    }

    IconButton(onClick = onToggle, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isSaved) "Remove from saved recipes" else "Save recipe",
                tint = if (isSaved) tintSaved else tintUnsaved,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        scaleX = popScale.value
                        scaleY = popScale.value
                    }
            )
        }
    }
}

/**
 * Calm static status indicator dot (no endless looping decorative pulse).
 */
@Composable
fun AnimatedOnlineDot(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(14.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .background(AppBackground, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(SystemSuccess, CircleShape)
        )
    }
}

/**
 * Active typing indicator shown ONLY while waiting for/streaming an AI Chef reply.
 * Completely static under Reduce Motion.
 */
@Composable
fun TypingIndicatorDots(
    color: Color = AccentAmber,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (reduceMotion) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(color.copy(alpha = 0.78f), CircleShape)
                )
            }
        } else {
            val infinite = rememberInfiniteTransition(label = "typing_dots")
            repeat(3) { i ->
                val offsetY by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = -5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(
                            durationMillis = 420,
                            delayMillis = i * 110,
                            easing = FastOutSlowInEasing
                        ),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dot_$i"
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .graphicsLayer { translationY = offsetY }
                        .background(color, CircleShape)
                )
            }
        }
    }
}

/**
 * Subtle static warm ambient backdrop (no endless looping drift animation).
 */
@Composable
fun EmberGlowAtmosphere(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AccentAmber.copy(alpha = 0.14f), Color.Transparent)
            ),
            radius = size.minDimension * 0.68f,
            center = Offset(
                x = size.width * 0.78f,
                y = size.height * 0.22f
            )
        )
    }
}
