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
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedCheckMark
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.softCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentText
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion

private data class DietaryOptionItem(
    val id: String,
    val subtitle: String,
    val isStrictFilter: Boolean
)

/**
 * Warm light Dietary Preferences picker (Step 4 of 5):
 * - Clearly explains that Halal, Vegetarian, Vegan, and Gluten-Free hide recipes not marked as suitable
 * - Zero default selections; skippable without saving defaults
 * - Respects rememberReduceMotion()
 */
@Composable
fun DietaryPreferencesScreen(
    savedPreferences: Set<String>,
    onContinue: (Set<String>) -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val strictOptions = remember {
        listOf(
            DietaryOptionItem("Halal", "Hides recipes not marked Halal", true),
            DietaryOptionItem("Vegetarian", "Hides recipes not marked Vegetarian", true),
            DietaryOptionItem("Vegan", "Hides recipes not marked Vegan", true),
            DietaryOptionItem("Gluten-Free", "Hides recipes not marked Gluten-Free", true)
        )
    }
    val nutritionOptions = remember {
        listOf(
            DietaryOptionItem("Low Carb", "Boosts Low Carb matches in Pantry", false),
            DietaryOptionItem("High Protein", "Boosts High Protein matches in Pantry", false)
        )
    }
    var selectedTags by remember(savedPreferences) { mutableStateOf(savedPreferences) }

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
            stepIndex = 3,
            onBack = onBack,
            onSkip = onSkip,
            skipTestTag = "dietary_skip_button"
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Dietary\npreferences",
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
            text = "Choose any needs below. You can update them anytime in Settings.",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                .background(SheetSurface)
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = AccentAmber,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Halal, Vegetarian, Vegan, and Gluten-Free are strict filters. Selecting them hides recipes not marked as suitable on Home, Recipes, and Pantry matches.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                color = TextPrimary
            )
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Strict filters",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
            }
            itemsIndexed(strictOptions, key = { _, item -> item.id }) { index, option ->
                DietaryOptionRow(
                    option = option,
                    isSelected = option.id in selectedTags,
                    reduceMotion = reduceMotion,
                    index = index,
                    onToggle = {
                        selectedTags = if (option.id in selectedTags) {
                            selectedTags - option.id
                        } else {
                            selectedTags + option.id
                        }
                    }
                )
            }
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Nutrition goals (ranking only)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
            }
            itemsIndexed(nutritionOptions, key = { _, item -> item.id }) { index, option ->
                DietaryOptionRow(
                    option = option,
                    isSelected = option.id in selectedTags,
                    reduceMotion = reduceMotion,
                    index = index + strictOptions.size,
                    onToggle = {
                        selectedTags = if (option.id in selectedTags) {
                            selectedTags - option.id
                        } else {
                            selectedTags + option.id
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        OnboardingPrimaryButton(
            text = if (selectedTags.isEmpty()) "Continue" else "Save (${selectedTags.size})",
            onClick = { onContinue(selectedTags) },
            testTag = "dietary_continue_button"
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Optional — always check food labels for allergies.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DietaryOptionRow(
    option: DietaryOptionItem,
    isSelected: Boolean,
    reduceMotion: Boolean,
    index: Int,
    onToggle: () -> Unit
) {
    val cardBg by animateColorAsState(
        targetValue = if (isSelected) SheetSurface else CardSurface,
        animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
        label = "dietary_bg_${option.id}"
    )
    StaggeredEntrance(
        index = index,
        onceKey = "onboarding_dietary_${option.id}"
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .softCard(
                    cornerRadius = CuisineTokens.RadiusCard,
                    fillColor = cardBg,
                    elevation = 2.dp
                )
                .bouncyClickable(pressedScale = 0.97f, onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("dietary_option_${option.id.lowercase().replace(" ", "_").replace("-", "_")}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.id,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (isSelected) AccentText else TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = option.subtitle,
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
