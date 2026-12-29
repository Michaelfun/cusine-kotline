package com.example.ui.screens.aichef

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.resolveRecipeImage
import com.example.ui.components.LocalSharedPhotoCoordinator
import com.example.ui.components.TypingIndicatorDots
import com.example.ui.components.bouncyClickable
import com.example.ui.components.sharedRecipePhoto
import com.example.ui.components.softCard
import com.example.ui.state.AiChefUiState
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentText
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.OnAccent
import com.example.ui.theme.SeparatorWarm
import com.example.ui.theme.SheetSurface
import com.example.ui.theme.SystemDanger
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberReduceMotion

/**
 * Warm light AI Chef screen on #F5EDE4:
 * - Clean header with soft back/reset buttons (>= 48dp targets)
 * - Warm matte bubbles (#FBF7EE assistant, #C2461F user with white text)
 * - Shared-element photo expansion on suggested recipe cards
 * - Input bar clears the curved bottom navigation bar & raised ball cleanly when keyboard is closed,
 *   and hugs the keyboard tightly when typing
 * - Respects rememberReduceMotion()
 */
@Composable
fun AiChefScreen(
    uiState: AiChefUiState,
    onSendMessage: (String) -> Unit,
    onRetry: () -> Unit,
    onNewChat: () -> Unit,
    onOpenSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onDeleteAllSessions: () -> Unit,
    onClearContext: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val reduceMotion = rememberReduceMotion()
    val density = LocalDensity.current
    val isImeOpen = WindowInsets.ime.getBottom(density) > 0

    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text?.length) {
        if (uiState.messages.isNotEmpty()) {
            if (reduceMotion) {
                listState.scrollToItem(uiState.messages.lastIndex)
            } else {
                listState.animateScrollToItem(uiState.messages.lastIndex)
            }
        }
    }

    fun submit() {
        val text = inputText.trim()
        if (text.isNotEmpty() && !uiState.isGenerating) {
            onSendMessage(text)
            inputText = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .then(
                if (isImeOpen) {
                    Modifier.imePadding()
                } else {
                    Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 104.dp) // Clear curved bottom notch bar + raised ball
                }
            )
    ) {
        // Calm Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppBackground)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("ai_chef_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .softCard(
                            cornerRadius = 20.dp,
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

            Spacer(Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AccentAmber),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chef_hat_filled),
                    contentDescription = null,
                    tint = OnAccent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chef AI",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (uiState.isGenerating) "Thinking..." else "Cooking companion",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = if (uiState.isGenerating) AccentText else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = { showHistorySheet = true },
                modifier = Modifier.testTag("ai_chef_history_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .softCard(
                            cornerRadius = 20.dp,
                            fillColor = CardSurface,
                            elevation = 2.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = "Chat history",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .heightIn(min = CuisineTokens.TouchTargetMin)
                    .bouncyClickable(pressedScale = 0.95f) {
                        onNewChat()
                        inputText = ""
                    }
                    .testTag("ai_chef_new_chat_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .softCard(
                            cornerRadius = CuisineTokens.RadiusPill,
                            fillColor = CardSurface,
                            elevation = 2.dp
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = AccentAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "New chat",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = SeparatorWarm)

        // Active recipe context strip
        AnimatedVisibility(
            visible = !uiState.activeRecipeContext.isNullOrBlank(),
            enter = fadeIn(tween(if (reduceMotion) 0 else CuisineTokens.DurationFastMs)),
            exit = fadeOut(tween(if (reduceMotion) 0 else 140))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SheetSurface)
                    .padding(start = CuisineTokens.ScreenMargin, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chef_hat_outlined),
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Discussing ${uiState.activeRecipeContext.orEmpty()}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClearContext) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear recipe context",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Messages (or warm non-persisted welcome prompt when starting an empty chat)
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = CuisineTokens.ScreenMargin, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.messages.isEmpty()) {
                item(key = "empty_chat_prompt") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 16.dp)
                            .testTag("ai_chef_empty_chat"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SheetSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chef_hat_filled),
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "What are we cooking today?",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Ask for quick ideas, ingredient swaps, or full step-by-step recipes.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            ),
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(uiState.messages, key = { it.id }) { msg ->
                    ChatBubbleRow(
                        message = msg,
                        onOpenRecipe = onOpenRecipe,
                        onRetry = onRetry
                    )
                }
            }
        }

        // Quick Replies & Input Dock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppBackground)
        ) {
            HorizontalDivider(thickness = 0.5.dp, color = SeparatorWarm)
            Spacer(Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = CuisineTokens.ScreenMargin),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CuisineCatalogMeta.quickAiReplies) { reply ->
                    Box(
                        modifier = Modifier
                            .heightIn(min = CuisineTokens.TouchTargetMin)
                            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                            .background(CardSurface)
                            .bouncyClickable(enabled = !uiState.isGenerating, pressedScale = 0.95f) {
                                onSendMessage(reply)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = reply,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CuisineTokens.ScreenMargin, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                        .background(SheetSurface)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Ask about a dish or ingredient...",
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                color = TextSecondary
                            )
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                color = TextPrimary
                            ),
                            cursorBrush = SolidColor(AccentAmber),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submit() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_chef_message_input")
                        )
                    }
                }

                val canSend = !uiState.isGenerating && inputText.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (canSend) AccentAmber else SheetSurface)
                        .bouncyClickable(enabled = canSend, pressedScale = 0.92f) {
                            submit()
                        }
                        .testTag("ai_chef_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send message",
                        tint = if (canSend) OnAccent else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }

    if (showHistorySheet) {
        ChatHistorySheet(
            sessions = uiState.sessions,
            currentSessionId = uiState.currentSessionId,
            inFlightSessionIds = uiState.inFlightSessionIds,
            onSelectSession = onOpenSession,
            onDeleteSession = onDeleteSession,
            onDeleteAllSessions = onDeleteAllSessions,
            onDismiss = { showHistorySheet = false }
        )
    }
}

