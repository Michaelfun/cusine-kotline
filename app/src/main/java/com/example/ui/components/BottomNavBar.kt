package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import com.example.R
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.CardSurface
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.ShadowSoftSpot
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

enum class MainTab(
    val routeKey: String,
    val label: String,
    val activeIcon: ImageVector? = null,
    val inactiveIcon: ImageVector? = null,
    @DrawableRes val activeIconRes: Int? = null,
    @DrawableRes val inactiveIconRes: Int? = null
) {
    Home("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    Recipes("recipes", "Recipes", Icons.Rounded.RestaurantMenu, Icons.Outlined.RestaurantMenu),
    Pantry("pantry", "Pantry", Icons.Rounded.Kitchen, Icons.Outlined.Kitchen),
    AiChef(
        routeKey = "ai_chef",
        label = "Chef",
        activeIconRes = R.drawable.ic_chef_hat_filled,
        inactiveIconRes = R.drawable.ic_chef_hat_outlined
    ),
    Profile("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
private fun MainTab.iconPainter(isActive: Boolean): Painter {
    val vector = if (isActive) activeIcon else inactiveIcon
    if (vector != null) return rememberVectorPainter(vector)
    val resId = requireNotNull(if (isActive) activeIconRes else inactiveIconRes)
    return painterResource(id = resId)
}

/**
 * Custom bottom navigation bar inspired by Mobile_Menu_UI_Design:
 * - Warm #FBF7EE bar with smooth curved concave notch drawn via custom Path
 * - Selected icon nested inside a raised #C2461F accent ball (white icon)
 * - ~450ms choreography on tab change: notch closes -> ball arcs across ->
 *   notch opens under new tab -> ball lands with a soft spring bounce
 * - Fast repeated taps interrupt and redirect the ball smoothly from mid-air
 * - Respects rememberReduceMotion() with simple crossfades
 */
@Composable
fun CuisineBottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = MainTab.entries
    val targetIndex = tabs.indexOf(activeTab).coerceAtLeast(0)
    val reduceMotion = rememberReduceMotion()
    val density = LocalDensity.current

    val ballSize = 52.dp
    val barHeight = 76.dp
    val arcHeadroom = 36.dp
    val totalHeight = barHeight + arcHeadroom
    val notchHalfWidthDp = 44.dp
    val notchDepthDp = 34.dp

    val ballX = remember { Animatable(targetIndex.toFloat()) }
    val ballLift = remember { Animatable(0f) } // 0 = seated in cradle, 1 = high jump apex
    val ballScale = remember { Animatable(1f) }
    val notchX = remember { Animatable(targetIndex.toFloat()) }
    val notchOpen = remember { Animatable(1f) }

    var isInitialized by remember { mutableStateOf(false) }
    var measuredWidthPx by remember { mutableStateOf(0f) }

    LaunchedEffect(targetIndex, reduceMotion) {
        if (!isInitialized) {
            ballX.snapTo(targetIndex.toFloat())
            notchX.snapTo(targetIndex.toFloat())
            notchOpen.snapTo(1f)
            ballLift.snapTo(0f)
            ballScale.snapTo(1f)
            isInitialized = true
            return@LaunchedEffect
        }

        if (reduceMotion) {
            notchX.snapTo(targetIndex.toFloat())
            ballX.snapTo(targetIndex.toFloat())
            ballLift.snapTo(0f)
            ballScale.snapTo(1f)
            notchOpen.snapTo(1f)
            return@LaunchedEffect
        }

        // Phase 1 (~90ms): close current notch & launch upward
        coroutineScope {
            launch {
                notchOpen.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                )
            }
            launch {
                ballLift.animateTo(
                    targetValue = 0.55f,
                    animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                )
            }
            launch {
                ballScale.animateTo(
                    targetValue = 0.9f,
                    animationSpec = tween(durationMillis = 90)
                )
            }
        }

        // Move closed notch seamlessly to destination slot
        notchX.snapTo(targetIndex.toFloat())

        // Phase 2 (~210ms): jump in a smooth parabolic arc to the new tab
        coroutineScope {
            launch {
                ballX.animateTo(
                    targetValue = targetIndex.toFloat(),
                    animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
                )
            }
            launch {
                ballLift.animateTo(
                    targetValue = 1.0f,
                    animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing)
                )
                ballLift.animateTo(
                    targetValue = 0.25f,
                    animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing)
                )
            }
            launch {
                ballScale.animateTo(
                    targetValue = 1.04f,
                    animationSpec = tween(durationMillis = 160)
                )
            }
        }

        // Phase 3 (~150ms): open notch and settle ball with soft spring bounce
        coroutineScope {
            launch {
                notchOpen.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
                )
            }
            launch {
                ballLift.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.56f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                ballScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.62f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
                .onSizeChanged { measuredWidthPx = it.width.toFloat() }
        ) {
            // Custom curved notch bar (#FBF7EE)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeight)
            ) {
                val tabCount = tabs.size.coerceAtLeast(1)
                val slotWidth = size.width / tabCount
                val barTopY = arcHeadroom.toPx()
                val cx = slotWidth * (notchX.value + 0.5f)
                val halfW = notchHalfWidthDp.toPx()
                val depth = notchDepthDp.toPx() * notchOpen.value

                val leftJoin = (cx - halfW).coerceAtLeast(0f)
                val rightJoin = (cx + halfW).coerceAtMost(size.width)

                val notchPath = Path().apply {
                    moveTo(0f, barTopY)
                    if (notchOpen.value > 0.01f) {
                        lineTo(leftJoin, barTopY)
                        cubicTo(
                            cx - halfW * 0.56f, barTopY,
                            cx - halfW * 0.52f, barTopY + depth,
                            cx, barTopY + depth
                        )
                        cubicTo(
                            cx + halfW * 0.52f, barTopY + depth,
                            cx + halfW * 0.56f, barTopY,
                            rightJoin, barTopY
                        )
                    }
                    lineTo(size.width, barTopY)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }

                // Seamless solid warm bar fill
                drawPath(path = notchPath, color = CardSurface)

                // Subtle top edge definition matching warm palette (no pure black)
                val topEdgePath = Path().apply {
                    moveTo(0f, barTopY)
                    if (notchOpen.value > 0.01f) {
                        lineTo(leftJoin, barTopY)
                        cubicTo(
                            cx - halfW * 0.56f, barTopY,
                            cx - halfW * 0.52f, barTopY + depth,
                            cx, barTopY + depth
                        )
                        cubicTo(
                            cx + halfW * 0.52f, barTopY + depth,
                            cx + halfW * 0.56f, barTopY,
                            rightJoin, barTopY
                        )
                    }
                    lineTo(size.width, barTopY)
                }
                drawPath(
                    path = topEdgePath,
                    color = SeparatorWarm,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Raised jumping accent ball
            if (measuredWidthPx > 0f) {
                val ballSizePx = with(density) { ballSize.toPx() }
                val barTopPx = with(density) { arcHeadroom.toPx() }
                val slotWidth = measuredWidthPx / tabs.size
                val seatedTopY = barTopPx - (ballSizePx * 0.42f)
                val jumpTravelPx = with(density) { 26.dp.toPx() }

                val ballCenterX = slotWidth * (ballX.value + 0.5f)
                val ballTranslationX = ballCenterX - (ballSizePx / 2f)
                val ballTranslationY = seatedTopY - (ballLift.value * jumpTravelPx)

                Box(
                    modifier = Modifier
                        .size(ballSize)
                        .graphicsLayer {
                            translationX = ballTranslationX
                            translationY = ballTranslationY
                            scaleX = ballScale.value
                            scaleY = ballScale.value
                        }
                        .shadow(
                            elevation = 4.dp,
                            shape = CircleShape,
                            ambientColor = ShadowSoftSpot,
                            spotColor = ShadowSoftSpot
                        )
                        .clip(CircleShape)
                        .background(AccentAmber),
                    contentAlignment = Alignment.Center
                ) {
                    val displayedTab = tabs[targetIndex]
                    Icon(
                        painter = displayedTab.iconPainter(isActive = true),
                        contentDescription = null,
                        tint = OnAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // 5 Interactive Tab Slots (>= 48dp touch target each, crisp 13sp labels)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(barHeight)
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                tabs.forEachIndexed { idx, tab ->
                    val isSelected = idx == targetIndex
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) TextPrimary else TextSecondary,
                        animationSpec = tween(if (reduceMotion) 0 else 200),
                        label = "tab_label_${tab.routeKey}"
                    )
                    val iconAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 0f else 1f,
                        animationSpec = tween(if (reduceMotion) 0 else 150),
                        label = "tab_icon_alpha_${tab.routeKey}"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(barHeight - 6.dp)
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag("nav_tab_${tab.routeKey}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.height(14.dp))
                        Box(
                            modifier = Modifier.size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = tab.iconPainter(isActive = false),
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(23.dp)
                                    .graphicsLayer { alpha = iconAlpha }
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = labelColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Solid #292624 navigation-bar inset extension so gestures never expose background gaps
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface)
                .windowInsetsPadding(WindowInsets.navigationBars)
        )
    }
}
