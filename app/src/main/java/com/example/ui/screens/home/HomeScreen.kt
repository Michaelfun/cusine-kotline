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
import com.example.data.model.CookedHistoryItem
import com.example.data.model.Recipe
import com.example.data.model.UserProfile
import com.example.ui.components.MenuGridCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.YourSpecialsArc
import com.example.ui.components.bouncyClickable
import com.example.ui.components.softCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentText
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BarTranslucent
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion

/**
 * Warm light Home screen on #F5EDE4:
 * - Translucent top bar on scroll with large bold title and profile button
 * - Single clean "What's in your fridge?" shortcut
 * - "Your Specials": personal cooking diary on a curved warm Canvas string arc
 * - Roomy 2-column Menu grid below (photo, name, prep time only)
 * - Generous bottom clearance so nothing hides behind the curved notch bar & raised ball
 */
@Composable
fun HomeScreen(
    recipes: List<Recipe>,
    cookedHistory: List<CookedHistoryItem>,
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
        targetValue = if (isScrolled) BarTranslucent else Color.Transparent,
        animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
        label = "home_header_bg"
    )

    val menuItems = remember(recipes) {
        recipes.take(6)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(
                top = 72.dp,
                bottom = 148.dp
            ),
            verticalArrangement = Arrangement.spacedBy(CuisineTokens.SectionGap)
        ) {
            // 1. Calm single pantry shortcut bar
            item {
                StaggeredEntrance(
                    index = 0,
                    onceKey = "home_fridge_cta",
                    modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                            .background(SheetSurface)
                            .bouncyClickable(pressedScale = 0.98f, onClick = onOpenPantry)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("home_fridge_cta"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "What's in your fridge?",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = TextSecondary
                        )
                    }
                }
            }

            // 2. Your Specials (personal cooking diary on half-circle string arc)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin)
                    ) {
                        Text(
                            text = "Your Specials",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (cookedHistory.isEmpty()) {
                                "Your personal cooking diary"
                            } else {
                                "Recent meals along your diary"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    YourSpecialsArc(
                        meals = cookedHistory,
                        onOpenRecipe = onOpenRecipe,
                        onBrowseRecipes = { onSeeAllCategory("All") }
                    )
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
                            color = TextPrimary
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
                                color = AccentText
                            )
                        }
                    }

                    if (menuItems.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .softCard(
                                    cornerRadius = CuisineTokens.RadiusCard,
                                    fillColor = CardSurface,
                                    elevation = CuisineTokens.ShadowCard
                                )
                                .padding(24.dp)
                                .testTag("home_menu_empty"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No matching recipes",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Try adjusting your dietary preferences in Settings to see more dishes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .heightIn(min = CuisineTokens.TouchTargetMin)
                                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                    .bouncyClickable(pressedScale = 0.96f) { onSeeAllCategory("All") }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Open Recipes",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = AccentText
                                )
                            }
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
                                            onceKey = "home_menu_${recipe.id}",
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

        // Translucent top bar pinned gracefully above content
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
                    color = TextPrimary
                )
                Box(
                    modifier = Modifier
                        .size(CuisineTokens.TouchTargetMin)
                        .softCard(
                            cornerRadius = 24.dp,
                            fillColor = CardSurface,
                            elevation = 2.dp
                        )
                        .bouncyClickable(pressedScale = 0.94f, onClick = onOpenProfile)
                        .testTag("home_profile_avatar"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Open profile",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            if (isScrolled) {
                HorizontalDivider(thickness = 0.5.dp, color = SeparatorWarm)
            }
        }
    }
}
