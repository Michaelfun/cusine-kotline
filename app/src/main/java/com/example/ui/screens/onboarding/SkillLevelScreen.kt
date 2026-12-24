package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CuisineCatalogMeta
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.obsidianCard
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberSoft
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted

@Composable
fun SkillLevelScreen(
    selectedLevel: String,
    onSelectLevel: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Refined minimal progress indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.weight(1f).height(3.5.dp).clip(RoundedCornerShape(50)).background(Ember))
            Box(Modifier.weight(1f).height(3.5.dp).clip(RoundedCornerShape(50)).background(Ember))
            Box(Modifier.weight(1f).height(3.5.dp).clip(RoundedCornerShape(50)).background(HairlineBorder))
        }

        Spacer(Modifier.height(42.dp))

        Text(
            text = "Your cooking\nexperience",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.7).sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = PureWhite,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "We'll calibrate recipes and Chef AI guidance to match your kitchen rhythm.",
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = StoneMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(CuisineCatalogMeta.skillLevels, key = { _, item -> item.id }) { index, option ->
                val isSelected = option.id == selectedLevel
                val cardBg by animateColorAsState(
                    targetValue = if (isSelected) GraphiteElevated else SmokedCard,
                    label = "skill_bg_${option.id}"
                )
                val iconBg by animateColorAsState(
                    targetValue = if (isSelected) Ember else GraphiteInset,
                    label = "skill_icon_bg_${option.id}"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) PureWhite else IvoryInk,
                    label = "skill_icon_tint_${option.id}"
                )
                val icon = when (option.id) {
                    "Beginner" -> Icons.Rounded.Restaurant
                    "Home Cook" -> Icons.Rounded.Home
                    "Advanced" -> Icons.Rounded.LocalFireDepartment
                    else -> Icons.Rounded.WorkspacePremium
                }

                StaggeredEntrance(index = index) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .obsidianCard(
                                cornerRadius = 22.dp,
                                fillColor = cardBg,
                                borderColor = if (isSelected) Ember else HairlineBorder,
                                borderWidth = if (isSelected) 1.dp else 0.75.dp
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        1.dp,
                                        Ember.copy(alpha = 0.65f),
                                        RoundedCornerShape(22.dp)
                                    )
                                } else Modifier
                            )
                            .bouncyClickable(pressedScale = 0.97f) { onSelectLevel(option.id) }
                            .padding(16.dp)
                            .testTag("skill_option_${option.id.lowercase().replace(" ", "_")}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(iconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = PureWhite
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = option.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = StoneMuted
                            )
                        }
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn() + scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = Ember,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(Ember, EmberDeep)))
                .bouncyClickable(pressedScale = 0.97f, onClick = onContinue)
                .testTag("skill_continue_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Continue",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = PureWhite
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Personalized offline recipes & Chef AI matching.",
            style = MaterialTheme.typography.labelSmall,
            color = StoneMuted,
            textAlign = TextAlign.Center
        )
    }
}
