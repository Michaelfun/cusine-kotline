package com.example.data.ai

import com.example.data.model.ChatMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class ChatStreamRunnerTest {

    @Test
    fun primaryRespondsInTime_doesNotCallFallback_andRecordsTiming() = runBlocking {
        var nowMs = 1_000L
        var fallbackCalls = 0
        val emitted = mutableListOf<String>()
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 200L,
            fallbackTimeoutMs = 500L,
            clockMs = { nowMs },
            isTransientFailure = { true }
        )

        val outcome = runner.run(
            primaryStream = {
                flow {
                    nowMs += 40L
                    emit("Hello ")
                    nowMs += 60L
                    emit("chef!")
                }
            },
            fallbackStream = {
                fallbackCalls++
                flowOf("fallback")
            },
            onAccumulatedText = { emitted.add(it) }
        )

        assertEquals("Hello chef!", outcome.text)
        assertFalse(outcome.usedFallback)
        assertEquals(0, fallbackCalls)
        assertEquals(40L, outcome.timeToFirstTextMs)
        assertEquals(100L, outcome.totalTimeMs)
        assertEquals(listOf("Hello ", "Hello chef!"), emitted)
    }

    @Test
    fun primaryExceedsFirstTextTimeoutAfterFirstChunk_doesNotRestartOrFallback() = runBlocking {
        val fallbackCalls = AtomicInteger(0)
        val emitted = mutableListOf<String>()
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 100L,
            fallbackTimeoutMs = 500L,
            isTransientFailure = { true }
        )

        val outcome = runner.run(
            primaryStream = {
                flow {
                    emit("First ")
                    delay(220L) // Longer than firstTextTimeoutMs!
                    emit("second.")
                }
            },
            fallbackStream = {
                fallbackCalls.incrementAndGet()
                flowOf("should not run")
            },
            onAccumulatedText = { emitted.add(it) }
        )

        assertEquals("First second.", outcome.text)
        assertFalse(outcome.usedFallback)
        assertEquals(0, fallbackCalls.get())
        assertEquals(listOf("First ", "First second."), emitted)
    }

    @Test
    fun primarySendsNoTextWithinTimeout_fallsBackCleanly() = runBlocking {
        val fallbackReasons = mutableListOf<String>()
        var primaryCancelled = false
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 80L,
            fallbackTimeoutMs = 500L,
            isTransientFailure = { false },
            onFallback = { reason, _ -> fallbackReasons.add(reason) }
        )

        val outcome = runner.run(
            primaryStream = {
                flow {
                    try {
                        awaitCancellation()
                    } finally {
                        primaryCancelled = true
                    }
                }
            },
            fallbackStream = {
                flowOf("Fallback ", "reply")
            },
            onAccumulatedText = {}
        )

        assertTrue(primaryCancelled)
        assertTrue(outcome.usedFallback)
        assertEquals("Fallback reply", outcome.text)
        assertEquals(listOf("first_text_timeout"), fallbackReasons)
        assertNotNull(outcome.timeToFirstTextMs)
    }

    @Test
    fun primaryEmitsOnlyNullAndEmptyChunksPastTimeout_triggersFallback() = runBlocking {
        val fallbackReasons = mutableListOf<String>()
        val emitted = mutableListOf<String>()
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 80L,
            fallbackTimeoutMs = 500L,
            isTransientFailure = { false },
            onFallback = { reason, _ -> fallbackReasons.add(reason) }
        )

        val outcome = runner.run(
            primaryStream = {
                flow {
                    emit(null)
                    emit("")
                    awaitCancellation()
                }
            },
            fallbackStream = {
                flowOf("Real text")
            },
            onAccumulatedText = { emitted.add(it) }
        )

        assertTrue(outcome.usedFallback)
        assertEquals("Real text", outcome.text)
        assertEquals(listOf("Real text"), emitted)
        assertEquals(listOf("first_text_timeout"), fallbackReasons)
    }

    @Test
    fun primaryTransientErrorBeforeFirstText_fallsBack() = runBlocking {
        val fallbackReasons = mutableListOf<String>()
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 500L,
            fallbackTimeoutMs = 500L,
            isTransientFailure = { it is IllegalStateException },
            onFallback = { reason, _ -> fallbackReasons.add(reason) }
        )

        val outcome = runner.run(
            primaryStream = {
                flow { throw IllegalStateException("503 unavailable") }
            },
            fallbackStream = {
                flowOf("Backup answer")
            },
            onAccumulatedText = {}
        )

        assertTrue(outcome.usedFallback)
        assertEquals("Backup answer", outcome.text)
        assertEquals(listOf("transient_error"), fallbackReasons)
    }

    @Test
    fun primaryNonTransientErrorBeforeFirstText_rethrowsWithoutFallback() = runBlocking {
        var fallbackCalls = 0
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 500L,
            fallbackTimeoutMs = 500L,
            isTransientFailure = { false }
        )

        try {
            runner.run(
                primaryStream = {
                    flow { throw IllegalArgumentException("403 app check") }
                },
                fallbackStream = {
                    fallbackCalls++
                    flowOf("nope")
                },
                onAccumulatedText = {}
            )
            fail("Expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertEquals("403 app check", e.message)
        }
        assertEquals(0, fallbackCalls)
    }

    @Test
    fun primaryErrorAfterFirstText_rethrowsWithoutRestartingOnFallback() = runBlocking {
        var fallbackCalls = 0
        val emitted = mutableListOf<String>()
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 500L,
            fallbackTimeoutMs = 500L,
            isTransientFailure = { true }
        )

        try {
            runner.run(
                primaryStream = {
                    flow {
                        emit("Partial answer ")
                        throw IllegalStateException("503 mid-stream")
                    }
                },
                fallbackStream = {
                    fallbackCalls++
                    flowOf("Restarted answer")
                },
                onAccumulatedText = { emitted.add(it) }
            )
            fail("Expected mid-stream IllegalStateException")
        } catch (e: IllegalStateException) {
            assertEquals("503 mid-stream", e.message)
        }

        assertEquals(0, fallbackCalls)
        assertEquals(listOf("Partial answer "), emitted)
    }

    @Test
    fun externalCancellation_rethrowsWithoutCallingFallback() = runBlocking {
        var fallbackCalls = 0
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 1_000L,
            fallbackTimeoutMs = 1_000L,
            isTransientFailure = { true }
        )

        val job = async {
            runner.run(
                primaryStream = { flow { awaitCancellation() } },
                fallbackStream = {
                    fallbackCalls++
                    flowOf("nope")
                },
                onAccumulatedText = {}
            )
        }

        delay(40L)
        job.cancel()
        try {
            job.await()
            fail("Expected CancellationException")
        } catch (_: CancellationException) {
            // Expected
        }
        assertEquals(0, fallbackCalls)
    }

    @Test
    fun fallbackTimeout_throwsTimeoutCancellationException() = runBlocking {
        val runner = ChatStreamRunner(
            firstTextTimeoutMs = 50L,
            fallbackTimeoutMs = 80L,
            isTransientFailure = { true }
        )

        try {
            runner.run(
                primaryStream = { flow { awaitCancellation() } },
                fallbackStream = { flow { awaitCancellation() } },
                onAccumulatedText = {}
            )
            fail("Expected TimeoutCancellationException")
        } catch (_: TimeoutCancellationException) {
            // Expected
        }
    }

    @Test
    fun defaultConstants_matchChatLatencySpec() {
        assertEquals("gemini-3.5-flash-lite", CHAT_PRIMARY_MODEL)
        assertEquals("gemini-4-hydrogen", CHAT_FALLBACK_MODEL)
        assertEquals(2048, CHAT_MAX_OUTPUT_TOKENS)
        assertEquals(6, CHAT_HISTORY_LIMIT)
        assertEquals(8_000L, DEFAULT_CHAT_FIRST_TEXT_TIMEOUT_MS)
    }

    @Test
    fun selectChatHistoryWindow_keepsLastSixValidMessages() {
        val history = (1..10).map { i ->
            ChatMessage(id = "m$i", isFromUser = i % 2 == 1, text = "msg $i")
        } + listOf(
            ChatMessage(id = "err", isFromUser = false, text = "failed", isError = true),
            ChatMessage(id = "blank", isFromUser = false, text = "   ")
        )

        val selected = selectChatHistoryWindow(history)
        assertEquals(6, selected.size)
        assertEquals(listOf("m5", "m6", "m7", "m8", "m9", "m10"), selected.map { it.id })
    }
}
