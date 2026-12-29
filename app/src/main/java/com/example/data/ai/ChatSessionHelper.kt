package com.example.data.ai

import com.example.data.model.ChatMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Derives a compact chat history title from the user's first question.
 */
fun deriveChatTitle(firstQuestion: String, maxChars: Int = 80): String {
    val normalized = firstQuestion
        .replace(Regex("\\s+"), " ")
        .trim()
    if (normalized.isEmpty()) return "New chat"
    if (normalized.length <= maxChars) return normalized
    return normalized.take((maxChars - 1).coerceAtLeast(1)).trimEnd() + "…"
}

/**
 * Formats a chat session timestamp for display in the history list.
 */
fun formatChatSessionDate(
    timestampMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
    locale: Locale = Locale.getDefault()
): String {
    val targetCal = Calendar.getInstance(timeZone, locale).apply { timeInMillis = timestampMillis }
    val nowCal = Calendar.getInstance(timeZone, locale).apply { timeInMillis = nowMillis }

    val sameYear = targetCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)
    val dayDiff = daysBetweenCalendarDates(targetCal, nowCal)

    return when {
        dayDiff == 0 -> "Today"
        dayDiff == 1 -> "Yesterday"
        sameYear -> SimpleDateFormat("MMM d", locale).apply { this.timeZone = timeZone }.format(Date(timestampMillis))
        else -> SimpleDateFormat("MMM d, yyyy", locale).apply { this.timeZone = timeZone }.format(Date(timestampMillis))
    }
}

private fun daysBetweenCalendarDates(earlier: Calendar, later: Calendar): Int {
    val eYear = earlier.get(Calendar.YEAR)
    val lYear = later.get(Calendar.YEAR)
    if (eYear == lYear) {
        return later.get(Calendar.DAY_OF_YEAR) - earlier.get(Calendar.DAY_OF_YEAR)
    }
    if (lYear - eYear == 1 &&
        later.get(Calendar.DAY_OF_YEAR) == 1 &&
        earlier.get(Calendar.DAY_OF_YEAR) == earlier.getActualMaximum(Calendar.DAY_OF_YEAR)
    ) {
        return 1
    }
    return Int.MAX_VALUE
}

interface ChatSessionStorage {
    suspend fun loadMessages(sessionId: String): List<ChatMessage>
    suspend fun saveUserMessage(sessionId: String, title: String, message: ChatMessage)
    suspend fun saveAssistantReplyIfSessionExists(sessionId: String, message: ChatMessage): Boolean
    suspend fun deleteSession(sessionId: String)
    suspend fun clearAll()
}

data class ChatSessionViewState(
    val currentSessionId: String,
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val activeRecipeContext: String? = null,
    val lastFailedPrompt: String? = null,
    val errorMessage: String? = null,
    val inFlightSessionIds: Set<String> = emptySet()
)

/**
 * Coordinates Chef AI chat sessions and streaming replies so that:
 * - New chats are empty and never persisted until a user sends a message.
 * - Switching or opening a session uses only that session's messages as AI context.
 * - An in-flight reply is always saved to the session it originated from, even if
 *   the user starts a new chat or opens another session before it finishes.
 * - Deleting a session while its reply is still streaming prevents resurrecting it.
 */
