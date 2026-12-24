package com.example.ui.screens.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Recipe
import com.example.data.model.resolveRecipeImage
import com.example.ui.components.AnimatedHeartButton
import com.example.ui.components.RadialProgressGauge
import com.example.ui.components.StatPillDark
import com.example.ui.components.bouncyClickable
import com.example.ui.components.obsidianCard
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberGlow
import com.example.ui.theme.EmberSoft
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GraphiteInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.MintLive
import com.example.ui.theme.MintSoft
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onMarkCooked: () -> Unit,
    onAskChefAi: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val parallaxOffset by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset * 0.42f
            } else 160f
        }
    }

    var selectedTab by remember(recipe.id) { mutableIntStateOf(0) } // 0 = Ingredients, 1 = Cook Mode, 2 = Nutrition
    val checkedIngredients = remember(recipe.id) { mutableStateMapOf<Int, Boolean>() }
    var activeStepIndex by remember(recipe.id) { mutableIntStateOf(0) }
    var timerRunning by remember(recipe.id, activeStepIndex) { mutableStateOf(false) }

    val totalStepSeconds = remember(recipe.id, activeStepIndex) {
        ((recipe.steps.getOrNull(activeStepIndex)?.timeMinutes ?: 5).coerceAtLeast(1)) * 60
    }
    var remainingSeconds by remember(recipe.id, activeStepIndex) {
        mutableIntStateOf(totalStepSeconds)
    }

    LaunchedEffect(timerRunning, remainingSeconds) {
        if (timerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (remainingSeconds == 0) {
            timerRunning = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Full-bleed Parallax Hero Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .graphicsLayer { translationY = -parallaxOffset }
        ) {
            Image(
                painter = painterResource(id = resolveRecipeImage(recipe.imageKey)),
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to ObsidianBg.copy(alpha = 0.58f),
                                0.4f to Color.Transparent,
                                0.85f to ObsidianBg.copy(alpha = 0.86f),
                                1.0f to ObsidianBg
                            )
                        )
                    )
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 248.dp, bottom = 118.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Sushimi-Inspired Overlapping Summary Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .obsidianCard(
                                cornerRadius = 28.dp,
                                fillColor = SmokedCard.copy(alpha = 0.96f),
                                borderColor = HairlineBorder
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = resolveRecipeImage(recipe.imageKey)),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Ember.copy(alpha = 0.65f), CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(EmberSoft)
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = (recipe.badgeText ?: recipe.regionTag).uppercase(Locale.getDefault()),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 0.9.sp,
                                            fontSize = 10.sp
                                        ),
                                        color = Ember
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = recipe.title,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp, lineHeight = 26.sp),
                                    color = PureWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", recipe.rating)} · ${recipe.difficulty}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryInk
                                    )
                                }
                            }
                        }

                        Text(
                            text = recipe.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StoneMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatPillDark(
                                icon = Icons.Rounded.Public,
                                text = recipe.regionTag,
                                modifier = Modifier.weight(1f)
                            )
                            StatPillDark(
                                icon = Icons.Rounded.LocalFireDepartment,
                                text = "${recipe.calories} kcal",
                                iconTint = Ember,
                                modifier = Modifier.weight(1f)
                            )
                            StatPillDark(
                                icon = Icons.Rounded.Schedule,
                                text = "${recipe.cookTimeMinutes}m",
                                iconTint = MintLive
                            )
                        }
                    }

                    // M3 Expressive Segmented Pill Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .obsidianCard(cornerRadius = 50.dp, fillColor = SmokedCard)
                            .padding(4.dp)
                    ) {
                        listOf("Ingredients", "Cook Mode", "Nutrition").forEachIndexed { idx, label ->
                            val isActive = selectedTab == idx
                            val bg by animateColorAsState(
                                targetValue = if (isActive) Ember else Color.Transparent,
                                animationSpec = spring(),
                                label = "detail_tab_bg_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(bg)
                                    .bouncyClickable(pressedScale = 0.96f) { selectedTab = idx }
                                    .testTag("detail_tab_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = if (isActive) PureWhite else StoneMuted
                                )
                            }
                        }
                    }

                    // Tab Content
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "detail_tab_content"
                    ) { tab ->
                        when (tab) {
                            0 -> IngredientsSection(
                                recipe = recipe,
                                checkedIngredients = checkedIngredients
                            )
                            1 -> CookModeSection(
                                recipe = recipe,
                                activeStepIndex = activeStepIndex,
                                timerRunning = timerRunning,
                                remainingSeconds = remainingSeconds,
                                totalStepSeconds = totalStepSeconds,
                                onSelectStep = { idx ->
                                    activeStepIndex = idx
                                    timerRunning = false
                                    remainingSeconds = ((recipe.steps.getOrNull(idx)?.timeMinutes ?: 5).coerceAtLeast(1)) * 60
                                },
                                onToggleTimer = {
                                    if (remainingSeconds == 0) remainingSeconds = totalStepSeconds
                                    timerRunning = !timerRunning
                                },
                                onResetTimer = {
                                    timerRunning = false
                                    remainingSeconds = totalStepSeconds
                                }
                            )
                            else -> NutritionSection(recipe = recipe)
                        }
                    }
                }
            }
        }

        // Top Floating Glass Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.65f))
                        .border(1.dp, GlassHighlight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Go back",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = "Details",
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite
            )
            AnimatedHeartButton(
                isSaved = recipe.isSaved,
                onToggle = onToggleSave,
                containerColor = ObsidianBg.copy(alpha = 0.65f),
                tintSaved = Ember,
                tintUnsaved = PureWhite,
                modifier = Modifier.testTag("detail_save_button")
            )
        }

        // Sushimi-Inspired Dual Bottom Pill CTAs
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ObsidianBg.copy(alpha = 0f), ObsidianBg.copy(alpha = 0.94f), ObsidianBg)
                    )
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .obsidianCard(cornerRadius = 50.dp, fillColor = GraphiteElevated)
                    .bouncyClickable(pressedScale = 0.96f) { onAskChefAi(recipe.title) }
                    .testTag("detail_ask_ai_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Ember, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text("Chef AI", style = MaterialTheme.typography.titleSmall, color = PureWhite)
            }
            Row(
                modifier = Modifier
                    .weight(1.45f)
                    .height(56.dp)
                    .shadow(14.dp, RoundedCornerShape(50), ambientColor = EmberGlow, spotColor = EmberGlow)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Ember, EmberDeep)))
                    .bouncyClickable(pressedScale = 0.96f, onClick = onMarkCooked)
                    .testTag("detail_mark_cooked_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
                Text("Mark Cooked · +50", style = MaterialTheme.typography.titleSmall, color = PureWhite)
            }
        }
    }
}

