package com.example.ui.screens.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CookedHistoryItem
import com.example.data.model.Recipe
import com.example.data.model.UserProfile
import com.example.data.model.resolveRecipeImage
import com.example.ui.components.LocalSharedPhotoCoordinator
import com.example.ui.components.MenuListRow
import com.example.ui.components.SoftFadeImage
import com.example.ui.components.bouncyClickable
import com.example.ui.components.sharedRecipePhoto
import com.example.ui.components.softCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.ShadowSoftAmbient
import com.example.ui.theme.ShadowSoftSpot
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Warm light Profile screen on #F5EDE4:
 * - Clean header with large title and soft Settings button
 * - Uncluttered avatar, name, bio & Share Profile pill
 * - Single calm summary card showing 3 key numbers (Cooked, Saved, Streak)
 * - Segmented switcher for Saved & History using calm round-photo rows
 * - Generous bottom clearance above the curved notch navigation bar
 */
@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    savedRecipes: List<Recipe>,
    cookedHistory: List<CookedHistoryItem>,
    pantryCount: Int,
    onOpenSettings: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onBrowseRecipes: () -> Unit,
    onToggleSave: (String) -> Unit,
    onShareProfile: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val reduceMotion = rememberReduceMotion()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 148.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CuisineTokens.ScreenMargin, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                    color = TextPrimary
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("profile_settings_button")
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
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Open settings",
                            tint = TextPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }

        // Calm Avatar & Identity
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CuisineTokens.ScreenMargin, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .softCard(
                            cornerRadius = 44.dp,
                            fillColor = CardSurface,
                            elevation = 3.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Chef avatar",
                        tint = AccentAmber,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = userProfile.name.ifBlank { "Guest Chef" },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                if (userProfile.bio.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = userProfile.bio,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .heightIn(min = CuisineTokens.TouchTargetMin)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                        .background(AccentAmber)
                        .bouncyClickable(pressedScale = 0.96f, onClick = onShareProfile)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .testTag("profile_share_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        tint = OnAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Share Profile",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnAccent
                    )
                }
            }
        }

        // Summary showing 3 calm key numbers
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CuisineTokens.ScreenMargin)
                    .softCard(
                        cornerRadius = CuisineTokens.RadiusCard,
                        fillColor = CardSurface,
                        elevation = CuisineTokens.ShadowCard
                    )
                    .padding(vertical = 20.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SummaryNumber(
                    value = "${cookedHistory.size}",
                    label = "Cooked",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(0.5.dp)
                        .height(34.dp)
                        .background(SeparatorWarm)
                )
                SummaryNumber(
                    value = "${savedRecipes.size}",
                    label = "Saved",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(0.5.dp)
                        .height(34.dp)
                        .background(SeparatorWarm)
                )
                SummaryNumber(
                    value = "$pantryCount",
                    label = "In Pantry",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Segmented Switcher
        item {
            Spacer(Modifier.height(CuisineTokens.SectionGap))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CuisineTokens.ScreenMargin)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(CardSurface)
                    .padding(4.dp)
            ) {
                listOf("Saved", "History").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    val bg by animateColorAsState(
                        targetValue = if (active) AccentAmber else Color.Transparent,
                        animationSpec = if (reduceMotion) tween(0) else CuisineTokens.softSpring(),
                        label = "profile_tab_bg_$idx"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (active) OnAccent else TextSecondary,
                        animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                        label = "profile_tab_fg_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = CuisineTokens.TouchTargetMin)
                            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                            .background(bg)
                            .bouncyClickable(pressedScale = 0.96f) { selectedTab = idx }
                            .testTag("profile_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = fg
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // List Content
        item {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs)) togetherWith
                        fadeOut(tween(if (reduceMotion) 0 else 140))
                },
                label = "profile_list_content"
            ) { tab ->
                Column(
                    modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (tab == 0) {
                        if (savedRecipes.isEmpty()) {
                            EmptyListNotice(
                                title = "No saved recipes yet",
                                subtitle = "Tap the heart on any dish to keep it close for later.",
                                actionLabel = "Browse Recipes",
                                onAction = onBrowseRecipes
                            )
                        } else {
                            savedRecipes.forEach { recipe ->
                                MenuListRow(
                                    recipe = recipe,
                                    onClick = { onOpenRecipe(recipe.id) }
                                )
                            }
                        }
                    } else {
                        if (cookedHistory.isEmpty()) {
                            EmptyListNotice(
                                title = "Your cooking diary is empty",
                                subtitle = "Cook a dish and tap Mark Cooked to log it here.",
                                actionLabel = "Browse Recipes",
                                onAction = onBrowseRecipes
                            )
                        } else {
                            cookedHistory.forEach { item ->
                                DiaryHistoryRow(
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
private fun SummaryNumber(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = TextSecondary
        )
    }
}

@Composable
private fun DiaryHistoryRow(
    item: CookedHistoryItem,
    onClick: () -> Unit
) {
    val coordinator = LocalSharedPhotoCoordinator.current
    val dateText = remember(item.cookedAtMillis) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(item.cookedAtMillis))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .softCard(
                cornerRadius = CuisineTokens.RadiusCard,
                fillColor = CardSurface,
                elevation = CuisineTokens.ShadowCard
            )
            .bouncyClickable(pressedScale = 0.98f) {
                coordinator.markSource(item.recipeId, "history_${item.id}")
                onClick()
            }
            .padding(CuisineTokens.CardPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .sharedRecipePhoto(item.recipeId, "history_${item.id}")
                .shadow(
                    elevation = 2.dp,
                    shape = CircleShape,
                    ambientColor = ShadowSoftAmbient,
                    spotColor = ShadowSoftSpot
                )
                .clip(CircleShape)
        ) {
            SoftFadeImage(
                resId = resolveRecipeImage(item.imageKey),
                contentDescription = item.recipeTitle,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.recipeTitle,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Cooked $dateText",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyListNotice(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .softCard(
                cornerRadius = CuisineTokens.RadiusCard,
                fillColor = CardSurface,
                elevation = CuisineTokens.ShadowCard
            )
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .heightIn(min = CuisineTokens.TouchTargetMin)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(AccentAmber)
                    .bouncyClickable(pressedScale = 0.96f, onClick = onAction)
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = OnAccent
                )
            }
        }
    }
}
