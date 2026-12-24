package com.example.ui.screens.pantry

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.Recipe
import com.example.ui.components.CompactRecipeListRow
import com.example.ui.components.ModernIcons
import com.example.ui.components.bouncyClickable
import com.example.ui.components.obsidianCard
import com.example.ui.components.obsidianInput
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberGlow
import com.example.ui.theme.EmberSoft
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PantryScreen(
    ingredients: List<String>,
    matchedRecipes: List<Recipe>,
    onAddIngredient: (String) -> Unit,
    onRemoveIngredient: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onAskAiWithPantry: (String) -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var activeCat by remember { mutableStateOf("all") }
    var showResultsSheet by remember { mutableStateOf(false) }

    val filteredSuggestions = remember(activeCat) {
        if (activeCat == "all") CuisineCatalogMeta.pantrySuggestions
        else CuisineCatalogMeta.pantrySuggestions.filter { it.category == activeCat }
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
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianBg)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("pantry_back_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .obsidianCard(cornerRadius = 21.dp, fillColor = SmokedCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Go back",
                                tint = IvoryInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = "Pantry Search",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                        color = PureWhite,
                        modifier = Modifier.weight(1f)
                    )
                    if (ingredients.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .bouncyClickable(onClick = onClearAll)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelLarge,
                                color = Ember
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .obsidianInput(cornerRadius = 50.dp, fillColor = SmokedCard)
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = StoneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Add an ingredient...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StoneMuted
                            )
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = PureWhite),
                            cursorBrush = SolidColor(Ember),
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
                                .background(if (inputText.isNotBlank()) Ember else GraphiteInset)
                                .border(
                                    1.dp,
                                    if (inputText.isNotBlank()) Ember else HairlineBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add ingredient",
                                tint = if (inputText.isNotBlank()) PureWhite else Ember,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 190.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Active ingredients chips
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (ingredients.isNotEmpty()) {
                                    "In your pantry (${ingredients.size})"
                                } else {
                                    "Build your pantry"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = StoneMuted
                            )
                            AnimatedVisibility(
                                visible = ingredients.isNotEmpty(),
                                enter = fadeIn() + scaleIn(),
                                exit = fadeOut() + scaleOut()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(EmberSoft)
                                        .border(1.dp, Ember.copy(alpha = 0.4f), RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${matchedRecipes.size} match${if (matchedRecipes.size == 1) "" else "es"}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Ember
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        if (ingredients.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .obsidianCard(cornerRadius = 20.dp, fillColor = SmokedCard)
                                    .padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tap any ingredient below to match recipes offline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StoneMuted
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
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Ember)
                                            .bouncyClickable(pressedScale = 0.92f) { onRemoveIngredient(ing) }
                                            .padding(start = 15.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
                                            .testTag("pantry_chip_${ing.lowercase()}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = ing,
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                            color = PureWhite
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(PureWhite.copy(alpha = 0.24f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove $ing",
                                                tint = PureWhite,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Add Header & Category Pills with Vector Icons
                item {
                    Column {
                        Text(
                            text = "Quick Add",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(CuisineCatalogMeta.pantryCategories, key = { it.first }) { (id, label) ->
                                val active = activeCat == id
                                val bg by animateColorAsState(
                                    targetValue = if (active) Ember else SmokedCard,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "pantry_cat_$id"
                                )
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(bg)
                                        .border(1.dp, if (active) Ember else HairlineBorder, RoundedCornerShape(50))
                                        .bouncyClickable(pressedScale = 0.94f) { activeCat = id }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = ModernIcons.forPantryCategory(id),
                                        contentDescription = null,
                                        tint = if (active) PureWhite else StoneMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) PureWhite else IvoryInk.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3-Column Dark Glass Quick Add Grid with Vector Icons
                item {
                    val rows = filteredSuggestions.chunked(3)
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rows.forEach { triple ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                triple.forEach { sug ->
                                    val isAdded = ingredients.any { it.equals(sug.label, ignoreCase = true) }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .obsidianCard(
                                                cornerRadius = 18.dp,
                                                fillColor = if (isAdded) EmberSoft else SmokedCard,
                                                borderColor = if (isAdded) Ember else HairlineBorder
                                            )
                                            .bouncyClickable(pressedScale = 0.94f) {
                                                if (isAdded) onRemoveIngredient(sug.label)
                                                else onAddIngredient(sug.label)
                                            }
                                            .padding(vertical = 14.dp, horizontal = 6.dp)
                                            .testTag("pantry_sug_${sug.label.lowercase()}"),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isAdded) Ember else GraphiteInset),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = ModernIcons.forIngredient(sug.label, sug.category),
                                                contentDescription = null,
                                                tint = if (isAdded) PureWhite else IvoryInk,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = sug.label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isAdded) PureWhite else IvoryInk.copy(alpha = 0.88f),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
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

        // Luminous Floating CTA above Floating Dock
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 104.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(
                        elevation = if (ingredients.isNotEmpty()) 14.dp else 0.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = EmberGlow,
                        spotColor = EmberGlow
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (ingredients.isNotEmpty()) {
                            Brush.horizontalGradient(listOf(Ember, EmberDeep))
                        } else {
                            Brush.horizontalGradient(listOf(SmokedCard, SmokedCard))
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (ingredients.isNotEmpty()) Ember else HairlineBorder,
                        shape = RoundedCornerShape(50)
                    )
                    .bouncyClickable(enabled = ingredients.isNotEmpty(), pressedScale = 0.96f) {
                        showResultsSheet = true
                    }
                    .testTag("pantry_cook_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = if (ingredients.isNotEmpty()) PureWhite else StoneMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (matchedRecipes.isNotEmpty()) "Cook What I Have (${matchedRecipes.size})" else "Cook What I Have",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    color = if (ingredients.isNotEmpty()) PureWhite else StoneMuted
                )
            }
        }
    }

    if (showResultsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showResultsSheet = false },
            containerColor = ObsidianBg,
            contentColor = IvoryInk,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Matched Recipes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Text(
                    text = "Ranked by ingredient match, cuisine & diet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneMuted
                )
                Spacer(Modifier.height(14.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    if (matchedRecipes.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .obsidianCard(cornerRadius = 24.dp, fillColor = SmokedCard)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(EmberSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Ember,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "No offline match yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Let Chef AI invent a dish with what you have.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StoneMuted
                                )
                                Spacer(Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Ember)
                                        .bouncyClickable {
                                            showResultsSheet = false
                                            onAskAiWithPantry(ingredients.joinToString(", "))
                                        }
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                    Text("Generate Recipe Idea", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                                }
                            }
                        }
                    } else {
                        items(matchedRecipes, key = { it.id }) { recipe ->
                            CompactRecipeListRow(
                                recipe = recipe,
                                showMatchBadge = true,
                                onClick = {
                                    showResultsSheet = false
                                    onOpenRecipe(recipe.id)
                                },
                                onToggleSave = { onToggleSave(recipe.id) }
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .obsidianCard(cornerRadius = 20.dp, fillColor = SmokedCard, borderColor = Ember.copy(alpha = 0.45f))
                                    .bouncyClickable {
                                        showResultsSheet = false
                                        onAskAiWithPantry(ingredients.joinToString(", "))
                                    }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Ember, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Ask Chef AI for a custom twist",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ember
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
