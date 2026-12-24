package com.example.ui.screens.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.foundation.Image
import com.example.data.model.CookedHistoryItem
import com.example.data.model.Recipe
import com.example.data.model.UserProfile
import com.example.data.model.resolveRecipeImage
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.CompactRecipeListRow
import com.example.ui.components.RadialProgressGauge
import com.example.ui.components.bouncyClickable
import com.example.ui.components.obsidianCard
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberSoft
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    savedRecipes: List<Recipe>,
    cookedHistory: List<CookedHistoryItem>,
    onOpenSettings: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onShareProfile: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val xpProgress = remember(userProfile.xp, userProfile.xpTarget) {
        (userProfile.xp.toFloat() / userProfile.xpTarget.coerceAtLeast(1).toFloat()).coerceIn(0.08f, 1f)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BrandLogoMark(size = 38.dp)
                    Text("Profile", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp), color = PureWhite)
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("profile_settings_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .obsidianCard(cornerRadius = 14.dp, fillColor = SmokedCard),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Open settings",
                            tint = IvoryInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Glowing Avatar & Tags
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Ember, EmberDeep)))
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(GraphiteElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Chef avatar",
                            tint = IvoryInk,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = userProfile.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = userProfile.bio,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = StoneMuted
                )
                Spacer(Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    userProfile.dietaryPreferences.forEach { tag ->
                        ProfileTag(icon = Icons.Rounded.Eco, label = tag, isPrimary = true)
                    }
                    userProfile.favoriteCuisines.forEach { cuisine ->
                        ProfileTag(icon = Icons.Rounded.Public, label = cuisine, isPrimary = false)
                    }
                    ProfileTag(icon = Icons.Rounded.WorkspacePremium, label = userProfile.skillLevel, isPrimary = false)
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Ember, EmberDeep)))
                        .bouncyClickable(pressedScale = 0.94f, onClick = onShareProfile)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .testTag("profile_share_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                    Text("Share Profile", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                }
            }
        }

        // BBQ Pitmaster Dual Bento: Streak Radial Gauge + Kitchen Stats
        item {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .obsidianCard(cornerRadius = 24.dp, fillColor = SmokedCard)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Cooking Streak", style = MaterialTheme.typography.labelSmall, color = StoneMuted)
                    RadialProgressGauge(
                        progress = xpProgress,
                        centerLabel = "${userProfile.streakDays}d",
                        subLabel = "STREAK",
                        size = 86.dp,
                        strokeWidth = 8.dp
                    )
                    Text(
                        text = "${userProfile.xp} / ${userProfile.xpTarget} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ember
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .obsidianCard(cornerRadius = 24.dp, fillColor = SmokedCard)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StatLine("COOKED", "${userProfile.cookedCount}", Ember)
                    StatLine("SAVED", "${savedRecipes.size}", PureWhite)
                    StatLine("FOLLOWERS", userProfile.followersLabel, IvoryInk)
                }
            }
        }

        // M3 Expressive Segmented Switcher
        item {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .obsidianCard(cornerRadius = 50.dp, fillColor = SmokedCard)
                    .padding(4.dp)
            ) {
                listOf("Saved Recipes", "History").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    val bg by animateColorAsState(
                        targetValue = if (active) Ember else Color.Transparent,
                        animationSpec = spring(),
                        label = "profile_tab_bg_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(bg)
                            .bouncyClickable(pressedScale = 0.96f) { selectedTab = idx }
                            .testTag("profile_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (active) PureWhite else StoneMuted
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // List Body
        item {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "profile_list_content"
            ) { tab ->
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (tab == 0) {
                        if (savedRecipes.isEmpty()) {
                            EmptyListNotice("No saved recipes yet", "Tap the heart on any dish to save it offline.")
                        } else {
                            savedRecipes.forEach { recipe ->
                                CompactRecipeListRow(
                                    recipe = recipe,
                                    onClick = { onOpenRecipe(recipe.id) },
                                    onToggleSave = { onToggleSave(recipe.id) }
                                )
                            }
                        }
                    } else {
                        if (cookedHistory.isEmpty()) {
                            EmptyListNotice("No cooked history yet", "Mark a recipe cooked to earn XP and log your streak.")
                        } else {
                            cookedHistory.forEach { item ->
                                HistoryRow(
                                    item = item,
                                    onClick = { onOpenRecipe(item.recipeId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTag(icon: ImageVector, label: String, isPrimary: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isPrimary) EmberSoft else SmokedCard)
            .border(1.dp, if (isPrimary) Ember.copy(alpha = 0.35f) else HairlineBorder, RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (isPrimary) Ember else StoneMuted, modifier = Modifier.size(13.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = if (isPrimary) PureWhite else IvoryInk
        )
    }
}

@Composable
private fun StatLine(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = StoneMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}

@Composable
private fun HistoryRow(
    item: CookedHistoryItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianCard(cornerRadius = 20.dp, fillColor = SmokedCard)
            .bouncyClickable(pressedScale = 0.97f, onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = resolveRecipeImage(item.imageKey)),
            contentDescription = item.recipeTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(14.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.recipeTitle,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = StoneMuted, modifier = Modifier.size(13.dp))
                    Text("${item.cookTimeMinutes} min", style = MaterialTheme.typography.labelSmall, color = StoneMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Ember, modifier = Modifier.size(13.dp))
                    Text("${item.calories} kcal", style = MaterialTheme.typography.labelSmall, color = StoneMuted)
                }
            }
        }
    }
}

@Composable
private fun EmptyListNotice(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianCard(cornerRadius = 22.dp, fillColor = SmokedCard)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
        Spacer(Modifier.height(4.dp))
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = StoneMuted)
    }
}
