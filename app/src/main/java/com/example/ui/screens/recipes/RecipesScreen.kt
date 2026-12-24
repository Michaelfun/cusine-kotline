package com.example.ui.screens.recipes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.Recipe
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.CompactRecipeListRow
import com.example.ui.components.GridRecipeCard
import com.example.ui.components.ModernIcons
import com.example.ui.components.ShowcaseRecipeCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.obsidianCard
import com.example.ui.components.obsidianInput
import com.example.ui.state.RecipeFilters
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberSoft
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    recipes: List<Recipe>,
    filters: RecipeFilters,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onUpdateFilters: (Int?, String?) -> Unit,
    onToggleLayout: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onToggleSave: (String) -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }

    val activeMeta = remember(filters.selectedCategory) {
        CuisineCatalogMeta.categories.find { it.id == filters.selectedCategory }
            ?: CuisineCatalogMeta.categories.first()
    }
    val hasActiveFilters = filters.maxCookTimeMinutes != null || filters.difficulty != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianBg)
                .padding(top = 12.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BrandLogoMark(size = 38.dp)
                    Column {
                        Text(
                            text = "Explore",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                            color = PureWhite
                        )
                        Text(
                            text = "${recipes.size} curated dishes",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneMuted
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onToggleLayout,
                        modifier = Modifier.testTag("recipes_layout_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .obsidianCard(cornerRadius = 14.dp, fillColor = SmokedCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (filters.isGridLayout) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                                contentDescription = "Switch card layout",
                                tint = IvoryInk,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier.testTag("recipes_filter_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .obsidianCard(
                                    cornerRadius = 14.dp,
                                    fillColor = if (hasActiveFilters) Ember else SmokedCard,
                                    borderColor = if (hasActiveFilters) Ember else HairlineBorder
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Filter recipes",
                                tint = if (hasActiveFilters) PureWhite else IvoryInk,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Inset Dark Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(50.dp)
                    .obsidianInput(cornerRadius = 50.dp, fillColor = SmokedCard)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = StoneMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (filters.searchQuery.isEmpty()) {
                        Text(
                            text = "Search recipes, cuisines, ingredients...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StoneMuted
                        )
                    }
                    BasicTextField(
                        value = filters.searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = PureWhite),
                        cursorBrush = SolidColor(Ember),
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
                            tint = StoneMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Category Capsule Pills with Vector Icons
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CuisineCatalogMeta.categories, key = { it.id }) { cat ->
                    val isActive = cat.id == filters.selectedCategory
                    val bg by animateColorAsState(
                        targetValue = if (isActive) Ember else SmokedCard,
                        animationSpec = spring(),
                        label = "pill_bg_${cat.id}"
                    )
                    val borderCol by animateColorAsState(
                        targetValue = if (isActive) Ember else HairlineBorder,
                        animationSpec = spring(),
                        label = "pill_border_${cat.id}"
                    )
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(bg)
                            .border(1.dp, borderCol, RoundedCornerShape(50))
                            .bouncyClickable(pressedScale = 0.94f) { onSelectCategory(cat.id) }
                            .padding(horizontal = 15.dp, vertical = 10.dp)
                            .testTag("recipes_cat_pill_${cat.id.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = ModernIcons.forCuisine(cat.id),
                            contentDescription = null,
                            tint = if (isActive) PureWhite else StoneMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (isActive) PureWhite else IvoryInk.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Content List / Grid
        AnimatedContent(
            targetState = filters.isGridLayout,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "explore_layout_switch",
            modifier = Modifier.weight(1f)
        ) { isGrid ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmberSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ModernIcons.forCuisine(activeMeta.id),
                                contentDescription = null,
                                tint = Ember,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (activeMeta.id == "All") "All Cuisines" else "${activeMeta.label} Cuisine",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            Text(
                                text = activeMeta.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = StoneMuted
                            )
                        }
                    }
                }

                if (recipes.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .obsidianCard(cornerRadius = 26.dp, fillColor = SmokedCard)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(EmberSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestaurantMenu,
                                    contentDescription = null,
                                    tint = Ember,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "No recipes match those filters",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Clear your search or try another cuisine.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StoneMuted
                            )
                            Spacer(Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Ember)
                                    .bouncyClickable {
                                        onSelectCategory("All")
                                        onSearchChange("")
                                        onUpdateFilters(null, null)
                                    }
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Reset Filters", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                            }
                        }
                    }
                } else if (isGrid) {
                    val rows = recipes.chunked(2)
                    itemsIndexed(rows) { rowIdx, pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEachIndexed { colIdx, recipe ->
                                StaggeredEntrance(
                                    index = rowIdx * 2 + colIdx,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    GridRecipeCard(
                                        recipe = recipe,
                                        onClick = { onOpenRecipe(recipe.id) },
                                        onToggleSave = { onToggleSave(recipe.id) }
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    itemsIndexed(recipes, key = { _, r -> r.id }) { index, recipe ->
                        StaggeredEntrance(index = index) {
                            if (index == 0) {
                                ShowcaseRecipeCard(
                                    recipe = recipe,
                                    onClick = { onOpenRecipe(recipe.id) },
                                    onToggleSave = { onToggleSave(recipe.id) }
                                )
                            } else {
                                CompactRecipeListRow(
                                    recipe = recipe,
                                    onClick = { onOpenRecipe(recipe.id) },
                                    onToggleSave = { onToggleSave(recipe.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        var tempMaxTime by remember { mutableStateOf(filters.maxCookTimeMinutes) }
        var tempDiff by remember { mutableStateOf(filters.difficulty) }

        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = SmokedCard,
            contentColor = IvoryInk,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text("Filter Recipes", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                Spacer(Modifier.height(20.dp))

                Text("Max Cook Time", style = MaterialTheme.typography.titleSmall, color = StoneMuted)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to "Any", 20 to "<= 20m", 35 to "<= 35m", 45 to "<= 45m").forEach { (value, label) ->
                        val active = tempMaxTime == value
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) Ember else GraphiteInset)
                                .border(1.dp, if (active) Ember else HairlineBorder, RoundedCornerShape(50))
                                .bouncyClickable { tempMaxTime = value }
                                .padding(horizontal = 15.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) PureWhite else IvoryInk
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text("Difficulty", style = MaterialTheme.typography.titleSmall, color = StoneMuted)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to "Any", "Easy" to "Easy", "Medium" to "Medium", "Hard" to "Hard").forEach { (value, label) ->
                        val active = tempDiff == value
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) Ember else GraphiteInset)
                                .border(1.dp, if (active) Ember else HairlineBorder, RoundedCornerShape(50))
                                .bouncyClickable { tempDiff = value }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) PureWhite else IvoryInk
                            )
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .background(GraphiteInset)
                            .border(1.dp, HairlineBorder, RoundedCornerShape(50))
                            .bouncyClickable {
                                tempMaxTime = null
                                tempDiff = null
                                onUpdateFilters(null, null)
                                showFilterSheet = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Clear", style = MaterialTheme.typography.titleSmall, color = IvoryInk)
                    }
                    Box(
                        modifier = Modifier
                            .weight(2f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Ember)
                            .bouncyClickable {
                                onUpdateFilters(tempMaxTime, tempDiff)
                                showFilterSheet = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Apply Filters", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
