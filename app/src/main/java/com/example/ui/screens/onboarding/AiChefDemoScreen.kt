package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.components.TypingIndicatorDots
import com.example.ui.components.bouncyClickable
import com.example.ui.components.softCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion
import kotlinx.coroutines.delay

private data class ScriptedChefPrompt(
    val id: String,
    val prompt: String,
    val reply: String
)

private val SCRIPTED_PROMPTS = listOf(
    ScriptedChefPrompt(
        id = "swap_eggs",
        prompt = "Swap eggs in a recipe",
        reply = "For binding in pancakes or baking, whisk 1 tbsp ground flaxseed with 3 tbsp warm water and let it rest 5 minutes. For scrambling, crumble firm tofu with a pinch of turmeric and salt. Always check food labels if you are avoiding allergens."
    ),
    ScriptedChefPrompt(
        id = "too_salty",
        prompt = "My dish is too salty",
        reply = "Balance excess salt by adding a splash of acid (lime juice or vinegar), a bit more unsalted liquid or rice, or a handful of diced tomato or potato simmered gently for 5 minutes."
    ),
    ScriptedChefPrompt(
        id = "quick_dinner",
        prompt = "Make dinner in 20 min",
        reply = "Try a one-pan skillet: sauté sliced garlic and onion in oil, add tomatoes and cooked chickpeas, season with chilli and cumin, then simmer 10 minutes. Serve warm over rice or chapati."
    )
)

/**
 * Short scripted offline AI Chef preview (Step 5 of 5):
 * - Zero network or Firebase calls; works completely offline
 * - Respects rememberReduceMotion() for reply transitions and typing indicator
 * - Both Start Cooking and Skip complete onboarding without default selections
 */
@Composable
fun AiChefDemoScreen(
    onFinish: () -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    var activePrompt by remember { mutableStateOf(SCRIPTED_PROMPTS.first()) }
    var showReply by remember { mutableStateOf(true) }
    var isThinking by remember { mutableStateOf(false) }

    LaunchedEffect(activePrompt.id, reduceMotion) {
        if (reduceMotion) {
            isThinking = false
            showReply = true
        } else {
            showReply = false
            isThinking = true
            delay(380L)
            isThinking = false
            showReply = true
        }
    }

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
            stepIndex = 4,
            onBack = onBack,
            onSkip = onSkip,
            skipTestTag = "ai_demo_skip_button"
        )

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                .background(SheetSurface)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.WifiOff,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Offline preview",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = TextSecondary
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Meet Chef AI",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.6).sp,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Tap a question below to see how Chef AI helps with swaps, fixes, and quick meals.",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Scripted prompt chips
            SCRIPTED_PROMPTS.forEach { item ->
                val isSelected = item.id == activePrompt.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = CuisineTokens.TouchTargetMin)
                        .softCard(
                            cornerRadius = CuisineTokens.RadiusInner,
                            fillColor = if (isSelected) AccentAmber else CardSurface,
                            elevation = if (isSelected) 2.dp else 1.dp
                        )
                        .bouncyClickable(pressedScale = 0.98f) {
                            activePrompt = item
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("ai_demo_prompt_${item.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.prompt,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isSelected) OnAccent else TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Scripted chat preview card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .softCard(
                        cornerRadius = CuisineTokens.RadiusCard,
                        fillColor = CardSurface,
                        elevation = 2.dp
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SheetSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chef_hat_filled),
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Chef AI · Scripted example",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextSecondary
                    )
                }

                // User bubble
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SheetSurface)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = activePrompt.prompt,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = TextPrimary
                        )
                    }
                }

                // Thinking or scripted reply
                if (isThinking) {
                    Box(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                        TypingIndicatorDots(color = AccentAmber)
                    }
                }

                AnimatedVisibility(
                    visible = showReply,
                    enter = if (reduceMotion) {
                        fadeIn(tween(120))
                    } else {
                        fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 8 }
                    }
                ) {
                    Text(
                        text = activePrompt.reply,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        ),
                        color = TextPrimary
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "This demo works offline. Full live Chef AI uses your dietary preferences when you're connected.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                ),
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(16.dp))

        OnboardingPrimaryButton(
            text = "Start Cooking",
            onClick = onFinish,
            testTag = "ai_demo_finish_button"
        )
    }
}
