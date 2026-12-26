package com.example.ui.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CuisineCatalogMeta
import com.example.ui.components.AnimatedCheckMark
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.softCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion

/**
 * Warm light Skill Level picker (Step 2 of 5):
 * - Keeps selection local until Continue is tapped so Skip leaves no default selection
 * - Soft-elevated option cards with AnimatedCheckMark selection feedback
 * - Respects rememberReduceMotion()
 */
@Composable
fun SkillLevelScreen(
    selectedLevel: String,
    onContinue: (String) -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    var draftLevel by rememberSaveable(selectedLevel) { mutableStateOf(selectedLevel) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnboardingTopBar(
            stepIndex = 1,
            onBack = onBack,
            onSkip = onSkip,
            skipTestTag = "skill_skip_button"
        )

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Your cooking\nexperience",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.6).sp,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "We'll tailor recipes and Chef AI tips to match your comfort in the kitchen.",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 23.sp
            ),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(CuisineCatalogMeta.skillLevels, key = { _, item -> item.id }) { index, option ->
                val isSelected = option.id == draftLevel
                val cardBg by animateColorAsState(
                    targetValue = if (isSelected) SheetSurface else CardSurface,
                    animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                    label = "skill_bg_${option.id}"
                )
                val iconBg by animateColorAsState(
                    targetValue = if (isSelected) AccentAmber else SheetSurface,
                    animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                    label = "skill_icon_bg_${option.id}"
                )
                val iconTint = if (isSelected) OnAccent else TextPrimary
                val icon = when (option.id) {
                    "Beginner" -> Icons.Outlined.Restaurant
                    "Home Cook" -> Icons.Outlined.Home
                    "Advanced" -> Icons.Outlined.LocalFireDepartment
                    else -> Icons.Outlined.WorkspacePremium
                }

                StaggeredEntrance(
                    index = index,
                    onceKey = "skill_${option.id}"
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .softCard(
                                cornerRadius = CuisineTokens.RadiusCard,
                                fillColor = cardBg,
                                elevation = 2.dp
                            )
                            .bouncyClickable(pressedScale = 0.97f) {
                                draftLevel = if (draftLevel == option.id) "" else option.id
                            }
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
                                color = if (isSelected) AccentAmber else TextPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = option.description,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = TextSecondary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        AnimatedCheckMark(
                            checked = isSelected,
                            checkedColor = AccentAmber,
                            checkTint = OnAccent,
                            uncheckedBorderColor = SeparatorWarm
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        OnboardingPrimaryButton(
            text = "Continue",
            onClick = { onContinue(draftLevel) },
            testTag = "skill_continue_button"
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "You can change this anytime in Settings.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}
