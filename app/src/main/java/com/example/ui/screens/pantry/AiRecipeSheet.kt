package com.example.ui.screens.pantry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiRecipe
import com.example.data.ai.AiRecipeError
import com.example.data.ai.AiRecipeUiState
import com.example.ui.components.CuisineModalSheet
import com.example.ui.components.TypingIndicatorDots
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.SystemDanger
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AiRecipeSheet(
    state: AiRecipeUiState,
    onRetry: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    if (state is AiRecipeUiState.Idle) return

    CuisineModalSheet(
        visible = true,
        onDismiss = onDismiss
    ) {
        when (state) {
            is AiRecipeUiState.Loading -> AiRecipeLoadingContent(ingredients = state.ingredients)
            is AiRecipeUiState.Ready -> AiRecipeReadyContent(
                recipe = state.recipe,
                onGenerateAnother = {
                    val names = state.recipe.ingredients.map { it.name }
                    onRetry(names)
                },
                onClose = onDismiss
            )
            is AiRecipeUiState.Error -> AiRecipeErrorContent(
                error = state.error,
                onRetry = { onRetry(state.ingredients) },
                onClose = onDismiss
            )
            AiRecipeUiState.Idle -> Unit
        }
    }
}

@Composable
private fun AiRecipeLoadingContent(ingredients: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TypingIndicatorDots(color = AccentAmber)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Creating a custom recipe...",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Using ${ingredients.joinToString(", ")} with your dietary filters.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AiRecipeErrorContent(
    error: AiRecipeError,
    onRetry: () -> Unit,
    onClose: () -> Unit
) {
    val icon = when (error) {
        is AiRecipeError.Offline -> Icons.Outlined.WifiOff
        is AiRecipeError.DietaryConflict -> Icons.Outlined.WarningAmber
        else -> Icons.Outlined.Info
    }
    val title = when (error) {
        is AiRecipeError.Offline -> "You're offline"
        is AiRecipeError.Timeout -> "Request timed out"
        is AiRecipeError.QuotaExceeded -> "Chef AI is busy"
        is AiRecipeError.ServiceUnavailable -> "Temporarily unavailable"
        is AiRecipeError.InvalidResponse -> "Incomplete recipe"
        is AiRecipeError.DietaryConflict -> "Blocked by dietary filter"
        is AiRecipeError.Generic -> "Couldn't generate recipe"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    if (error is AiRecipeError.DietaryConflict) SystemDanger.copy(alpha = 0.14f)
                    else SheetSurface
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (error is AiRecipeError.DietaryConflict) SystemDanger else AccentAmber,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = error.userMessage,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = CuisineTokens.TouchTargetMin)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(CardSurface)
                    .bouncyClickable(pressedScale = 0.96f, onClick = onClose)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("ai_recipe_error_close"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Back",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = CuisineTokens.TouchTargetMin)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(AccentAmber)
                    .bouncyClickable(pressedScale = 0.96f, onClick = onRetry)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("ai_recipe_error_retry"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Try Again",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = OnAccent
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiRecipeReadyContent(
    recipe: AiRecipe,
    onGenerateAnother: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 540.dp)
            .verticalScroll(rememberScrollState())
            .testTag("ai_recipe_result")
    ) {
        // AI-generated badge
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                .background(AccentAmber.copy(alpha = 0.14f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_chef_hat_outlined),
                contentDescription = null,
                tint = AccentAmber,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "AI-generated",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = AccentAmber
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = recipe.title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 23.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = recipe.description,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
            color = TextSecondary
        )

        Spacer(Modifier.height(12.dp))

        // Allergen reminder banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                .background(SheetSurface)
                .padding(12.dp)
                .testTag("ai_recipe_allergen_reminder"),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = "Allergen reminder",
                tint = AccentAmber,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = "AI-generated suggestion — not verified. Always check every ingredient label for allergens and dietary needs before cooking.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = TextPrimary
            )
        }

        Spacer(Modifier.height(14.dp))

        // Meta row & tags
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetaChip(text = "${recipe.totalTimeMinutes} min", showClock = true)
            MetaChip(text = recipe.difficulty)
            recipe.dietaryTags.forEach { tag ->
                MetaChip(text = tag)
            }
        }

        Spacer(Modifier.height(14.dp))

        // Nutrition estimate strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                .background(CardSurface)
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NutritionCell("Calories", "${recipe.nutritionEstimate.calories}")
            NutritionCell("Protein", recipe.nutritionEstimate.protein)
            NutritionCell("Carbs", recipe.nutritionEstimate.carbs)
            NutritionCell("Fat", recipe.nutritionEstimate.fat)
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Ingredients",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                .background(CardSurface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            recipe.ingredients.forEachIndexed { idx, ing ->
                if (idx > 0) {
                    HorizontalDivider(thickness = 0.5.dp, color = SeparatorWarm)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (ing.optional) "${ing.name} (optional)" else ing.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = ing.quantity,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Steps",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            recipe.steps.forEach { step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                        .background(CardSurface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(AccentAmber),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${step.order}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = OnAccent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.instruction,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                            color = TextPrimary
                        )
                        if (step.minutes > 0) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${step.minutes} min",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = CuisineTokens.TouchTargetMin)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(CardSurface)
                    .bouncyClickable(pressedScale = 0.96f, onClick = onGenerateAnother)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("ai_recipe_regenerate_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Try Another",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = AccentAmber
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = CuisineTokens.TouchTargetMin)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(AccentAmber)
                    .bouncyClickable(pressedScale = 0.96f, onClick = onClose)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("ai_recipe_done_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = OnAccent
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MetaChip(
    text: String,
    showClock: Boolean = false
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
            .background(CardSurface)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (showClock) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            color = TextPrimary
        )
    }
}

@Composable
private fun NutritionCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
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
