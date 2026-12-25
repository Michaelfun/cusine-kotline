package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.model.Recipe
import com.example.data.model.resolveRecipeImage
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SeparatorHairline
import com.example.ui.theme.ShadowSoftAmbient
import com.example.ui.theme.ShadowSoftSpot
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.rememberReduceMotion
import kotlin.math.abs

/**
 * Stacked swipeable card deck inspired by the attached reference layout,
 * reserved exclusively for Featured / Chef's Specials.
 * Soft light mode (#FCFCFB), large round food photo, dish name, and prep time only.
 */
@Composable
fun StackedSpecialsDeck(
    recipes: List<Recipe>,
    onOpenRecipe: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (recipes.isEmpty()) return

    val reduceMotion = rememberReduceMotion()
    var topIndex by remember(recipes) { mutableIntStateOf(0) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }

    val animatedOffsetX by animateFloatAsState(
        targetValue = dragOffsetX,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "deck_drag_x"
    )

    val count = recipes.size
    val visibleDepth = minOf(3, count)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(352.dp)
                .pointerInput(recipes) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(dragOffsetX) > 110f && count > 1) {
                                topIndex = if (dragOffsetX < 0f) {
                                    (topIndex + 1) % count
                                } else {
                                    (topIndex - 1 + count) % count
                                }
                            }
                            dragOffsetX = 0f
                        },
                        onDragCancel = { dragOffsetX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            if (count > 1) {
                                dragOffsetX += dragAmount
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            for (layer in (visibleDepth - 1) downTo 0) {
                val item = recipes[(topIndex + layer) % count]
                val isTop = layer == 0
                val restingRotation = when (layer) {
                    1 -> -5f
                    2 -> -10f
                    else -> 0f
                }
                val restingScale = 1f - (layer * 0.055f)
                val restingOffsetX = -(layer * 18f)
                val restingOffsetY = layer * 10f

                val scale by animateFloatAsState(
                    targetValue = restingScale,
                    animationSpec = if (reduceMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
                    label = "deck_scale_$layer"
                )
                val offsetY by animateFloatAsState(
                    targetValue = restingOffsetY,
                    animationSpec = if (reduceMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
                    label = "deck_y_$layer"
                )

                val cardModifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(332.dp)
                    .zIndex((visibleDepth - layer).toFloat())
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = restingOffsetX + if (isTop) animatedOffsetX else 0f
                        translationY = offsetY
                        rotationZ = restingRotation + if (isTop && !reduceMotion) (animatedOffsetX / 36f) else 0f
                    }
                    .softCard(
                        cornerRadius = 24.dp,
                        fillColor = SurfaceCard,
                        elevation = if (isTop) CuisineTokens.ShadowDeck else 4.dp
                    )
                    .then(
                        if (isTop) {
                            Modifier
                                .bouncyClickable(pressedScale = 0.98f) { onOpenRecipe(item.id) }
                                .testTag("specials_top_card_${item.id}")
                        } else Modifier
                    )

                Column(
                    modifier = cardModifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Large round centered dish photo with generous empty space
                    Box(
                        modifier = Modifier
                            .size(196.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = CircleShape,
                                ambientColor = ShadowSoftAmbient,
                                spotColor = ShadowSoftSpot
                            )
                            .clip(CircleShape)
                    ) {
                        SoftFadeImage(
                            resId = resolveRecipeImage(item.imageKey),
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Dish name + single supporting detail (prep time only)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = InkPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${item.cookTimeMinutes} min prep",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = InkSecondary
                        )
                    }
                }
            }
        }

        if (count > 1) {
            Spacer(Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                recipes.forEachIndexed { idx, _ ->
                    val isSelected = idx == topIndex
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (isSelected) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) AccentTerracotta else SeparatorHairline)
                    )
                }
            }
        }
    }
}

/**
 * Calm, decluttered 2-column food card following Apple HIG:
 * Large round photo, dish name, and ONE supporting detail (prep time).
 */
@Composable
fun MenuGridCard(
    recipe: Recipe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coordinator = LocalSharedPhotoCoordinator.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .softCard(
                cornerRadius = CuisineTokens.RadiusCard,
                fillColor = SurfaceCard,
                elevation = CuisineTokens.ShadowCard
            )
            .bouncyClickable(pressedScale = 0.97f) {
                coordinator.markSource(recipe.id, "grid")
                onClick()
            }
            .padding(CuisineTokens.CardPadding)
            .testTag("menu_grid_card_${recipe.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .aspectRatio(1f)
                .sharedRecipePhoto(recipeId = recipe.id, source = "grid")
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = ShadowSoftAmbient,
                    spotColor = ShadowSoftSpot
                )
                .clip(CircleShape)
        ) {
            SoftFadeImage(
                resId = resolveRecipeImage(recipe.imageKey),
                contentDescription = recipe.title,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = recipe.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                lineHeight = 21.sp
            ),
            color = InkPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            minLines = 2
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${recipe.cookTimeMinutes} min",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = InkSecondary,
            maxLines = 1
        )
    }
}

/**
 * Calm single-column menu row: large round dish photo, dish name, and prep time only.
 */
@Composable
fun MenuListRow(
    recipe: Recipe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coordinator = LocalSharedPhotoCoordinator.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .softCard(
                cornerRadius = CuisineTokens.RadiusCard,
                fillColor = SurfaceCard,
                elevation = CuisineTokens.ShadowCard
            )
            .bouncyClickable(pressedScale = 0.98f) {
                coordinator.markSource(recipe.id, "list")
                onClick()
            }
            .padding(CuisineTokens.CardPadding)
            .testTag("menu_list_row_${recipe.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .sharedRecipePhoto(recipeId = recipe.id, source = "list")
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = ShadowSoftAmbient,
                    spotColor = ShadowSoftSpot
                )
                .clip(CircleShape)
        ) {
            SoftFadeImage(
                resId = resolveRecipeImage(recipe.imageKey),
                contentDescription = recipe.title,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${recipe.cookTimeMinutes} min prep",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }
    }
}
