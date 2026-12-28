package com.example.ui.screens.detail

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Recipe
import com.example.data.model.resolveRecipeImage
import com.example.ui.components.AnimatedCheckMark
import com.example.ui.components.AnimatedCheckRow
import com.example.ui.components.AnimatedHeartButton
import com.example.ui.components.RadialProgressGauge
import com.example.ui.components.bouncyClickable
import com.example.ui.components.sharedRecipePhotoTarget
import com.example.ui.components.softCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.SystemSuccess
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Warm light Recipe Detail screen on #F5EDE4:
 * - Full-bleed parallax hero photo receiving shared-element transition
 * - Clean summary card with dish name, description & quiet key metrics
 * - Segmented control for Ingredients (animated check-off), Cook Mode (timer + checkable steps), Nutrition
 * - Bottom CTAs on clean floor: Chef AI & Mark Cooked (#C2461F with white content)
 * - Respects rememberReduceMotion() everywhere
 */
@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onMarkCooked: () -> Unit,
    onAskChefAi: (String) -> Unit
) {
    val context = LocalContext.current
    val reduceMotion = rememberReduceMotion()
    var askedNotificationPermission by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Timer keeps running and still alerts in-app even if denied. */ }
    val listState = rememberLazyListState()
    val parallaxOffset by remember {
        derivedStateOf {
            if (reduceMotion) 0f
            else if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset * 0.36f
            } else 140f
        }
    }

    var selectedTab by remember(recipe.id) { mutableIntStateOf(0) } // 0 = Ingredients, 1 = Cook Mode, 2 = Nutrition
    val checkedIngredients = remember(recipe.id) { mutableStateMapOf<Int, Boolean>() }
    val completedSteps = remember(recipe.id) { mutableStateMapOf<Int, Boolean>() }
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
            val next = remainingSeconds - 1
            if (next == 0) {
                val step = recipe.steps.getOrNull(activeStepIndex)
                val stepOrder = step?.order ?: (activeStepIndex + 1)
                val stepTitle = step?.title ?: "Current step"
                timerRunning = false
                remainingSeconds = 0
                completedSteps[activeStepIndex] = true
                CookTimerNotifier.postTimerDoneNotification(
                    context = context,
                    recipeTitle = recipe.title,
                    stepOrder = stepOrder,
                    stepTitle = stepTitle
                )
            } else {
                remainingSeconds = next
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Full-bleed Parallax Hero Image with shared-element target bounds
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .graphicsLayer { translationY = -parallaxOffset }
                .sharedRecipePhotoTarget(recipe.id)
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
                                0.0f to AppBackground.copy(alpha = 0.68f),
                                0.32f to Color.Transparent,
                                0.80f to AppBackground.copy(alpha = 0.82f),
                                1.0f to AppBackground
                            )
                        )
                    )
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 256.dp, bottom = 128.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CuisineTokens.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(CuisineTokens.SpaceLg)
                ) {
                    // Clean Summary Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .softCard(
                                cornerRadius = CuisineTokens.RadiusSheet,
                                fillColor = CardSurface,
                                elevation = CuisineTokens.ShadowCard
                            )
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = recipe.title,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 26.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )

                        Text(
                            text = recipe.description,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            ),
                            color = TextSecondary
                        )

                        Spacer(Modifier.height(2.dp))

                        // Quiet key metrics row (calories, rating, prep time, region)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QuietMetric(
                                icon = Icons.Outlined.Schedule,
                                label = "${recipe.cookTimeMinutes} min"
                            )
                            QuietMetric(
                                icon = Icons.Outlined.LocalFireDepartment,
                                label = "est. ${recipe.calories} kcal"
                            )
                            if (recipe.rating > 0f) {
                                QuietMetric(
                                    icon = Icons.Outlined.StarOutline,
                                    label = String.format(Locale.US, "%.1f", recipe.rating)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QuietMetric(
                                icon = Icons.Outlined.Public,
                                label = recipe.regionTag
                            )
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = recipe.difficulty,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    // Calm Segmented Control
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                            .background(CardSurface)
                            .padding(4.dp)
                    ) {
                        listOf("Ingredients", "Cook Mode", "Nutrition").forEachIndexed { idx, label ->
                            val isActive = selectedTab == idx
                            val bg by animateColorAsState(
                                targetValue = if (isActive) AccentAmber else Color.Transparent,
                                animationSpec = if (reduceMotion) tween(0) else CuisineTokens.softSpring(),
                                label = "detail_tab_bg_$idx"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (isActive) OnAccent else TextSecondary,
                                animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                                label = "detail_tab_fg_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = CuisineTokens.TouchTargetMin)
                                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                    .background(bg)
                                    .bouncyClickable(pressedScale = 0.96f) { selectedTab = idx }
                                    .testTag("detail_tab_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = fg
                                )
                            }
                        }
                    }

                    // Tab Content
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            fadeIn(tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs)) togetherWith
                                fadeOut(tween(if (reduceMotion) 0 else 140))
                        },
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
                                completedSteps = completedSteps,
                                timerRunning = timerRunning,
                                remainingSeconds = remainingSeconds,
                                totalStepSeconds = totalStepSeconds,
                                onSelectStep = { idx ->
                                    activeStepIndex = idx
                                    timerRunning = false
                                    remainingSeconds = ((recipe.steps.getOrNull(idx)?.timeMinutes ?: 5).coerceAtLeast(1)) * 60
                                },
                                onToggleStepDone = { idx ->
                                    completedSteps[idx] = !(completedSteps[idx] == true)
                                },
                                onToggleTimer = {
                                    if (!timerRunning) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            !askedNotificationPermission &&
                                            !CookTimerNotifier.hasNotificationPermission(context)
                                        ) {
                                            askedNotificationPermission = true
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        if (remainingSeconds == 0) remainingSeconds = totalStepSeconds
                                    }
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

        // Top Floating Controls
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
                        .softCard(
                            cornerRadius = 21.dp,
                            fillColor = CardSurface.copy(alpha = 0.94f),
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

            AnimatedHeartButton(
                isSaved = recipe.isSaved,
                onToggle = onToggleSave,
                containerColor = CardSurface.copy(alpha = 0.94f),
                tintSaved = AccentAmber,
                tintUnsaved = TextPrimary,
                modifier = Modifier.testTag("detail_save_button")
            )
        }

        // Bottom Dual Pill CTAs
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AppBackground.copy(alpha = 0f),
                            AppBackground.copy(alpha = 0.94f),
                            AppBackground
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = CuisineTokens.ScreenMargin, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(SheetSurface)
                    .bouncyClickable(pressedScale = 0.96f) { onAskChefAi(recipe.title) }
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("detail_ask_ai_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = com.example.R.drawable.ic_chef_hat_outlined),
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Chef AI",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary
                )
            }

            Row(
                modifier = Modifier
                    .weight(1.45f)
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                    .background(AccentAmber)
                    .bouncyClickable(pressedScale = 0.96f, onClick = onMarkCooked)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("detail_mark_cooked_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = OnAccent,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Mark Cooked",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = OnAccent
                )
            }
        }
    }
}

