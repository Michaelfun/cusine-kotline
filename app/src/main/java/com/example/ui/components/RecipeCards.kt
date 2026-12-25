package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Recipe
import com.example.data.model.resolveRecipeImage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.CardSurface
import com.example.ui.theme.Ember
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.MintLive
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted
import com.example.ui.theme.TextPrimary
import java.util.Locale

/**
 * Sushimi-inspired Hero Showcase Card with frosted bottom bar and white ArrowOutward CTA.
 */
@Composable
fun ShowcaseRecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier,
    showMatchBadge: Boolean = false
) {
    val coordinator = LocalSharedPhotoCoordinator.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .obsidianCard(cornerRadius = 28.dp, borderColor = Color.Transparent)
            .bouncyClickable(pressedScale = 0.97f) {
                coordinator.markSource(recipe.id, "showcase")
                onClick()
            }
            .testTag("recipe_card_${recipe.id}")
    ) {
        Image(
            painter = painterResource(id = resolveRecipeImage(recipe.imageKey)),
            contentDescription = recipe.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .sharedRecipePhoto(recipe.id, "showcase")
        )
        // Subtle editorial top/bottom vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x8A241C18),
                            0.35f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1.0f to Color(0xB8241C18)
                        )
                    )
                )
        )

        // Top metadata & Favorite
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${recipe.cookTimeMinutes} min",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = OnAccent
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = GoldAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.1f", recipe.rating)} · ${recipe.difficulty}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnAccent.copy(alpha = 0.88f)
                    )
                }
                if (showMatchBadge && recipe.matchedIngredientsCount > 0) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MintLive)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${recipe.matchedIngredientsCount} matched",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnAccent
                        )
                    }
                }
            }
            AnimatedHeartButton(isSaved = recipe.isSaved, onToggle = onToggleSave)
        }

        // Frosted floating bottom bar with ArrowOutward circle
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CardSurface.copy(alpha = 0.94f))
                .border(1.dp, Color.Transparent, RoundedCornerShape(22.dp))
                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${recipe.regionTag} · ${recipe.calories} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AccentAmber),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowOutward,
                    contentDescription = "Open recipe",
                    tint = OnAccent,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

/**
 * BBQ Pitmaster-inspired compact horizontal dark list row.
 */
@Composable
fun CompactRecipeListRow(
    recipe: Recipe,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier,
    showMatchBadge: Boolean = false
) {
    val coordinator = LocalSharedPhotoCoordinator.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .obsidianCard(cornerRadius = 20.dp, fillColor = SmokedCard)
            .bouncyClickable(pressedScale = 0.98f) {
                coordinator.markSource(recipe.id, "row")
                onClick()
            }
            .padding(10.dp)
            .testTag("recipe_row_${recipe.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .sharedRecipePhoto(recipe.id, "row")
                .clip(RoundedCornerShape(14.dp))
        ) {
            Image(
                painter = painterResource(id = resolveRecipeImage(recipe.imageKey)),
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                color = IvoryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (showMatchBadge && recipe.matchedIngredientsCount > 0) {
                    "${recipe.regionTag} · ${recipe.matchedIngredientsCount} matched"
                } else {
                    recipe.regionTag
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (showMatchBadge && recipe.matchedIngredientsCount > 0) MintLive else Ember
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = StoneMuted, modifier = Modifier.size(13.dp))
                    Text("${recipe.calories} kcal", style = MaterialTheme.typography.labelSmall, color = StoneMuted)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = StoneMuted, modifier = Modifier.size(13.dp))
                    Text("${recipe.cookTimeMinutes} min", style = MaterialTheme.typography.labelSmall, color = StoneMuted)
                }
            }
        }
        AnimatedHeartButton(
            isSaved = recipe.isSaved,
            onToggle = onToggleSave,
            containerColor = GraphiteInset,
            tintUnsaved = StoneMuted
        )
    }
}

/**
 * Airy dark 2-column food card for Home & Explorer grids.
 */
@Composable
fun GridRecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coordinator = LocalSharedPhotoCoordinator.current
    Column(
        modifier = modifier
            .obsidianCard(cornerRadius = 22.dp, fillColor = SmokedCard)
            .bouncyClickable(pressedScale = 0.96f) {
                coordinator.markSource(recipe.id, "legacy_grid")
                onClick()
            }
            .padding(8.dp)
            .testTag("recipe_grid_card_${recipe.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .sharedRecipePhoto(recipe.id, "legacy_grid")
                .clip(RoundedCornerShape(16.dp))
                .background(GraphiteElevated)
        ) {
            Image(
                painter = painterResource(id = resolveRecipeImage(recipe.imageKey)),
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            AnimatedHeartButton(
                isSaved = recipe.isSaved,
                onToggle = onToggleSave,
                modifier = Modifier.align(Alignment.TopEnd)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CardSurface.copy(alpha = 0.92f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${recipe.cookTimeMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (recipe.cookTimeMinutes <= 20) MintLive else IvoryInk
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = recipe.title,
            style = MaterialTheme.typography.titleSmall,
            color = IvoryInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = recipe.regionTag,
                style = MaterialTheme.typography.labelSmall,
                color = StoneMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Rounded.Star, contentDescription = "Rating", tint = GoldAmber, modifier = Modifier.size(13.dp))
                Text(
                    text = String.format(Locale.US, "%.1f", recipe.rating),
                    style = MaterialTheme.typography.labelSmall,
                    color = IvoryInk
                )
            }
        }
    }
}

/**
 * Compact dark horizontal scroll card for Quick Meals & Trending rows.
 */
@Composable
fun HorizontalRecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coordinator = LocalSharedPhotoCoordinator.current
    Column(
        modifier = modifier
            .width(172.dp)
            .obsidianCard(cornerRadius = 22.dp, fillColor = SmokedCard)
            .bouncyClickable(pressedScale = 0.96f) {
                coordinator.markSource(recipe.id, "hcard")
                onClick()
            }
            .testTag("recipe_h_card_${recipe.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .sharedRecipePhoto(recipe.id, "hcard")
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
        ) {
            Image(
                painter = painterResource(id = resolveRecipeImage(recipe.imageKey)),
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CardSurface.copy(alpha = 0.92f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${recipe.cookTimeMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (recipe.cookTimeMinutes <= 20) MintLive else Ember
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleSmall,
                color = IvoryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(13.dp))
                Text(
                    text = String.format(Locale.US, "%.1f", recipe.rating),
                    style = MaterialTheme.typography.labelSmall,
                    color = IvoryInk
                )
                Box(Modifier.size(3.dp).background(HairlineBorder, CircleShape))
                Text(
                    text = "${recipe.calories} kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = StoneMuted
                )
            }
        }
    }
}

@Composable
fun StatPillDark(
    icon: ImageVector,
    text: String,
    iconTint: Color = StoneMuted,
    textColor: Color = IvoryInk,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(GraphiteInset)
            .border(1.dp, HairlineBorder, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = textColor)
    }
}
