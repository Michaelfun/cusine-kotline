package com.example.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Recipe
import com.example.data.model.UserProfile
import com.example.ui.components.MenuGridCard
import com.example.ui.components.SkeletonBlock
import com.example.ui.components.StackedSpecialsDeck
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SeparatorHairline
import com.example.ui.theme.SurfaceBarTranslucent
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.WarmCanvas
import com.example.ui.theme.rememberReduceMotion

/**
 * Apple-HIG redesigned Home screen:
 * - Soft warm light canvas (#F6F4F1) with translucent scrolled top bar
 * - Single clear primary focus: swipeable stacked deck for Special Offers / Featured dishes
 * - Roomy 2-column Menu grid below showing only round dish photo, name, and prep time
 * - Zero repeated badges, zero calories/ratings on cards, >= 13sp typography, >= 48dp touch targets
 */
@Composable
fun HomeScreen(
    recipes: List<Recipe>,
    userProfile: UserProfile,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onOpenRecipe: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenPantry: () -> Unit,
    onSeeAllCategory: (String) -> Unit,
    onOpenProfile: () -> Unit
) {
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 20 }
    }
    val reduceMotion = rememberReduceMotion()
    val headerBg by animateColorAsState(
        targetValue = if (isScrolled) SurfaceBarTranslucent else Color.Transparent,
        animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
        label = "home_header_bg"
    )

    val specials = remember(recipes) {
        val featured = recipes.filter { it.isFeatured }
        (if (featured.size >= 3) featured else recipes).take(4)
    }

    val menuItems = remember(recipes) {
        recipes.take(6)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCanvas)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(
                top = 72.dp,
                bottom = 116.dp
            ),
            verticalArrangement = Arrangement.spacedBy(CuisineTokens.SectionGap)
        ) {
            // 1. Calm single pantry shortcut bar
            item {
                StaggeredEntrance(
                    index = 0,
                    modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                            .background(SurfaceMuted)
                            .bouncyClickable(pressedScale = 0.98f, onClick = onOpenPantry)
                            .padding(horizontal = 16.dp)
                            .testTag("home_fridge_cta"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "What's in your fridge?",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = InkSecondary
                        )
                    }
                }
            }

            // 2. Stacked Swipeable Specials Deck (reference layout in soft light mode)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(CuisineTokens.SpaceMd)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin)
                    ) {
                        Text(
                            text = "Chef's Specials",
                            style = MaterialTheme.typography.headlineLarge,
                            color = InkPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Swipe to explore today's highlights",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }

                    if (specials.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 36.dp)
                        ) {
                            SkeletonBlock(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(332.dp),
                                cornerRadius = 24.dp
                            )
                        }
                    } else {
                        StackedSpecialsDeck(
                            recipes = specials,
                            onOpenRecipe = onOpenRecipe
                        )
                    }
                }
            }

            // 3. Roomy 2-Column Menu Grid (photo, name, prep time only)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(CuisineTokens.SpaceMd)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Menu",
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 24.sp),
                            color = InkPrimary
                        )
                        Box(
                            modifier = Modifier
                                .heightIn(min = CuisineTokens.TouchTargetMin)
                                .bouncyClickable { onSeeAllCategory("All") }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "See all",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = AccentTerracotta
                            )
                        }
                    }

                    if (menuItems.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CuisineTokens.GridGap)
                        ) {
                            SkeletonBlock(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(230.dp),
                                cornerRadius = CuisineTokens.RadiusCard
                            )
                            SkeletonBlock(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(230.dp),
                                cornerRadius = CuisineTokens.RadiusCard
                            )
                        }
                    } else {
                        val rows = menuItems.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(CuisineTokens.GridGap)) {
                            rows.forEachIndexed { rowIdx, pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(CuisineTokens.GridGap)
                                ) {
                                    pair.forEachIndexed { colIdx, recipe ->
                                        StaggeredEntrance(
                                            index = rowIdx * 2 + colIdx,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            MenuGridCard(
                                                recipe = recipe,
                                                onClick = { onOpenRecipe(recipe.id) }
                                            )
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Translucent frosted top bar pinned gracefully above content
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(headerBg)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = CuisineTokens.ScreenMargin),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Discover",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                    color = InkPrimary
                )
                Box(
                    modifier = Modifier
                        .size(CuisineTokens.TouchTargetMin)
                        .clip(CircleShape)
                        .background(SurfaceCard)
                        .bouncyClickable(pressedScale = 0.94f, onClick = onOpenProfile)
                        .testTag("home_profile_avatar"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Open profile",
                        tint = InkPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            if (isScrolled) {
                HorizontalDivider(thickness = 0.5.dp, color = SeparatorHairline)
            }
        }
    }
}