@Composable
private fun IngredientsSection(
    recipe: Recipe,
    checkedIngredients: MutableMap<Int, Boolean>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        recipe.ingredients.forEachIndexed { idx, ing ->
            val isChecked = checkedIngredients[idx] == true
            val checkBg by animateColorAsState(
                targetValue = if (isChecked) MintLive else Color.Transparent,
                label = "ing_check_$idx"
            )
            val rowAlpha by animateFloatAsState(
                targetValue = if (isChecked) 0.55f else 1f,
                label = "ing_alpha_$idx"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = rowAlpha }
                    .obsidianCard(
                        cornerRadius = 18.dp,
                        fillColor = SmokedCard,
                        borderColor = if (isChecked) MintLive.copy(alpha = 0.4f) else HairlineBorder
                    )
                    .bouncyClickable(pressedScale = 0.98f) {
                        checkedIngredients[idx] = !isChecked
                    }
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .testTag("ingredient_row_$idx"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(checkBg)
                        .border(
                            width = 2.dp,
                            color = if (isChecked) MintLive else StoneMuted.copy(alpha = 0.6f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isChecked) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Checked",
                            tint = ObsidianBg,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ing.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = ing.quantity + if (ing.optional) " · Optional" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun CookModeSection(
    recipe: Recipe,
    activeStepIndex: Int,
    timerRunning: Boolean,
    remainingSeconds: Int,
    totalStepSeconds: Int,
    onSelectStep: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit
) {
    val activeStep = recipe.steps.getOrNull(activeStepIndex)
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val progress = if (totalStepSeconds > 0) {
        (remainingSeconds.toFloat() / totalStepSeconds.toFloat()).coerceIn(0f, 1f)
    } else 1f

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // BBQ Pitmaster-Inspired Live Step Timer Card
        if (activeStep != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .obsidianCard(
                        cornerRadius = 24.dp,
                        fillColor = SmokedCard,
                        borderColor = if (timerRunning) MintLive.copy(alpha = 0.55f) else Ember.copy(alpha = 0.4f)
                    )
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "STEP ${activeStep.order} OF ${recipe.steps.size}",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = StoneMuted
                        )
                        Text(
                            text = activeStep.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (timerRunning) MintSoft else EmberSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (timerRunning) "In Progress" else "Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (timerRunning) MintLive else Ember
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    RadialProgressGauge(
                        progress = progress,
                        centerLabel = String.format(Locale.US, "%02d:%02d", mins, secs),
                        subLabel = "REMAINING",
                        accentColor = if (timerRunning) MintLive else Ember,
                        size = 110.dp,
                        strokeWidth = 9.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (timerRunning) MintLive else Ember)
                                .bouncyClickable(pressedScale = 0.94f, onClick = onToggleTimer)
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .testTag("cook_timer_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (timerRunning) "Pause timer" else "Start timer",
                                tint = if (timerRunning) ObsidianBg else PureWhite,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = if (timerRunning) "Pause" else "Start Timer",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (timerRunning) ObsidianBg else PureWhite
                            )
                        }
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(GraphiteInset)
                                .border(1.dp, HairlineBorder, RoundedCornerShape(50))
                                .bouncyClickable(pressedScale = 0.94f, onClick = onResetTimer)
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = "Reset timer", tint = IvoryInk, modifier = Modifier.size(16.dp))
                            Text("Reset", style = MaterialTheme.typography.labelMedium, color = IvoryInk)
                        }
                    }
                }
            }
        }

        // Step List Cards
        recipe.steps.forEachIndexed { idx, step ->
            val isActive = idx == activeStepIndex
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .obsidianCard(
                        cornerRadius = 20.dp,
                        fillColor = if (isActive) GraphiteElevated else SmokedCard,
                        borderColor = if (isActive) Ember else HairlineBorder
                    )
                    .bouncyClickable(pressedScale = 0.98f) { onSelectStep(idx) }
                    .padding(16.dp)
                    .testTag("cooking_step_$idx")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isActive) Ember else GraphiteInset),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${step.order}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActive) PureWhite else StoneMuted
                        )
                    }
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                        color = PureWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${step.timeMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActive) Ember else StoneMuted
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = step.instruction,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isActive) IvoryInk.copy(alpha = 0.9f) else StoneMuted
                )
            }
        }
    }
}

@Composable
private fun NutritionSection(recipe: Recipe) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NutritionBentoTile("Calories", "${recipe.calories}", "kcal", Ember, Modifier.weight(1f))
            NutritionBentoTile("Protein", recipe.protein, "per serving", MintLive, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NutritionBentoTile("Carbs", recipe.carbs, "energy", GoldAmber, Modifier.weight(1f))
            NutritionBentoTile("Healthy Fats", recipe.fat, "balance", IvoryInk, Modifier.weight(1f))
        }
    }
}

@Composable
private fun NutritionBentoTile(
    label: String,
    value: String,
    caption: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .obsidianCard(cornerRadius = 22.dp, fillColor = SmokedCard)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = StoneMuted)
        Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
        Text(caption, style = MaterialTheme.typography.labelSmall, color = StoneMuted.copy(alpha = 0.8f))
    }
}