@Composable
private fun QuietMetric(
    icon: ImageVector,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
            color = TextSecondary
        )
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
            val subtitle = ing.quantity + if (ing.optional) " · Optional" else ""
            AnimatedCheckRow(
                title = ing.name,
                subtitle = subtitle,
                checked = isChecked,
                onToggle = { checkedIngredients[idx] = !isChecked },
                checkedColor = AccentAmber,
                checkTint = OnAccent,
                modifier = Modifier.testTag("ingredient_row_$idx")
            )
        }
    }
}

@Composable
private fun CookModeSection(
    recipe: Recipe,
    activeStepIndex: Int,
    completedSteps: MutableMap<Int, Boolean>,
    timerRunning: Boolean,
    remainingSeconds: Int,
    totalStepSeconds: Int,
    onSelectStep: (Int) -> Unit,
    onToggleStepDone: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit
) {
    val activeStep = recipe.steps.getOrNull(activeStepIndex)
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val progress = if (totalStepSeconds > 0) {
        (remainingSeconds.toFloat() / totalStepSeconds.toFloat()).coerceIn(0f, 1f)
    } else 1f
    val reduceMotion = rememberReduceMotion()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (activeStep != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .softCard(
                        cornerRadius = CuisineTokens.RadiusCard,
                        fillColor = CardSurface,
                        elevation = CuisineTokens.ShadowCard
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Step ${activeStep.order} of ${recipe.steps.size}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = activeStep.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = when {
                            remainingSeconds == 0 -> "Time's up!"
                            timerRunning -> "Running"
                            else -> "Ready"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = if (timerRunning || remainingSeconds == 0) SystemSuccess else TextSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    RadialProgressGauge(
                        progress = progress,
                        centerLabel = String.format(Locale.US, "%02d:%02d", mins, secs),
                        subLabel = "left",
                        accentColor = if (timerRunning) SystemSuccess else AccentAmber,
                        size = 112.dp,
                        strokeWidth = 8.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = CuisineTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                .background(if (timerRunning) SheetSurface else AccentAmber)
                                .bouncyClickable(pressedScale = 0.95f, onClick = onToggleTimer)
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .testTag("cook_timer_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (timerRunning) "Pause timer" else "Start timer",
                                tint = if (timerRunning) TextPrimary else OnAccent,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = if (timerRunning) "Pause" else "Start",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (timerRunning) TextPrimary else OnAccent
                            )
                        }

                        Row(
                            modifier = Modifier
                                .heightIn(min = CuisineTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                                .background(SheetSurface)
                                .bouncyClickable(pressedScale = 0.95f, onClick = onResetTimer)
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Reset timer",
                                tint = TextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Checkable step cards
        recipe.steps.forEachIndexed { idx, step ->
            val isActive = idx == activeStepIndex
            val isDone = completedSteps[idx] == true
            val cardBg by animateColorAsState(
                targetValue = if (isActive) SheetSurface else CardSurface,
                animationSpec = tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs),
                label = "step_bg_$idx"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(CuisineTokens.RadiusCard))
                    .background(cardBg)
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
                            .size(CuisineTokens.TouchTargetMin)
                            .clip(CircleShape)
                            .bouncyClickable(pressedScale = 0.9f) { onToggleStepDone(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedCheckMark(
                            checked = isDone,
                            checkedColor = AccentAmber,
                            checkTint = OnAccent,
                            uncheckedBorderColor = if (isActive) AccentAmber else TextSecondary.copy(alpha = 0.5f)
                        )
                    }

                    Text(
                        text = "${step.order}. ${step.title}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (isDone) TextSecondary else TextPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${step.timeMinutes}m",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = if (isActive) AccentAmber else TextSecondary
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = step.instruction,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    ),
                    color = if (isDone) TextSecondary.copy(alpha = 0.6f) else TextSecondary,
                    modifier = Modifier.padding(start = 60.dp)
                )
            }
        }
    }
}

@Composable
private fun NutritionSection(recipe: Recipe) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Estimated nutrition per serving",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = TextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NutritionBentoTile("Calories", "~${recipe.calories}", "est. kcal", AccentAmber, Modifier.weight(1f))
            NutritionBentoTile("Protein", recipe.protein, "est. per serving", TextPrimary, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NutritionBentoTile("Carbs", recipe.carbs, "est. per serving", TextPrimary, Modifier.weight(1f))
            NutritionBentoTile("Fats", recipe.fat, "est. per serving", TextPrimary, Modifier.weight(1f))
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
            .softCard(
                cornerRadius = CuisineTokens.RadiusCard,
                fillColor = CardSurface,
                elevation = CuisineTokens.ShadowCard
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = TextSecondary
        )
    }
}
