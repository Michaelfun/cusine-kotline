package com.example.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.Recipe
import com.example.data.model.UserProfile
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.CompactRecipeListRow
import com.example.ui.components.GridRecipeCard
import com.example.ui.components.HorizontalRecipeCard
import com.example.ui.components.ModernIcons
import com.example.ui.components.RadialProgressGauge
import com.example.ui.components.ShowcaseRecipeCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.obsidianCard
import com.example.ui.components.obsidianInput
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberSoft
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.MintLive
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted
import java.util.Calendar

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
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> Triple("Good Morning", "Morning cravings", Icons.Rounded.WbSunny)
            hour < 17 -> Triple("Good Afternoon", "Afternoon table", Icons.Rounded.WbTwilight)
            else -> Triple("Good Evening", "Tonight's menu", Icons.Rounded.NightsStay)
        }
    }

    val heroFeatured = remember(recipes) {
        recipes.firstOrNull { it.id == "ugali-choma" }
            ?: recipes.firstOrNull { it.isFeatured }
            ?: recipes.firstOrNull()
    }
    val under20 = remember(recipes) { recipes.filter { it.cookTimeMinutes <= 20 } }
    val africanPicks = remember(recipes) { recipes.filter { it.cuisine.equals("African", ignoreCase = true) } }
    val trending = remember(recipes) { recipes.filter { it.isTrending } }
    val recommended = remember(recipes) { recipes.filter { it.isFeatured && it.id != heroFeatured?.id } }
    val popularGrid = remember(recipes, selectedCategory) {
        val byCat = if (selectedCategory == "All") recipes
        else recipes.filter { it.cuisine.equals(selectedCategory, ignoreCase = true) }
        (if (byCat.size >= 2) byCat else recipes).take(4)
    }

    val displayName = remember(userProfile.name) {
        val first = userProfile.name.trim().substringBefore(" ")
        if (first.isNotBlank()) first else "Chef"
    }

    val xpProgress = remember(userProfile.xp, userProfile.xpTarget) {
        (userProfile.xp.toFloat() / userProfile.xpTarget.coerceAtLeast(1).toFloat()).coerceIn(0.12f, 1f)
    }

    val infinite = rememberInfiniteTransition(label = "home_flame")
    val flameScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_scale"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Editorial Top Bar
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BrandLogoMark(size = 42.dp)
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = greeting.third,
                                    contentDescription = null,
                                    tint = Ember,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = greeting.first.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.1.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = StoneMuted
                                )
                            }
                            Text(
                                text = "Hello, $displayName",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                                color = PureWhite
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .obsidianCard(cornerRadius = 24.dp, fillColor = SmokedCard)
                                .bouncyClickable(pressedScale = 0.92f, onClick = onOpenPantry)
                                .testTag("home_search_icon"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Open pantry search",
                                tint = IvoryInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GraphiteElevated)
                                .border(1.dp, Ember.copy(alpha = 0.55f), CircleShape)
                                .bouncyClickable(pressedScale = 0.92f, onClick = onOpenProfile)
                                .testTag("home_profile_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Open chef profile",
                                tint = Ember,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Fridge Search Inset Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .obsidianInput(cornerRadius = 50.dp, fillColor = SmokedCard, borderColor = HairlineBorder)
                        .bouncyClickable(pressedScale = 0.98f, onClick = onOpenPantry)
                        .padding(start = 18.dp, end = 6.dp)
                        .testTag("home_fridge_cta"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = StoneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "What's in your fridge tonight?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StoneMuted,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Ember, EmberDeep))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowForward,
                            contentDescription = "Search pantry",
                            tint = PureWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Sleek Capsule Cuisine Pills (Sushimi-style)
        item {
            Column {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    items(CuisineCatalogMeta.categories, key = { it.id }) { cat ->
                        val isActive = cat.id.equals(selectedCategory, ignoreCase = true)
                        val bg by animateColorAsState(
                            targetValue = if (isActive) Ember else SmokedCard,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "cat_bg_${cat.id}"
                        )
                        val borderCol by animateColorAsState(
                            targetValue = if (isActive) Ember else HairlineBorder,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "cat_border_${cat.id}"
                        )
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(bg)
                                .border(1.dp, borderCol, RoundedCornerShape(50))
                                .bouncyClickable(pressedScale = 0.94f) { onSelectCategory(cat.id) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("home_cuisine_chip_${cat.id.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = ModernIcons.forCuisine(cat.id),
                                contentDescription = null,
                                tint = if (isActive) PureWhite else StoneMuted,
                                modifier = Modifier.size(16.dp)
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
        }

        // Sushimi-Inspired Hero Showcase Dish
        if (heroFeatured != null) {
            item {
                StaggeredEntrance(index = 0, modifier = Modifier.padding(horizontal = 20.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = greeting.second,
                            actionText = "See all",
                            onAction = { onSeeAllCategory("All") }
                        )
                        ShowcaseRecipeCard(
                            recipe = heroFeatured,
                            onClick = { onOpenRecipe(heroFeatured.id) },
                            onToggleSave = { onToggleSave(heroFeatured.id) }
                        )
                    }
                }
            }
        }

        // BBQ Pitmaster-Inspired Dual Bento: Streak Radial Gauge + Kitchen Status Card
        item {
            StaggeredEntrance(index = 1, modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1.25f)
                            .obsidianCard(cornerRadius = 24.dp, fillColor = SmokedCard)
                            .bouncyClickable(pressedScale = 0.97f, onClick = onOpenProfile)
                            .padding(14.dp)
                            .testTag("home_streak_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadialProgressGauge(
                            progress = xpProgress,
                            centerLabel = "${userProfile.streakDays}d",
                            subLabel = "STREAK",
                            size = 72.dp,
                            strokeWidth = 7.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Sous Chef",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite
                            )
                            Text(
                                text = "${userProfile.xp} / ${userProfile.xpTarget} XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = Ember
                            )
                            Text(
                                text = "${userProfile.cookedCount} cooked",
                                style = MaterialTheme.typography.labelSmall,
                                color = StoneMuted
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .obsidianCard(cornerRadius = 24.dp, fillColor = SmokedCard)
                            .bouncyClickable(pressedScale = 0.97f, onClick = onOpenPantry)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmberSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Ember,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .graphicsLayer {
                                            scaleX = flameScale
                                            scaleY = flameScale
                                        }
                                )
                            }
                            Text(
                                text = "Level",
                                style = MaterialTheme.typography.labelSmall,
                                color = StoneMuted
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = userProfile.skillLevel,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            maxLines = 1
                        )
                        Text(
                            text = "Tailored picks",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneMuted
                        )
                    }
                }
            }
        }

        // 2-Column Popular Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    title = if (selectedCategory == "All") "Popular Dishes" else "$selectedCategory Picks",
                    actionText = "View all",
                    onAction = { onSeeAllCategory(selectedCategory) }
                )
                Spacer(Modifier.height(12.dp))
                val rows = popularGrid.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEachIndexed { rowIdx, pair ->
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
                }
            }
        }

        // Under 20 Min
        if (under20.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(
                        title = "Under 20 Min",
                        leadingIcon = Icons.Rounded.Bolt,
                        iconTint = MintLive,
                        actionText = "See all",
                        onAction = { onSeeAllCategory("All") },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(under20, key = { _, r -> "u20_${r.id}" }) { index, recipe ->
                            StaggeredEntrance(index = index) {
                                HorizontalRecipeCard(
                                    recipe = recipe,
                                    onClick = { onOpenRecipe(recipe.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // African Picks
        if (africanPicks.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(
                        title = "African Classics",
                        leadingIcon = Icons.Rounded.Public,
                        iconTint = Ember,
                        actionText = "See all",
                        onAction = { onSeeAllCategory("African") },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(africanPicks, key = { _, r -> "af_${r.id}" }) { index, recipe ->
                            StaggeredEntrance(index = index) {
                                HorizontalRecipeCard(
                                    recipe = recipe,
                                    onClick = { onOpenRecipe(recipe.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Trending Today
        if (trending.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(
                        title = "Trending Now",
                        leadingIcon = Icons.Rounded.LocalFireDepartment,
                        iconTint = GoldAmber,
                        actionText = "See all",
                        onAction = { onSeeAllCategory("All") },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(trending, key = { _, r -> "tr_${r.id}" }) { index, recipe ->
                            StaggeredEntrance(index = index) {
                                HorizontalRecipeCard(
                                    recipe = recipe,
                                    onClick = { onOpenRecipe(recipe.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // BBQ Pitmaster-Inspired Recommended List Rows
        if (recommended.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "Chef Recommendations",
                        actionText = "See all",
                        onAction = { onSeeAllCategory("All") }
                    )
                    recommended.forEachIndexed { index, recipe ->
                        StaggeredEntrance(index = index) {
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

@Composable
private fun SectionHeader(
    title: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    iconTint: Color = Ember
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite
            )
        }
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .bouncyClickable(onClick = onAction)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = Ember
            )
        }
    }
}
