package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.example.data.model.CookedHistoryItem
import com.example.data.model.resolveRecipeImage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.ShadowSoftSpot
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * "Your Specials" personal cooking diary carousel:
 * - Displays up to 7 newest entries from CuisineViewModel.cookedHistory
 * - Half-circle arc layout: current meal large at top center; previous and next
 *   lower at ~45% size and ~40% opacity
 * - Thin warm string drawn via Canvas follows the arc; plates slide along it like beads
 * - Finite HorizontalPager (no looping) where position, size, opacity & rotation follow the finger
 * - Cross-fading dish name and date below; tapping opens the recipe
 * - Respects rememberReduceMotion()
 */
@Composable
fun YourSpecialsArc(
    meals: List<CookedHistoryItem>,
    onOpenRecipe: (String) -> Unit,
    onBrowseRecipes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val diaryMeals = remember(meals) {
        meals.sortedByDescending { it.cookedAtMillis }.take(7)
    }

    if (diaryMeals.isEmpty()) {
        YourSpecialsEmptyState(
            onBrowseRecipes = onBrowseRecipes,
            modifier = modifier.padding(horizontal = CuisineTokens.ScreenMargin)
        )
        return
    }

    val reduceMotion = rememberReduceMotion()
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { diaryMeals.size }
    )
    val density = LocalDensity.current
    val coordinator = LocalSharedPhotoCoordinator.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(264.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val containerWidthPx = with(density) { maxWidth.toPx() }
            val heroSizeDp = 192.dp
            val heroSizePx = with(density) { heroSizeDp.toPx() }
            val topCenterY = with(density) { 112.dp.toPx() }
            val arcRadiusPx = (containerWidthPx * 0.44f).coerceAtLeast(heroSizePx * 0.92f)
            val arcCenterY = topCenterY + arcRadiusPx
            val maxAngleRad = 0.92f // ~53 deg left/right along the upper half-circle

            // Warm thin string following the exact circular arc behind the plates
            Canvas(modifier = Modifier.fillMaxSize()) {
                val samples = 64
                val startAngle = -1.28f
                val endAngle = 1.28f
                val path = Path()
                for (i in 0..samples) {
                    val t = i.toFloat() / samples.toFloat()
                    val theta = lerp(startAngle, endAngle, t)
                    val x = (size.width / 2f) + sin(theta) * arcRadiusPx
                    val y = arcCenterY - cos(theta) * arcRadiusPx
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to AccentAmber.copy(alpha = 0f),
                            0.16f to AccentAmber.copy(alpha = 0.35f),
                            0.5f to AccentAmber.copy(alpha = 0.65f),
                            0.84f to AccentAmber.copy(alpha = 0.35f),
                            1.0f to AccentAmber.copy(alpha = 0f)
                        )
                    ),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Tiny anchor knot at apex behind the active plate
                drawCircle(
                    color = AccentAmber.copy(alpha = 0.5f),
                    radius = 3.dp.toPx(),
                    center = Offset(size.width / 2f, topCenterY)
                )
            }

            // Finite HorizontalPager where plates glide along the Canvas arc like beads
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 2,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("your_specials_pager")
            ) { page ->
                val meal = diaryMeals[page]
                val relOffset = (page - pagerState.currentPage) - pagerState.currentPageOffsetFraction
                val absOffset = abs(relOffset)
                val clamped = absOffset.coerceIn(0f, 1.5f)

                val angle = (relOffset * maxAngleRad).coerceIn(-1.45f, 1.45f)
                val desiredOffsetX = if (reduceMotion) {
                    relOffset * containerWidthPx * 0.42f
                } else {
                    sin(angle) * arcRadiusPx
                }
                val desiredCenterY = if (reduceMotion) {
                    topCenterY
                } else {
                    arcCenterY - cos(angle) * arcRadiusPx
                }

                // Cancel pager's default linear slot displacement so beads follow the true arc
                val cancelLinearX = relOffset * containerWidthPx
                val scale = if (reduceMotion) {
                    if (absOffset < 0.5f) 1f else 0.72f
                } else {
                    lerp(1f, 0.45f, absOffset.coerceIn(0f, 1f)) -
                        ((clamped - 1f).coerceAtLeast(0f) * 0.25f)
                }
                val plateAlpha = when {
                    absOffset <= 1f -> lerp(1f, 0.40f, absOffset)
                    else -> lerp(0.40f, 0f, ((absOffset - 1f) / 0.45f).coerceIn(0f, 1f))
                }
                val rotation = if (reduceMotion) 0f else (relOffset * 18f).coerceIn(-28f, 28f)
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(10f - absOffset)
                        .graphicsLayer {
                            translationX = desiredOffsetX - cancelLinearX
                            translationY = desiredCenterY - (heroSizePx / 2f)
                            scaleX = scale.coerceAtLeast(0.15f)
                            scaleY = scale.coerceAtLeast(0.15f)
                            alpha = plateAlpha
                            rotationZ = rotation
                        },
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .size(heroSizeDp)
                            .sharedRecipePhoto(
                                recipeId = meal.recipeId,
                                source = "specials",
                                enabled = absOffset < 0.45f
                            )
                            .shadow(
                                elevation = if (absOffset < 0.35f) 5.dp else 2.dp,
                                shape = CircleShape,
                                ambientColor = ShadowSoftSpot,
                                spotColor = ShadowSoftSpot
                            )
                            .clip(CircleShape)
                            .background(CardSurface)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                enabled = absOffset < 0.45f,
                                onClick = {
                                    coordinator.markSource(meal.recipeId, "specials")
                                    onOpenRecipe(meal.recipeId)
                                }
                            )
                            .testTag("specials_bead_$page")
                    ) {
                        SoftFadeImage(
                            resId = resolveRecipeImage(meal.imageKey),
                            contentDescription = meal.recipeTitle,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Cross-fading Dish Name & Date below the arc
        val activeMeal = diaryMeals.getOrNull(pagerState.currentPage) ?: diaryMeals.first()
        AnimatedContent(
            targetState = activeMeal,
            transitionSpec = {
                fadeIn(tween(durationMillis = if (reduceMotion) 0 else 240)) togetherWith
                    fadeOut(tween(durationMillis = if (reduceMotion) 0 else 180))
            },
            label = "specials_caption_fade"
        ) { meal ->
            val dateLabel = remember(meal.cookedAtMillis) { formatDiaryDate(meal.cookedAtMillis) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CuisineTokens.ScreenMargin)
                    .bouncyClickable(pressedScale = 0.98f) {
                        coordinator.markSource(meal.recipeId, "specials")
                        onOpenRecipe(meal.recipeId)
                    }
                    .padding(vertical = 4.dp)
                    .testTag("specials_caption_${meal.recipeId}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = meal.recipeTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Minimal finite page dots when more than 1 meal is logged
        if (diaryMeals.size > 1) {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "Meal ${pagerState.currentPage + 1} of ${diaryMeals.size}"
                },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                diaryMeals.forEachIndexed { idx, _ ->
                    val isSelected = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (isSelected) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) AccentAmber else SeparatorWarm)
                    )
                }
            }
        }
    }
}