@Composable
private fun ChatBubbleRow(
    message: ChatMessage,
    onOpenRecipe: (String) -> Unit,
    onRetry: () -> Unit
) {
    val coordinator = LocalSharedPhotoCoordinator.current

    if (message.isFromUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = 20.dp,
                            bottomEnd = 6.dp
                        )
                    )
                    .background(AccentAmber)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = OnAccent
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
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

            Column(
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = 6.dp,
                            bottomEnd = 20.dp
                        )
                    )
                    .background(
                        if (message.isError) SystemDanger.copy(alpha = 0.14f) else CardSurface
                    )
                    .padding(14.dp)
            ) {
                if (message.isStreaming && message.text.isBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .testTag("ai_chef_typing_indicator")
                    ) {
                        TypingIndicatorDots(color = AccentAmber)
                        Text(
                            text = "Thinking...",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        ),
                        color = if (message.isError) SystemDanger else TextPrimary
                    )
                }

                if (message.isError) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .heightIn(min = CuisineTokens.TouchTargetMin)
                            .clip(RoundedCornerShape(CuisineTokens.RadiusPill))
                            .background(AccentAmber)
                            .bouncyClickable(pressedScale = 0.95f, onClick = onRetry)
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .testTag("ai_chef_retry_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = OnAccent
                        )
                    }
                }

                val recId = message.suggestedRecipeId
                val recTitle = message.suggestedRecipeTitle
                if (recId != null && recTitle != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(CuisineTokens.RadiusInner))
                            .background(SheetSurface)
                            .bouncyClickable(pressedScale = 0.97f) {
                                coordinator.markSource(recId, "chat_${message.id}")
                                onOpenRecipe(recId)
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .sharedRecipePhoto(recId, "chat_${message.id}")
                                .clip(CircleShape)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = resolveRecipeImage(message.suggestedRecipeImageKey ?: "wali_kuku")
                                ),
                                contentDescription = recTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!message.suggestedRecipeMeta.isNullOrBlank()) {
                                Text(
                                    text = message.suggestedRecipeMeta,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.ArrowOutward,
                            contentDescription = "Open recipe",
                            tint = AccentAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
