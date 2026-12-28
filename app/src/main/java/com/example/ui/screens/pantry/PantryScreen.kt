package com.example.ui.screens.pantry

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiRecipeUiState
import com.example.data.matching.PantryQuickAdd
import com.example.data.matching.RecipeMatcher
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.Recipe
import com.example.ui.components.CuisineModalSheet
import com.example.ui.components.MenuListRow
import com.example.ui.components.ModernIcons
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyClickable
import com.example.ui.components.softCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentText
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion

/**
 * Warm light Pantry screen on #F5EDE4:
 * - Clean header with soft back control and Clear action
 * - Inset ingredient entry field on #EFE6DA
 * - Active ingredient chips in terracotta accent (#C2461F with white content)
 * - Minimal Quick Add category pills & clean 3-column ingredient tiles
 * - Primary CTA elevated cleanly above the curved notch bottom bar
 * - Slide-up matched recipes sheet using MenuListRow & CuisineModalSheet
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantryScreen(
    ingredients: List<String>,
    customIngredients: List<String>,
    matchedRecipes: List<Recipe>,
    aiRecipeState: AiRecipeUiState,
    onAddIngredient: (String) -> Unit,
    onRemoveIngredient: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onGenerateAiRecipe: (List<String>) -> Unit,
    onDismissAiRecipe: () -> Unit,
    onAskAiWithPantry: (String) -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var activeCat by remember { mutableStateOf("all") }
    var showResultsSheet by remember { mutableStateOf(false) }
    val reduceMotion = rememberReduceMotion()

    val quickAddItems = remember(activeCat, customIngredients) {
        PantryQuickAdd.buildQuickAddItems(
            customItems = customIngredients,
            activeCategory = activeCat
        )
    }

    fun submitInput() {
        if (inputText.isNotBlank()) {
            onAddIngredient(inputText.trim())
            inputText = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Calm Header & Entry Input
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppBackground)
                    .padding(horizontal = CuisineTokens.ScreenMargin, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("pantry_back_button")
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
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Go back",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = "Pantry",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    if (ingredients.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = CuisineTokens.TouchTargetMin)
                                .bouncyClickable(pressedScale = 0.94f, onClick = onClearAll)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = AccentText
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                        .background(SheetSurface)
                        .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Add an ingredient...",
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                color = TextSecondary
                            )
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                color = TextPrimary
                            ),
                            cursorBrush = SolidColor(AccentAmber),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { submitInput() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pantry_ingredient_input")
                        )
                    }
                    IconButton(
                        onClick = { submitInput() },
                        modifier = Modifier.testTag("pantry_add_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (inputText.isNotBlank()) AccentAmber else CardSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add ingredient",
                                tint = if (inputText.isNotBlank()) OnAccent else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 12.dp, bottom = 216.dp),
                verticalArrangement = Arrangement.spacedBy(CuisineTokens.SectionGap)
            ) {
                // Active ingredients section
                item {
                    Column(modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "My pantry",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                                if (ingredients.isNotEmpty()) {
                                    Text(
                                        text = "${ingredients.size} item${if (ingredients.size == 1) "" else "s"}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = TextSecondary
                                    )
                                }
                            }
                            AnimatedVisibility(
                                visible = ingredients.isNotEmpty(),
                                enter = if (reduceMotion) fadeIn(tween(140)) else fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
                                exit = if (reduceMotion) fadeOut(tween(120)) else fadeOut(tween(140)) + scaleOut(targetScale = 0.9f)
                            ) {
                                Text(
                                    text = if (matchedRecipes.isEmpty()) {
                                        "No strong matches"
                                    } else {
                                        "${matchedRecipes.size} match${if (matchedRecipes.size == 1) "" else "es"}"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = if (matchedRecipes.isEmpty()) TextSecondary else AccentText
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        if (ingredients.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .softCard(
                                        cornerRadius = CuisineTokens.RadiusCard,
                                        fillColor = CardSurface,
                                        elevation = CuisineTokens.ShadowCard
                                    )
                                    .padding(horizontal = 20.dp, vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Your pantry is empty. Add what you have above or tap any ingredient below to find matching recipes.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ingredients.forEach { ing ->
                                    Row(
                                        modifier = Modifier
                                            .heightIn(min = CuisineTokens.TouchTargetMin)
                                            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                            .background(AccentAmber)
                                            .bouncyClickable(pressedScale = 0.94f) { onRemoveIngredient(ing) }
                                            .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp)
                                            .testTag("pantry_chip_${ing.lowercase()}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = ing,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = OnAccent
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove $ing",
                                            tint = OnAccent.copy(alpha = 0.85f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Add category pills
                item {
                    Column {
                        Text(
                            text = "Quick Add",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin)
                        )
                        Spacer(Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = CuisineTokens.ScreenMargin),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(CuisineCatalogMeta.pantryCategories, key = { it.first }) { (id, label) ->
                                val active = activeCat == id
                                val bg by animateColorAsState(
                                    targetValue = if (active) AccentAmber else CardSurface,
                                    animationSpec = if (reduceMotion) tween(0) else CuisineTokens.softSpring(),
                                    label = "pantry_cat_bg_$id"
                                )
                                val fg by animateColorAsState(
                                    targetValue = if (active) OnAccent else TextPrimary,
                                    animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                                    label = "pantry_cat_fg_$id"
                                )
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = CuisineTokens.TouchTargetMin)
                                        .softCard(
                                            cornerRadius = CuisineTokens.RadiusPill,
                                            fillColor = bg,
                                            elevation = if (active) 0.dp else 2.dp
                                        )
                                        .bouncyClickable(pressedScale = 0.95f) { activeCat = id }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    }
                }

                // Calm 3-column Quick Add Grid
                item {
                    if (quickAddItems.isEmpty() && activeCat == PantryQuickAdd.YOURS_CATEGORY_ID) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = CuisineTokens.ScreenMargin)
                                .softCard(
                                    cornerRadius = CuisineTokens.RadiusCard,
                                    fillColor = CardSurface,
                                    elevation = CuisineTokens.ShadowCard
                                )
                                .padding(horizontal = 20.dp, vertical = 20.dp)
                                .testTag("pantry_yours_empty"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Ingredients you add above will stay here under Yours for quick reuse.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        val rows = quickAddItems.chunked(3)
                        Column(
                            modifier = Modifier.padding(horizontal = CuisineTokens.ScreenMargin),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rows.forEachIndexed { rowIdx, triple ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    triple.forEachIndexed { colIdx, sug ->
                                        val sugNorm = RecipeMatcher.normalizeIngredient(sug.label)
                                        val matchedChip = ingredients.firstOrNull {
                                            RecipeMatcher.normalizeIngredient(it) == sugNorm
                                        }
                                        val isAdded = matchedChip != null
                                        val tileBg by animateColorAsState(
                                            targetValue = if (isAdded) AccentAmber else CardSurface,
                                            animationSpec = if (reduceMotion) tween(0) else CuisineTokens.softSpring(),
                                            label = "sug_bg_${sug.key}"
                                        )
                                        val tileFg = if (isAdded) OnAccent else TextPrimary
                                        StaggeredEntrance(
                                            index = rowIdx * 3 + colIdx,
                                            onceKey = "pantry_tile_${activeCat}_${sug.key}",
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 92.dp)
                                                    .softCard(
                                                        cornerRadius = CuisineTokens.RadiusInner,
                                                        fillColor = tileBg,
                                                        elevation = if (isAdded) 0.dp else 2.dp
                                                    )
                                                    .bouncyClickable(pressedScale = 0.95f) {
                                                        if (matchedChip != null) onRemoveIngredient(matchedChip)
                                                        else onAddIngredient(sug.label)
                                                    }
                                                    .padding(vertical = 16.dp, horizontal = 8.dp)
                                                    .testTag("pantry_sug_${sug.label.lowercase()}"),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = ModernIcons.forIngredient(sug.label, sug.category),
                                                    contentDescription = null,
                                                    tint = if (isAdded) OnAccent else TextSecondary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(Modifier.height(10.dp))
                                                Text(
                                                    text = sug.label,
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isAdded) FontWeight.SemiBold else FontWeight.Medium
                                                    ),
                                                    color = tileFg,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    repeat(3 - triple.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Primary Floating CTA positioned cleanly above the curved notch bar & raised ball
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = CuisineTokens.ScreenMargin)
                .padding(bottom = 112.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(if (ingredients.isNotEmpty()) AccentAmber else SheetSurface)
                    .bouncyClickable(enabled = ingredients.isNotEmpty(), pressedScale = 0.97f) {
                        showResultsSheet = true
                    }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .testTag("pantry_cook_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Restaurant,
                    contentDescription = null,
                    tint = if (ingredients.isNotEmpty()) OnAccent else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (matchedRecipes.isNotEmpty()) {
                        "Cook What I Have (${matchedRecipes.size})"
                    } else {
                        "Cook What I Have"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (ingredients.isNotEmpty()) OnAccent else TextSecondary
                )
            }
        }
    }

    // Slide-up Matched Recipes Sheet
    if (showResultsSheet) {
        CuisineModalSheet(
            visible = true,
            onDismiss = { showResultsSheet = false }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Matched Recipes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Best matches from what you have.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    if (matchedRecipes.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(CuisineTokens.RadiusCard))
                                    .background(CardSurface)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_chef_hat_outlined),
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "No recipes matched closely enough",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Nothing met your pantry ingredients and dietary settings (minimum match score). Add another ingredient or ask Chef AI for a custom recipe.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(18.dp))
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = CuisineTokens.TouchTargetMin)
                                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                        .background(AccentAmber)
                                        .bouncyClickable(pressedScale = 0.96f) {
                                            showResultsSheet = false
                                            onGenerateAiRecipe(ingredients)
                                        }
                                        .padding(horizontal = 22.dp, vertical = 12.dp)
                                        .testTag("pantry_generate_ai_recipe_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_chef_hat_filled),
                                        contentDescription = null,
                                        tint = OnAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Generate AI Recipe",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = OnAccent
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = CuisineTokens.TouchTargetMin)
                                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                        .bouncyClickable(pressedScale = 0.96f) {
                                            showResultsSheet = false
                                            onAskAiWithPantry(ingredients.joinToString(", "))
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                        .testTag("pantry_ask_chef_chat_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Ask Chef AI in chat",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = AccentText
                                    )
                                }
                            }
                        }
                    } else {
                        items(matchedRecipes, key = { it.id }) { recipe ->
                            MenuListRow(
                                recipe = recipe,
                                onClick = {
                                    showResultsSheet = false
                                    onOpenRecipe(recipe.id)
                                }
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                    .background(CardSurface)
                                    .bouncyClickable(pressedScale = 0.97f) {
                                        showResultsSheet = false
                                        onAskAiWithPantry(ingredients.joinToString(", "))
                                    }
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_chef_hat_outlined),
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Ask Chef AI for a custom twist",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = AccentText
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    AiRecipeSheet(
        state = aiRecipeState,
        onRetry = { retryIngredients ->
            onGenerateAiRecipe(retryIngredients.ifEmpty { ingredients })
        },
        onDismiss = onDismissAiRecipe
    )
}
