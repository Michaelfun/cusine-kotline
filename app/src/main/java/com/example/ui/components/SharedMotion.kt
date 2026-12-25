package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.SystemSuccess
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion

/**
 * Tracks which card triggered navigation to RecipeDetailScreen so the shared-element
 * photo expansion binds uniquely even when the same dish appears in multiple sections
 * (e.g. both "Your Specials" and "Menu" on Home) without changing navigation routes.
 */
class SharedPhotoCoordinator {
    var activeRecipeId: String? by mutableStateOf(null)
        private set
    var activeSource: String? by mutableStateOf(null)
        private set

    fun markSource(recipeId: String, source: String) {
        activeRecipeId = recipeId
        activeSource = source
    }

    fun keyFor(recipeId: String, source: String): String = "recipe_photo_${recipeId}_$source"

    fun activeKeyFor(recipeId: String): String {
        val src = if (activeRecipeId == recipeId && activeSource != null) activeSource else "grid"
        return keyFor(recipeId, src ?: "grid")
    }
}

/**
 * Tracks StaggeredEntrance keys that have already played during this app session
 * so scrolling or returning to a screen never replays entrance animations.
 */
class EntranceRegistry {
    private val seenKeys = mutableSetOf<String>()

    fun hasSeen(key: String): Boolean = key in seenKeys

    fun markSeen(key: String) {
        seenKeys.add(key)
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

val LocalSharedPhotoCoordinator = compositionLocalOf<SharedPhotoCoordinator> { SharedPhotoCoordinator() }

val LocalEntranceRegistry = compositionLocalOf<EntranceRegistry> { EntranceRegistry() }

@Composable
fun ProvideAnimatedVisibilityScope(
    scope: AnimatedVisibilityScope,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAnimatedVisibilityScope provides scope) {
        content()
    }
}

/**
 * Attaches shared-element photo bounds to a recipe card photo.
 * Gracefully no-ops when Reduce Motion is enabled or outside a SharedTransitionLayout.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedRecipePhoto(
    recipeId: String,
    source: String,
    enabled: Boolean = true
): Modifier {
    val reduceMotion = rememberReduceMotion()
    val sharedScope = LocalSharedTransitionScope.current
    val visibilityScope = LocalAnimatedVisibilityScope.current
    val coordinator = LocalSharedPhotoCoordinator.current
    if (!enabled || reduceMotion || sharedScope == null || visibilityScope == null) {
        return this
    }
    return with(sharedScope) {
        this@sharedRecipePhoto.sharedElement(
            sharedContentState = rememberSharedContentState(key = coordinator.keyFor(recipeId, source)),
            animatedVisibilityScope = visibilityScope,
            boundsTransform = { _, _ ->
                CuisineTokens.softSpring()
            }
        )
    }
}

/**
 * Attaches the matching destination shared-element photo bounds on RecipeDetailScreen.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedRecipePhotoTarget(recipeId: String): Modifier {
    val reduceMotion = rememberReduceMotion()
    val sharedScope = LocalSharedTransitionScope.current
    val visibilityScope = LocalAnimatedVisibilityScope.current
    val coordinator = LocalSharedPhotoCoordinator.current
    if (reduceMotion || sharedScope == null || visibilityScope == null) {
        return this
    }
    return with(sharedScope) {
        this@sharedRecipePhotoTarget.sharedElement(
            sharedContentState = rememberSharedContentState(key = coordinator.activeKeyFor(recipeId)),
            animatedVisibilityScope = visibilityScope,
            boundsTransform = { _, _ ->
                CuisineTokens.softSpring()
            }
        )
    }
}

/**
 * Animated circular check mark for ingredient and cooking step check-offs.
 * Scales in with a soft spring pop on check, or fades cleanly when Reduce Motion is enabled.
 */
@Composable
fun AnimatedCheckMark(
    checked: Boolean,
    modifier: Modifier = Modifier,
    checkedColor: Color = SystemSuccess,
    checkTint: Color = AppBackground,
    uncheckedBorderColor: Color = TextSecondary.copy(alpha = 0.55f),
    sizeDp: Int = 24
) {
    val reduceMotion = rememberReduceMotion()
    val bgColor by animateColorAsState(
        targetValue = if (checked) checkedColor else Color.Transparent,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else CuisineTokens.DurationFastMs,
            easing = FastOutSlowInEasing
        ),
        label = "check_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) checkedColor else uncheckedBorderColor,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else CuisineTokens.DurationFastMs
        ),
        label = "check_border"
    )
    val popScale = remember { Animatable(if (checked) 1f else 0.85f) }
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(checked, reduceMotion) {
        if (!initialized) {
            initialized = true
            popScale.snapTo(1f)
            return@LaunchedEffect
        }
        if (reduceMotion) {
            popScale.snapTo(1f)
        } else if (checked) {
            popScale.snapTo(0.75f)
            popScale.animateTo(1.16f, animationSpec = tween(110, easing = FastOutSlowInEasing))
            popScale.animateTo(1f, animationSpec = CuisineTokens.bouncySpring())
        } else {
            popScale.animateTo(1f, animationSpec = tween(140))
        }
    }
    val iconAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 120 else 160),
        label = "check_icon_alpha"
    )

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 1.75.dp, color = borderColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = if (checked) "Completed" else "Not completed",
            tint = checkTint,
            modifier = Modifier
                .size((sizeDp * 0.62f).dp)
                .graphicsLayer { alpha = iconAlpha }
        )
    }
}

