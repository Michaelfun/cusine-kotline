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
 * Warm light Favorite Cuisines picker (Step 3 of 5):
 * - Zero default selections on fresh installs
 * - Keeps selection local until Continue so Skip leaves no default choices
 * - Respects rememberReduceMotion()
 */
@Composable
fun FavoriteCuisinesScreen(
    savedCuisines: Set<String>,
    onContinue: (Set<String>) -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val cuisineOptions = remember {
        CuisineCatalogMeta.categories.filter { it.id != "All" }
    }
    var selectedCuisines by remember(savedCuisines) { mutableStateOf(savedCuisines) }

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
            stepIndex = 2,
            onBack = onBack,
            onSkip = onSkip,
            skipTestTag = "cuisines_skip_button"
        )

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Favorite\ncuisines",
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
            text = "Pick any cuisines you love. We use these to boost matching Pantry results.",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 23.sp
            ),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(cuisineOptions, key = { _, item -> item.id }) { index, cuisine ->
                val isSelected = cuisine.id in selectedCuisines
                val cardBg by animateColorAsState(
                    targetValue = if (isSelected) SheetSurface else CardSurface,
                    animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                    label = "cuisine_bg_${cuisine.id}"
                )
                val badgeBg by animateColorAsState(
                    targetValue = if (isSelected) AccentAmber.copy(alpha = 0.14f) else SheetSurface,
                    animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                    label = "cuisine_badge_${cuisine.id}"
                )

                StaggeredEntrance(
                    index = index,
                    onceKey = "onboarding_cuisine_${cuisine.id}"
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
                                selectedCuisines = if (isSelected) {
                                    selectedCuisines - cuisine.id
                                } else {
                                    selectedCuisines + cuisine.id
                                }
                            }
                            .padding(14.dp)
                            .testTag("cuisine_option_${cuisine.id.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = cuisine.emoji, fontSize = 22.sp)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cuisine.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (isSelected) AccentAmber else TextPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = cuisine.description,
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
            text = if (selectedCuisines.isEmpty()) "Continue" else "Save (${selectedCuisines.size})",
            onClick = { onContinue(selectedCuisines) },
            testTag = "cuisines_continue_button"
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Optional — pick as many as you like or skip.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}
