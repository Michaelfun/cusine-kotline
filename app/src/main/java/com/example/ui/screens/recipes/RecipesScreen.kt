package com.example.ui.screens.recipes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.matching.RecipeMatcher
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.Recipe
import com.example.ui.components.CuisineModalSheet
import com.example.ui.components.MenuGridCard
import com.example.ui.components.MenuListRow
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.softCard
import com.example.ui.state.RecipeFilters
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentText
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BarTranslucent
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion

/**
 * Warm light Recipes screen on #F5EDE4:
 * - Large bold title, subtle count, layout toggle & filter button (>= 48dp targets)
 * - Clean search field on #EFE6DA and minimal cuisine filter capsules
 * - Roomy 2-column grid or single-column list cards showing photo, name & prep time only
 * - Shared-element photo expansion into RecipeDetailScreen
 * - Slide-up filter sheet honoring Reduce Motion
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipesScreen(
    recipes: List<Recipe>,
    safeRecipeCount: Int,
    totalRecipeCount: Int,
    activeDietaryPreferences: Set<String>,
    filters: RecipeFilters,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onUpdateFilters: (Int?, String?) -> Unit,
    onUpdateDietaryPreferences: (Set<String>) -> Unit,
    onToggleLayout: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onToggleSave: (String) -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showDietarySheet by remember { mutableStateOf(false) }
    val reduceMotion = rememberReduceMotion()
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 }
    }

    val activeMeta = remember(filters.selectedCategory) {
        CuisineCatalogMeta.categories.find { it.id == filters.selectedCategory }
            ?: CuisineCatalogMeta.categories.first()
    }
    val hasActiveFilters = filters.maxCookTimeMinutes != null || filters.difficulty != null
    val dietarySummary = remember(safeRecipeCount, totalRecipeCount, activeDietaryPreferences) {
        RecipeMatcher.dietaryFilterSummary(
            safeCount = safeRecipeCount,
            totalCount = totalRecipeCount,
            dietaryPreferences = activeDietaryPreferences
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Calm Header & Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isScrolled) BarTranslucent else AppBackground)
                .padding(top = 10.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CuisineTokens.ScreenMargin),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recipes",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                        color = TextPrimary
                    )
                    Text(
                        text = if (activeMeta.id == "All") {
                            "${recipes.size} dishes"
                        } else {
                            "${activeMeta.label} · ${recipes.size} dishes"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                        color = TextSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onToggleLayout,
                        modifier = Modifier.testTag("recipes_layout_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .softCard(
                                    cornerRadius = 22.dp,
                                    fillColor = CardSurface,
                                    elevation = 2.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (filters.isGridLayout) {
                                    Icons.Outlined.ViewAgenda
                                } else {
                                    Icons.Outlined.GridView
                                },
                                contentDescription = "Switch card layout",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier.testTag("recipes_filter_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .softCard(
                                    cornerRadius = 22.dp,
                                    fillColor = if (hasActiveFilters) AccentAmber else CardSurface,
                                    elevation = 2.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Filter recipes",
                                tint = if (hasActiveFilters) OnAccent else TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Inset Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CuisineTokens.ScreenMargin)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                    .background(SheetSurface)
                    .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (filters.searchQuery.isEmpty()) {
                        Text(
                            text = "Search recipes or ingredients",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = TextSecondary
                        )
                    }
                    BasicTextField(
                        value = filters.searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            color = TextPrimary
                        ),
                        cursorBrush = SolidColor(AccentAmber),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recipes_search_input")
                    )
                }
                if (filters.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Minimal Cuisine Filter Pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = CuisineTokens.ScreenMargin),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CuisineCatalogMeta.categories, key = { it.id }) { cat ->
                    val isActive = cat.id == filters.selectedCategory
                    val bg by animateColorAsState(
                        targetValue = if (isActive) AccentAmber else CardSurface,
                        animationSpec = if (reduceMotion) tween(0) else CuisineTokens.softSpring(),
                        label = "pill_bg_${cat.id}"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isActive) OnAccent else TextPrimary,
                        animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                        label = "pill_fg_${cat.id}"
                    )
                    Box(
                        modifier = Modifier
                            .heightIn(min = CuisineTokens.TouchTargetMin)
                            .softCard(
                                cornerRadius = CuisineTokens.RadiusPill,
                                fillColor = bg,
                                elevation = if (isActive) 0.dp else 2.dp
                            )
                            .bouncyClickable(pressedScale = 0.95f) { onSelectCategory(cat.id) }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("recipes_cat_pill_${cat.id.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = labelColor
                        )
                    }
                }
            }

            if (dietarySummary != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CuisineTokens.ScreenMargin)
                        .heightIn(min = CuisineTokens.TouchTargetMin)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                        .background(SheetSurface)
                        .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                        .testTag("recipes_dietary_filter_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = AccentText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = dietarySummary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .heightIn(min = CuisineTokens.TouchTargetMin)
                            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                            .bouncyClickable(pressedScale = 0.95f) { showDietarySheet = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("recipes_edit_dietary_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Edit filters",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = AccentText
                        )
                    }
                }
            }

            if (isScrolled) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 0.5.dp, color = SeparatorWarm)
            }
        }

        // Content List / Grid
        AnimatedContent(
            targetState = filters.isGridLayout,
            transitionSpec = {
                fadeIn(tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs)) togetherWith
                    fadeOut(tween(if (reduceMotion) 0 else 140))
            },
            label = "explore_layout_switch",
            modifier = Modifier.weight(1f)
        ) { isGrid ->
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = CuisineTokens.ScreenMargin,
                    end = CuisineTokens.ScreenMargin,
                    top = 12.dp,
                    bottom = 148.dp
                ),
                verticalArrangement = Arrangement.spacedBy(CuisineTokens.GridGap)
            ) {
                if (recipes.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                                .softCard(
                                    cornerRadius = CuisineTokens.RadiusCard,
                                    fillColor = CardSurface,
                                    elevation = CuisineTokens.ShadowCard
                                )
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(SheetSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestaurantMenu,
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "No recipes found",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Try clearing your search, filters, or checking your dietary preferences in Settings.",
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
                                    .bouncyClickable(pressedScale = 0.96f) {
                                        onSelectCategory("All")
                                        onSearchChange("")
                                        onUpdateFilters(null, null)
                                    }
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Reset Filters",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = OnAccent
                                )
                            }
                        }
                    }
                } else if (isGrid) {
                    val rows = recipes.chunked(2)
                    itemsIndexed(
                        items = rows,
                        key = { idx, pair -> "row_${idx}_${pair.first().id}" }
                    ) { rowIdx, pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CuisineTokens.GridGap)
                        ) {
                            pair.forEachIndexed { colIdx, recipe ->
                                StaggeredEntrance(
                                    index = rowIdx * 2 + colIdx,
                                    onceKey = "recipes_grid_${recipe.id}",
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
                } else {
                    itemsIndexed(
                        items = recipes,
                        key = { _, r -> r.id }
                    ) { index, recipe ->
                        StaggeredEntrance(
                            index = index,
                            onceKey = "recipes_list_${recipe.id}"
                        ) {
                            MenuListRow(
                                recipe = recipe,
                                onClick = { onOpenRecipe(recipe.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Slide-up Filter Sheet on SheetSurface (#EFE6DA)
    if (showFilterSheet) {
        var tempMaxTime by remember { mutableStateOf(filters.maxCookTimeMinutes) }
        var tempDiff by remember { mutableStateOf(filters.difficulty) }

        CuisineModalSheet(
            visible = true,
            onDismiss = { showFilterSheet = false }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Filter Recipes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Prep Time",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        null to "Any",
                        20 to "20m or less",
                        35 to "35m or less",
                        45 to "45m or less"
                    ).forEach { (value, label) ->
                        val active = tempMaxTime == value
                        Box(
                            modifier = Modifier
                                .heightIn(min = CuisineTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                .background(if (active) AccentAmber else CardSurface)
                                .bouncyClickable(pressedScale = 0.95f) { tempMaxTime = value }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (active) OnAccent else TextPrimary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Difficulty",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        null to "Any",
                        "Easy" to "Easy",
                        "Medium" to "Medium",
                        "Hard" to "Hard"
                    ).forEach { (value, label) ->
                        val active = tempDiff == value
                        Box(
                            modifier = Modifier
                                .heightIn(min = CuisineTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                .background(if (active) AccentAmber else CardSurface)
                                .bouncyClickable(pressedScale = 0.95f) { tempDiff = value }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (active) OnAccent else TextPrimary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                            .background(CardSurface)
                            .bouncyClickable(pressedScale = 0.96f) {
                                tempMaxTime = null
                                tempDiff = null
                                onUpdateFilters(null, null)
                                showFilterSheet = false
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                            color = TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(2f)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                            .background(AccentAmber)
                            .bouncyClickable(pressedScale = 0.96f) {
                                onUpdateFilters(tempMaxTime, tempDiff)
                                showFilterSheet = false
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Apply Filters",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = OnAccent
                        )
                    }
                }
            }
        }
    }

    if (showDietarySheet) {
        var tempTags by remember(activeDietaryPreferences) { mutableStateOf(activeDietaryPreferences) }

        CuisineModalSheet(
            visible = true,
            onDismiss = { showDietarySheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Dietary Filters",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Halal, Vegetarian, Vegan, and Gluten-Free hide recipes not marked as suitable.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CuisineCatalogMeta.dietaryOptions.forEach { option ->
                        val active = option in tempTags
                        Box(
                            modifier = Modifier
                                .heightIn(min = CuisineTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                .background(if (active) AccentAmber else CardSurface)
                                .bouncyClickable(pressedScale = 0.95f) {
                                    tempTags = if (active) tempTags - option else tempTags + option
                                }
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (active) OnAccent else TextPrimary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                        .background(AccentAmber)
                        .bouncyClickable(pressedScale = 0.96f) {
                            onUpdateDietaryPreferences(tempTags)
                            showDietarySheet = false
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .testTag("recipes_save_dietary_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save Preferences",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnAccent
                    )
                }
            }
        }
    }
}
