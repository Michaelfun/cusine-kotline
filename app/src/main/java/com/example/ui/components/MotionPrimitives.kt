package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.MintLive
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ShadowSoftAmbient
import com.example.ui.theme.ShadowSoftSpot
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.rememberReduceMotion
import kotlinx.coroutines.delay

/**
 * Apple-HIG soft light card surface: matte #FCFCFB fill, 20dp corner radius,
 * very soft diffuse shadow, and zero harsh borders.
 */
fun Modifier.softCard(
    cornerRadius: Dp = CuisineTokens.RadiusCard,
    fillColor: Color = SurfaceCard,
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
 * Soft shimmer skeleton block for graceful loading states.
 * Respects the system Reduce Motion setting.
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
            targetValue = 0.9f,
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
            .background(SurfaceMuted.copy(alpha = alpha))
    )
}

/**
 * Image with soft warm placeholder backdrop and calm fade-in (260ms).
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
            delay(40L)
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
    Box(modifier = modifier.background(SurfaceMuted)) {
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
 * Legacy dark card helper kept temporarily for not-yet-redesigned screens.
 */
fun Modifier.obsidianCard(
    cornerRadius: Dp = 24.dp,
    fillColor: Color = SmokedCard,
    borderColor: Color = HairlineBorder,
    borderWidth: Dp = 0.75.dp
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(fillColor)
    .border(
        width = borderWidth,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.12f),
                borderColor.copy(alpha = 0.65f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Legacy dark input helper kept temporarily for not-yet-redesigned screens.
 */
fun Modifier.obsidianInput(
    cornerRadius: Dp = 50.dp,
    fillColor: Color = GraphiteInset,
    borderColor: Color = HairlineBorder
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(fillColor)
    .border(
        width = 0.75.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                borderColor.copy(alpha = 0.5f),
                Color.White.copy(alpha = 0.08f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Gentle spring scale press feedback (respects system Reduce Motion setting).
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
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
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
 * Calm staggered entrance (240ms) that disables automatically under Reduce Motion.
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    baseDelayMs: Long = 35L,
    content: @Composable () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    if (reduceMotion) {
        Box(modifier = modifier) { content() }
        return
    }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(6)) * baseDelayMs)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = CuisineTokens.DurationStandardMs, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = tween(durationMillis = CuisineTokens.DurationSpringMs, easing = FastOutSlowInEasing),
                initialOffsetY = { it / 10 }
            )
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
            .background(ObsidianBg)
            .border(1.dp, Ember.copy(alpha = 0.35f), RoundedCornerShape(size * 0.28f)),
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
 * Animated radial progress gauge used on screens awaiting sequential redesign.
 */
@Composable
fun RadialProgressGauge(
    progress: Float,
    centerLabel: String,
    subLabel: String,
    accentColor: Color = Ember,
    size: Dp = 92.dp,
    strokeWidth: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0f, 1f)) * 360f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 600, easing = FastOutSlowInEasing),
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
                    colors = listOf(EmberDeep, accentColor, GoldAmber, accentColor)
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
                color = IvoryInk
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 13.sp),
                color = StoneMuted
            )
        }
    }
}

/**
 * Heart button with gentle spring animation and guaranteed 48.dp touch target.
 */
@Composable
fun AnimatedHeartButton(
    isSaved: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ObsidianBg.copy(alpha = 0.65f),
    tintSaved: Color = Ember,
    tintUnsaved: Color = IvoryInk
) {
    val reduceMotion = rememberReduceMotion()
    val popScale by animateFloatAsState(
        targetValue = if (isSaved && !reduceMotion) 1.14f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "heart_pop"
    )
    IconButton(onClick = onToggle, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(containerColor)
                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isSaved) "Remove from saved recipes" else "Save recipe",
                tint = if (isSaved) tintSaved else tintUnsaved,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        scaleX = popScale
                        scaleY = popScale
                    }
            )
        }
    }
}

@Composable
fun AnimatedOnlineDot(modifier: Modifier = Modifier) {
    val reduceMotion = rememberReduceMotion()
    val pulseScale: Float
    val pulseAlpha: Float
    if (reduceMotion) {
        pulseScale = 1f
        pulseAlpha = 0f
    } else {
        val infinite = rememberInfiniteTransition(label = "online_pulse")
        val s by infinite.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.65f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse_scale"
        )
        val a by infinite.animateFloat(
            initialValue = 0.6f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse_alpha"
        )
        pulseScale = s
        pulseAlpha = a
    }
    Box(modifier = modifier.size(16.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    alpha = pulseAlpha
                }
                .background(MintLive, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(ObsidianBg, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(MintLive, CircleShape)
        )
    }
}

@Composable
fun TypingIndicatorDots(
    color: Color = Ember,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val infinite = rememberInfiniteTransition(label = "typing_dots")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { i ->
            val offsetY = if (reduceMotion) 0f else {
                val y by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = -6f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(
                            durationMillis = 460,
                            delayMillis = i * 120,
                            easing = FastOutSlowInEasing
                        ),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dot_$i"
                )
                y
            }
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer { translationY = offsetY }
                    .background(color, CircleShape)
            )
        }
    }
}

@Composable
fun EmberGlowAtmosphere(modifier: Modifier = Modifier) {
    val reduceMotion = rememberReduceMotion()
    val drift = if (reduceMotion) 0.5f else {
        val infinite = rememberInfiniteTransition(label = "ember_atmosphere")
        val d by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(7000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "drift"
        )
        d
    }
    Canvas(modifier = modifier) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Ember.copy(alpha = 0.24f), Color.Transparent)
            ),
            radius = size.minDimension * 0.72f,
            center = Offset(
                x = size.width * (0.78f - drift * 0.1f),
                y = size.height * (0.22f + drift * 0.1f)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldAmber.copy(alpha = 0.13f), Color.Transparent)
            ),
            radius = size.minDimension * 0.6f,
            center = Offset(
                x = size.width * (0.18f + drift * 0.08f),
                y = size.height * (0.82f - drift * 0.08f)
            )
        )
    }
}
