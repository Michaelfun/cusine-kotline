package com.example.ui.screens.aichef

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.CuisineCatalogMeta
import com.example.data.model.resolveRecipeImage
import com.example.ui.components.AnimatedOnlineDot
import com.example.ui.components.TypingIndicatorDots
import com.example.ui.components.bouncyClickable
import com.example.ui.components.obsidianCard
import com.example.ui.components.obsidianInput
import com.example.ui.state.AiChefUiState
import com.example.ui.theme.Ember
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberGlow
import com.example.ui.theme.EmberSoft
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.MintLive
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmokedCard
import com.example.ui.theme.StoneMuted

@Composable
fun AiChefScreen(
    uiState: AiChefUiState,
    onSendMessage: (String) -> Unit,
    onRetry: () -> Unit,
    onClearChat: () -> Unit,
    onClearContext: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text?.length) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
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
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
            .padding(bottom = 92.dp) // Reserve space for Floating Pill Dock
    ) {
        // Concierge Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianBg)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("ai_chef_back_button")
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
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.size(48.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Ember, EmberDeep)))
                        .border(1.dp, PureWhite.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
                AnimatedOnlineDot(
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chef AI",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    color = PureWhite
                )
                Text(
                    text = if (uiState.isGenerating) "Crafting reply..." else "Online · Culinary Intelligence",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uiState.isGenerating) Ember else MintLive
                )
            }
            IconButton(
                onClick = onClearChat,
                modifier = Modifier.testTag("ai_chef_clear_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .obsidianCard(cornerRadius = 21.dp, fillColor = SmokedCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset chat",
                        tint = StoneMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = HairlineBorder)

        // Active recipe context chip
        AnimatedVisibility(
            visible = !uiState.activeRecipeContext.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmberSoft)
                    .padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Ember, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Discussing: ${uiState.activeRecipeContext.orEmpty()}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryInk,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClearContext) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear recipe context",
                        tint = IvoryInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(uiState.messages, key = { it.id }) { msg ->
                ChatBubbleRow(
                    message = msg,
                    onOpenRecipe = onOpenRecipe,
                    onRetry = onRetry
                )
            }
        }

        // Quick Replies + Sleek Input Dock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianBg)
        ) {
            HorizontalDivider(color = HairlineBorder)
            Spacer(Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CuisineCatalogMeta.quickAiReplies) { reply ->
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .obsidianCard(cornerRadius = 50.dp, fillColor = SmokedCard)
                            .bouncyClickable(enabled = !uiState.isGenerating, pressedScale = 0.94f) {
                                onSendMessage(reply)
                            }
                            .padding(horizontal = 15.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = reply,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = IvoryInk
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .obsidianInput(cornerRadius = 50.dp, fillColor = SmokedCard)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Ask for substitutions, pairings...",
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
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submit() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_chef_message_input")
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(
                            elevation = if (!uiState.isGenerating && inputText.isNotBlank()) 10.dp else 0.dp,
                            shape = CircleShape,
                            ambientColor = EmberGlow,
                            spotColor = EmberGlow
                        )
                        .clip(CircleShape)
                        .background(
                            if (!uiState.isGenerating && inputText.isNotBlank()) {
                                Brush.linearGradient(listOf(Ember, EmberDeep))
                            } else {
                                Brush.linearGradient(listOf(GraphiteElevated, GraphiteElevated))
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (!uiState.isGenerating && inputText.isNotBlank()) Ember else HairlineBorder,
                            shape = CircleShape
                        )
                        .bouncyClickable(enabled = !uiState.isGenerating && inputText.isNotBlank(), pressedScale = 0.9f) {
                            submit()
                        }
                        .testTag("ai_chef_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send message",
                        tint = if (!uiState.isGenerating && inputText.isNotBlank()) PureWhite else StoneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ChatBubbleRow(
    message: ChatMessage,
    onOpenRecipe: (String) -> Unit,
    onRetry: () -> Unit
) {
    if (message.isFromUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 6.dp))
                    .background(Brush.linearGradient(listOf(Ember, EmberDeep)))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = PureWhite
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(EmberSoft)
                    .border(1.dp, Ember.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Ember, modifier = Modifier.size(16.dp))
            }
            Column(
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .obsidianCard(
                        cornerRadius = 22.dp,
                        fillColor = if (message.isError) ErrorCrimson.copy(alpha = 0.1f) else SmokedCard,
                        borderColor = if (message.isError) ErrorCrimson.copy(alpha = 0.45f) else HairlineBorder
                    )
                    .padding(14.dp)
            ) {
                if (message.isStreaming && message.text.isBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        TypingIndicatorDots()
                        Text(
                            text = "Thinking...",
                            style = MaterialTheme.typography.bodySmall,
                            color = StoneMuted
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (message.isError) ErrorCrimson else IvoryInk
                    )
                }

                if (message.isError) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(ErrorCrimson)
                            .bouncyClickable(onClick = onRetry)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("ai_chef_retry_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Retry", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                    }
                }

                val recId = message.suggestedRecipeId
                val recTitle = message.suggestedRecipeTitle
                if (recId != null && recTitle != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .obsidianCard(cornerRadius = 18.dp, fillColor = GraphiteElevated)
                            .bouncyClickable(pressedScale = 0.96f) { onOpenRecipe(recId) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = resolveRecipeImage(message.suggestedRecipeImageKey ?: "wali_kuku")),
                            contentDescription = recTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                maxLines = 1
                            )
                            Text(
                                text = message.suggestedRecipeMeta.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = StoneMuted,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PureWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowOutward,
                                contentDescription = "Open recipe",
                                tint = ObsidianBg,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