@Composable
private fun YourSpecialsEmptyState(
    onBrowseRecipes: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .softCard(
                cornerRadius = CuisineTokens.RadiusCard,
                fillColor = CardSurface,
                elevation = CuisineTokens.ShadowCard
            )
            .padding(horizontal = 24.dp, vertical = 28.dp)
            .testTag("your_specials_empty"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Quiet minimal arc illustration echoing the string-and-bead diary motif
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(44.dp)
        ) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.85f)
                quadraticTo(
                    size.width / 2f, -size.height * 0.2f,
                    size.width, size.height * 0.85f
                )
            }
            drawPath(
                path = path,
                color = AccentAmber.copy(alpha = 0.45f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = AccentAmber,
                radius = 7.dp.toPx(),
                center = Offset(size.width / 2f, size.height * 0.32f)
            )
            drawCircle(
                color = CardSurface,
                radius = 3.dp.toPx(),
                center = Offset(size.width / 2f, size.height * 0.32f)
            )
            drawCircle(
                color = SeparatorWarm,
                radius = 4.dp.toPx(),
                center = Offset(size.width * 0.16f, size.height * 0.62f)
            )
            drawCircle(
                color = SeparatorWarm,
                radius = 4.dp.toPx(),
                center = Offset(size.width * 0.84f, size.height * 0.62f)
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Your diary starts with your first meal",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Mark any recipe cooked to pin it along your arc.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .heightIn(min = CuisineTokens.TouchTargetMin)
                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                .background(AccentAmber)
                .bouncyClickable(pressedScale = 0.96f, onClick = onBrowseRecipes)
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .testTag("your_specials_browse_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Browse Recipes",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = OnAccent
            )
        }
    }
}

private fun formatDiaryDate(timestampMillis: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestampMillis }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)
    return when {
        sameYear && dayDiff == 0 -> "Cooked today"
        sameYear && dayDiff == 1 -> "Cooked yesterday"
        else -> {
            val fmt = SimpleDateFormat("MMM d", Locale.getDefault())
            "Cooked ${fmt.format(Date(timestampMillis))}"
        }
    }
}
