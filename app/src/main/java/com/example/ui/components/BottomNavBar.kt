package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SeparatorHairline
import com.example.ui.theme.SurfaceBarTranslucent
import com.example.ui.theme.rememberReduceMotion

enum class MainTab(
    val routeKey: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    Home("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    Recipes("recipes", "Menu", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    Pantry("pantry", "Pantry", Icons.Rounded.Kitchen, Icons.Outlined.Kitchen),
    AiChef("ai_chef", "Chef", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    Profile("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

/**
 * Calm Apple-style translucent bottom tab bar with whisper-thin hairline top divider,
 * clean line icons, >= 48dp touch targets, and 13sp readable labels.
 */
@Composable
fun CuisineBottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceBarTranslucent)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = SeparatorHairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                val tint by animateColorAsState(
                    targetValue = if (isSelected) AccentTerracotta else InkSecondary,
                    animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                    label = "tab_tint_${tab.routeKey}"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp) // >= 48dp touch target
                        .bouncyClickable(pressedScale = 0.94f) { onSelectTab(tab) }
                        .testTag("nav_tab_${tab.routeKey}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
