package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted

enum class MainTab(
    val routeKey: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    Home("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    Recipes("recipes", "Recipes", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    Pantry("pantry", "Pantry", Icons.Rounded.Kitchen, Icons.Outlined.Kitchen),
    AiChef("ai_chef", "Chef AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    Profile("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

/**
 * M3 Expressive Floating Toolbar dock with subtle frosted glass top edge,
 * tactile spring scaling, and shape-morphing active squircle-to-pill indicator.
 */
@Composable
fun CuisineBottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(22.dp, RoundedCornerShape(33.dp), ambientColor = Color.Black, spotColor = Color.Black)
                .clip(RoundedCornerShape(33.dp))
                .background(SmokedCard.copy(alpha = 0.94f))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(GlassHighlight, HairlineBorder)),
                    shape = RoundedCornerShape(33.dp)
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) Ember else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "dock_bg_${tab.routeKey}"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) PureWhite else StoneMuted,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "dock_tint_${tab.routeKey}"
                )
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.06f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "dock_scale_${tab.routeKey}"
                )
                val cornerRadius by animateDpAsState(
                    targetValue = if (isSelected) 18.dp else 25.dp,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "dock_corner_${tab.routeKey}"
                )
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(cornerRadius))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(Ember, EmberDeep))
                            } else {
                                Brush.linearGradient(listOf(bgColor, bgColor))
                            }
                        )
                        .bouncyClickable(pressedScale = 0.88f) { onSelectTab(tab) }
                        .testTag("nav_tab_${tab.routeKey}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                        contentDescription = tab.label,
                        tint = iconTint,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }
}