/**
 * Reusable animated check-off row for ingredients or cooking steps.
 * Enforces >= 48dp touch target, press-in scale, animated check mark, and soft dimming.
 */
@Composable
fun AnimatedCheckRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    checkedColor: Color = AccentAmber,
    checkTint: Color = OnAccent
) {
    val reduceMotion = rememberReduceMotion()
    val contentAlpha by animateFloatAsState(
        targetValue = if (checked) 0.56f else 1f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else CuisineTokens.DurationFastMs,
            easing = FastOutSlowInEasing
        ),
        label = "check_row_alpha"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CuisineTokens.TouchTargetMin)
            .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
            .background(CardSurface)
            .bouncyClickable(pressedScale = 0.98f, onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedCheckMark(
            checked = checked,
            checkedColor = checkedColor,
            checkTint = checkTint
        )
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { alpha = contentAlpha }
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = TextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

/**
 * Calm slide-up modal sheet on SheetSurface (#35312E) with soft scrim fade.
 * Switches to fade-only motion when Reduce Motion is enabled.
 */
@Composable
fun CuisineModalSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!visible) return
    val reduceMotion = rememberReduceMotion()
    var innerVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { innerVisible = true }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = innerVisible,
                enter = fadeIn(tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs)),
                exit = fadeOut(tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        )
                )
            }

            AnimatedVisibility(
                visible = innerVisible,
                enter = if (reduceMotion) {
                    fadeIn(tween(150))
                } else {
                    slideInVertically(
                        animationSpec = tween(CuisineTokens.DurationSheetMs, easing = FastOutSlowInEasing),
                        initialOffsetY = { it }
                    ) + fadeIn(tween(CuisineTokens.DurationFastMs))
                },
                exit = if (reduceMotion) {
                    fadeOut(tween(120))
                } else {
                    slideOutVertically(
                        animationSpec = tween(CuisineTokens.DurationFastMs, easing = FastOutSlowInEasing),
                        targetOffsetY = { it }
                    ) + fadeOut(tween(150))
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = CuisineTokens.RadiusSheet, topEnd = CuisineTokens.RadiusSheet))
                        .background(SheetSurface)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = CuisineTokens.ScreenMargin, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(SeparatorWarm)
                    )
                    Spacer(Modifier.height(16.dp))
                    content()
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
