package com.example.data.ai

import com.example.data.model.ChatMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.atomic.AtomicInteger

const val CHAT_PRIMARY_MODEL = "gemini-3.5-flash-lite"
const val CHAT_FALLBACK_MODEL = "gemini-4-hydrogen"
const val CHAT_MAX_OUTPUT_TOKENS = 2048
const val CHAT_HISTORY_LIMIT = 6
const val DEFAULT_CHAT_FIRST_TEXT_TIMEOUT_MS = 8_000L
const val DEFAULT_CHAT_FALLBACK_TIMEOUT_MS = 35_000L

/**
 * Selects the last [limit] usable conversation turns (non-error, non-blank) for chat context.
 */
fun selectChatHistoryWindow(
    history: List<ChatMessage>,
    limit: Int = CHAT_HISTORY_LIMIT
): List<ChatMessage> {
    if (limit <= 0) return emptyList()
    return history
        .filter { !it.isError && it.text.isNotBlank() }
        .takeLast(limit)
}

data class ChatStreamOutcome(
    val text: String,
    val usedFallback: Boolean,
    val timeToFirstTextMs: Long?,
    val totalTimeMs: Long
)

/**
 * Streams a chat reply from [primaryStream] and falls back to [fallbackStream] ONLY when:
 * - No non-empty text chunk arrives within [firstTextTimeoutMs], OR
 * - A transient failure occurs before any non-empty text has arrived.
 *
 * Once any non-empty text chunk has started streaming, the first-text timer is cancelled
 * and errors are surfaced without restarting on the fallback model.
 */
class ChatStreamRunner(
    private val firstTextTimeoutMs: Long = DEFAULT_CHAT_FIRST_TEXT_TIMEOUT_MS,
    private val fallbackTimeoutMs: Long = DEFAULT_CHAT_FALLBACK_TIMEOUT_MS,
    private val clockMs: () -> Long = { System.nanoTime() / 1_000_000L },
    private val isTransientFailure: (Exception) -> Boolean = { false },
    private val onFallback: (reason: String, error: Throwable?) -> Unit = { _, _ -> }
) {
    suspend fun run(
        primaryStream: () -> Flow<String?>,
        fallbackStream: () -> Flow<String?>,
        onAccumulatedText: (String) -> Unit
    ): ChatStreamOutcome {
        val startMs = clockMs()
        var firstTextMs: Long? = null
        val state = AtomicInteger(STATE_WAITING)
        val accumulated = StringBuilder()

        fun emitText(delta: String) {
            if (firstTextMs == null) {
                firstTextMs = (clockMs() - startMs).coerceAtLeast(0L)
            }
            accumulated.append(delta)
            onAccumulatedText(accumulated.toString())
        }

        try {
            val timedOutWaitingForFirstText = collectPrimaryWithFirstTextTimeout(
                stream = primaryStream(),
                state = state,
                onText = ::emitText
            )
            if (!timedOutWaitingForFirstText) {
                return ChatStreamOutcome(
                    text = accumulated.toString(),
                    usedFallback = false,
                    timeToFirstTextMs = firstTextMs,
                    totalTimeMs = (clockMs() - startMs).coerceAtLeast(0L)
                )
            }
            currentCoroutineContext().ensureActive()
            onFallback("first_text_timeout", null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (state.get() == STATE_STREAMING || !isTransientFailure(e)) {
                throw e
            }
            currentCoroutineContext().ensureActive()
            onFallback("transient_error", e)
        }

        withTimeout(fallbackTimeoutMs) {
            fallbackStream().collect { delta ->
                if (!delta.isNullOrEmpty()) {
                    emitText(delta)
                }
            }
        }

        return ChatStreamOutcome(
            text = accumulated.toString(),
            usedFallback = true,
            timeToFirstTextMs = firstTextMs,
            totalTimeMs = (clockMs() - startMs).coerceAtLeast(0L)
        )
    }

    private suspend fun collectPrimaryWithFirstTextTimeout(
        stream: Flow<String?>,
        state: AtomicInteger,
        onText: (String) -> Unit
    ): Boolean {
        coroutineScope {
            var collectorJob: Job? = null
            val timeoutJob = launch(start = CoroutineStart.LAZY) {
                delay(firstTextTimeoutMs)
                if (state.compareAndSet(STATE_WAITING, STATE_TIMED_OUT)) {
                    collectorJob?.cancel()
                }
            }
            collectorJob = launch {
                try {
                    stream.collect { delta ->
                        if (delta.isNullOrEmpty()) return@collect
                        when {
                            state.compareAndSet(STATE_WAITING, STATE_STREAMING) -> {
                                timeoutJob.cancel()
                                onText(delta)
                            }
                            state.get() == STATE_STREAMING -> {
                                onText(delta)
                            }
                            else -> {
                                // Already timed out; ignore late chunk from primary.
                            }
                        }
                    }
                } finally {
                    timeoutJob.cancel()
                }
            }
            timeoutJob.start()
        }
        return state.get() == STATE_TIMED_OUT
    }

    private companion object {
        const val STATE_WAITING = 0
        const val STATE_STREAMING = 1
        const val STATE_TIMED_OUT = 2
    }
}