class ChatSessionController(
    private val storage: ChatSessionStorage,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
    private val idGenerator: () -> String = { UUID.randomUUID().toString() },
    private val mapError: (Throwable) -> String = { e ->
        if (e is TimeoutCancellationException) {
            AiRecipeError.Timeout().userMessage
        } else {
            AiChefErrorMapper.mapException(e).userMessage
        }
    },
    private val onErrorLog: (Throwable) -> Unit = {}
) {
    private val _state = MutableStateFlow(ChatSessionViewState(currentSessionId = idGenerator()))
    val state: StateFlow<ChatSessionViewState> = _state.asStateFlow()

    private val lock = Any()
    private val inFlightUserBySession = mutableMapOf<String, ChatMessage>()
    private val inFlightReplyBySession = mutableMapOf<String, ChatMessage>()
    private val deletedSessionIds = mutableSetOf<String>()

    fun setActiveRecipeContext(title: String?) {
        _state.update { it.copy(activeRecipeContext = title) }
    }

    fun startNewChat() {
        val nextSessionId = idGenerator()
        val inFlightIds = synchronized(lock) { inFlightReplyBySession.keys.toSet() }
        _state.value = ChatSessionViewState(
            currentSessionId = nextSessionId,
            messages = emptyList(),
            isGenerating = false,
            activeRecipeContext = null,
            lastFailedPrompt = null,
            errorMessage = null,
            inFlightSessionIds = inFlightIds
        )
    }

    suspend fun openSession(sessionId: String) {
        if (sessionId == _state.value.currentSessionId && _state.value.messages.isNotEmpty()) {
            return
        }
        val stored = storage.loadMessages(sessionId)
        val (pendingUser, pendingReply, inFlightIds) = synchronized(lock) {
            Triple(
                inFlightUserBySession[sessionId],
                inFlightReplyBySession[sessionId],
                inFlightReplyBySession.keys.toSet()
            )
        }
        val merged = buildList {
            addAll(stored)
            if (pendingUser != null && none { it.id == pendingUser.id }) {
                add(pendingUser)
            }
            if (pendingReply != null && none { it.id == pendingReply.id }) {
                add(pendingReply)
            }
        }
        _state.value = ChatSessionViewState(
            currentSessionId = sessionId,
            messages = merged,
            isGenerating = pendingReply != null,
            activeRecipeContext = null,
            lastFailedPrompt = null,
            errorMessage = null,
            inFlightSessionIds = inFlightIds
        )
    }

    fun deleteSession(scope: CoroutineScope, sessionId: String) {
        val inFlightIds = synchronized(lock) {
            deletedSessionIds.add(sessionId)
            inFlightUserBySession.remove(sessionId)
            inFlightReplyBySession.remove(sessionId)
            inFlightReplyBySession.keys.toSet()
        }
        if (_state.value.currentSessionId == sessionId) {
            startNewChat()
        } else {
            _state.update { it.copy(inFlightSessionIds = inFlightIds) }
        }
        scope.launch {
            storage.deleteSession(sessionId)
        }
    }

    fun deleteAllSessions(scope: CoroutineScope) {
        synchronized(lock) {
            deletedSessionIds.addAll(inFlightReplyBySession.keys)
            deletedSessionIds.addAll(inFlightUserBySession.keys)
            deletedSessionIds.add(_state.value.currentSessionId)
            inFlightUserBySession.clear()
            inFlightReplyBySession.clear()
        }
        startNewChat()
        scope.launch {
            storage.clearAll()
        }
    }

    fun sendMessage(
        scope: CoroutineScope,
        rawText: String,
        isRetry: Boolean = false,
        streamReply: suspend (
            history: List<ChatMessage>,
            prompt: String,
            activeRecipeContext: String?,
            onChunk: (String) -> Unit
        ) -> String
    ) {
        val prompt = rawText.trim()
        val snapshot = _state.value
        if (prompt.isEmpty() || snapshot.isGenerating) return

        val targetSessionId = snapshot.currentSessionId
        val historySnapshot = snapshot.messages.filter { !it.isError && !it.isStreaming }
        val recipeContextSnapshot = snapshot.activeRecipeContext
        val now = clockMs()

        val userMessage = ChatMessage(
            id = idGenerator(),
            isFromUser = true,
            text = prompt,
            timestampMillis = now,
            sessionId = targetSessionId
        )
        val streamingId = idGenerator()
        val placeholderMessage = ChatMessage(
            id = streamingId,
            isFromUser = false,
            text = "",
            timestampMillis = now + 1L,
            isStreaming = true,
            sessionId = targetSessionId
        )
        val sessionTitle = deriveChatTitle(
            historySnapshot.firstOrNull { it.isFromUser }?.text ?: prompt
        )

        val inFlightIds = synchronized(lock) {
            deletedSessionIds.remove(targetSessionId)
            inFlightUserBySession[targetSessionId] = userMessage
            inFlightReplyBySession[targetSessionId] = placeholderMessage
            inFlightReplyBySession.keys.toSet()
        }

        _state.update { state ->
            if (state.currentSessionId != targetSessionId) return@update state
            val cleaned = if (isRetry) {
                state.messages.filterNot { it.isError || (it.isFromUser && it.text == prompt) }
            } else {
                state.messages
            }
            state.copy(
                messages = cleaned + userMessage + placeholderMessage,
                isGenerating = true,
                errorMessage = null,
                lastFailedPrompt = null,
                inFlightSessionIds = inFlightIds
            )
        }

        scope.launch {
            val persistUserJob = launch {
                val isDeleted = synchronized(lock) { targetSessionId in deletedSessionIds }
                if (!isDeleted) {
                    storage.saveUserMessage(
                        sessionId = targetSessionId,
                        title = sessionTitle,
                        message = userMessage
                    )
                }
            }

            try {
                val fullReply = streamReply(
                    historySnapshot,
                    prompt,
                    recipeContextSnapshot
                ) { partial ->
                    val updatedPlaceholder = placeholderMessage.copy(text = partial, isStreaming = true)
                    synchronized(lock) {
                        if (targetSessionId !in deletedSessionIds && inFlightReplyBySession.containsKey(targetSessionId)) {
                            inFlightReplyBySession[targetSessionId] = updatedPlaceholder
                        }
                    }
                    _state.update { state ->
                        if (state.currentSessionId != targetSessionId) return@update state
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == streamingId) updatedPlaceholder else msg
                            }
                        )
                    }
                }

                persistUserJob.join()

                if (fullReply.isBlank()) {
                    throw IllegalStateException("Chef AI returned an empty response. Please try again.")
                }

                val finalAiMessage = ChatMessage(
                    id = streamingId,
                    isFromUser = false,
                    text = fullReply.trim(),
                    timestampMillis = clockMs(),
                    isStreaming = false,
                    sessionId = targetSessionId
                )

                val isDeleted = synchronized(lock) { targetSessionId in deletedSessionIds }
                if (!isDeleted) {
                    storage.saveAssistantReplyIfSessionExists(
                        sessionId = targetSessionId,
                        message = finalAiMessage
                    )
                }

                val remainingInFlight = synchronized(lock) {
                    inFlightUserBySession.remove(targetSessionId)
                    inFlightReplyBySession.remove(targetSessionId)
                    inFlightReplyBySession.keys.toSet()
                }

                _state.update { state ->
                    if (state.currentSessionId != targetSessionId) {
                        state.copy(inFlightSessionIds = remainingInFlight)
                    } else {
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == streamingId) finalAiMessage else msg
                            },
                            isGenerating = false,
                            errorMessage = null,
                            inFlightSessionIds = remainingInFlight
                        )
                    }
                }
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException) {
                    persistUserJob.join()
                    onErrorLog(e)
                    handleFailure(targetSessionId, streamingId, prompt, mapError(e))
                } else {
                    synchronized(lock) {
                        inFlightUserBySession.remove(targetSessionId)
                        inFlightReplyBySession.remove(targetSessionId)
                    }
                    throw e
                }
            } catch (e: Exception) {
                persistUserJob.join()
                onErrorLog(e)
                handleFailure(targetSessionId, streamingId, prompt, mapError(e))
            }
        }
    }

    private fun handleFailure(
        targetSessionId: String,
        streamingId: String,
        prompt: String,
        errorText: String
    ) {
        val remainingInFlight = synchronized(lock) {
            inFlightUserBySession.remove(targetSessionId)
            inFlightReplyBySession.remove(targetSessionId)
            inFlightReplyBySession.keys.toSet()
        }
        _state.update { state ->
            if (state.currentSessionId != targetSessionId) {
                state.copy(inFlightSessionIds = remainingInFlight)
            } else {
                state.copy(
                    messages = state.messages.map { msg ->
                        if (msg.id == streamingId) {
                            msg.copy(
                                text = errorText,
                                isStreaming = false,
                                isError = true
                            )
                        } else msg
                    },
                    isGenerating = false,
                    errorMessage = errorText,
                    lastFailedPrompt = prompt,
                    inFlightSessionIds = remainingInFlight
                )
            }
        }
    }
}
