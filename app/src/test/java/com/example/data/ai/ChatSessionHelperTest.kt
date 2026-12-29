package com.example.data.ai

import com.example.data.model.ChatMessage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class ChatSessionHelperTest {

    private class FakeChatStorage : ChatSessionStorage {
        val sessions = linkedMapOf<String, String>() // id -> title
        val messagesBySession = mutableMapOf<String, MutableList<ChatMessage>>()

        override suspend fun loadMessages(sessionId: String): List<ChatMessage> =
            messagesBySession[sessionId]?.toList().orEmpty()

        override suspend fun saveUserMessage(sessionId: String, title: String, message: ChatMessage) {
            sessions.putIfAbsent(sessionId, title)
            messagesBySession.getOrPut(sessionId) { mutableListOf() }.add(message)
        }

        override suspend fun saveAssistantReplyIfSessionExists(
            sessionId: String,
            message: ChatMessage
        ): Boolean {
            if (sessionId !in sessions) return false
            messagesBySession.getOrPut(sessionId) { mutableListOf() }.add(message)
            return true
        }

        override suspend fun deleteSession(sessionId: String) {
            sessions.remove(sessionId)
            messagesBySession.remove(sessionId)
        }

        override suspend fun clearAll() {
            sessions.clear()
            messagesBySession.clear()
        }
    }

    private fun sequentialIds(prefix: String = "id"): () -> String {
        var next = 0
        return { "${prefix}-${++next}" }
    }

    @Test
    fun deriveChatTitle_collapsesWhitespaceAndCapsLength() {
        assertEquals(
            "How do I cook soft chapati?",
            deriveChatTitle("  How do I\n  cook soft chapati?  ")
        )
        assertEquals("New chat", deriveChatTitle("   \n\t  "))
        val longTitle = deriveChatTitle("a".repeat(120), maxChars = 40)
        assertEquals(40, longTitle.length)
        assertTrue(longTitle.endsWith("…"))
    }

    @Test
    fun formatChatSessionDate_handlesTodayYesterdaySameYearAndPreviousYear() {
        val tz = TimeZone.getTimeZone("UTC")
        val locale = Locale.US
        val now = Calendar.getInstance(tz, locale).apply {
            set(2026, Calendar.DECEMBER, 28, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val today = now - 3_600_000L
        val yesterday = Calendar.getInstance(tz, locale).apply {
            set(2026, Calendar.DECEMBER, 27, 23, 30, 0)
        }.timeInMillis
        val sameYear = Calendar.getInstance(tz, locale).apply {
            set(2026, Calendar.NOVEMBER, 14, 10, 0, 0)
        }.timeInMillis
        val priorYear = Calendar.getInstance(tz, locale).apply {
            set(2025, Calendar.DECEMBER, 31, 20, 0, 0)
        }.timeInMillis

        assertEquals("Today", formatChatSessionDate(today, now, tz, locale))
        assertEquals("Yesterday", formatChatSessionDate(yesterday, now, tz, locale))
        assertEquals("Nov 14", formatChatSessionDate(sameYear, now, tz, locale))
        assertEquals("Dec 31, 2025", formatChatSessionDate(priorYear, now, tz, locale))
    }

    @Test
    fun startNewChat_startsEmptyWithoutSavingEmptySessions() = runBlocking {
        val storage = FakeChatStorage()
        val controller = ChatSessionController(storage = storage, idGenerator = sequentialIds())

        val firstId = controller.state.value.currentSessionId
        assertTrue(controller.state.value.messages.isEmpty())

        controller.startNewChat()
        val secondId = controller.state.value.currentSessionId
        assertTrue(firstId != secondId)
        assertTrue(controller.state.value.messages.isEmpty())
        assertTrue("Empty chats must never be persisted", storage.sessions.isEmpty())
    }

    @Test
    fun inFlightReply_savedToOriginSessionEvenAfterStartingNewChat() = runBlocking {
        val storage = FakeChatStorage()
        val controller = ChatSessionController(storage = storage, idGenerator = sequentialIds())
        val sessionA = controller.state.value.currentSessionId
        val releaseStreamA = CompletableDeferred<Unit>()
        val startedStreamA = CompletableDeferred<Unit>()

        controller.sendMessage(this, "Best beans spice?") { _, _, _, onChunk ->
            startedStreamA.complete(Unit)
            onChunk("Try cumin ")
            releaseStreamA.await()
            "Try cumin and coriander."
        }

        startedStreamA.await()
        assertTrue(controller.state.value.isGenerating)

        // Start a brand-new chat while session A is still streaming
        controller.startNewChat()
        val sessionB = controller.state.value.currentSessionId
        assertTrue(sessionB != sessionA)
        assertTrue(controller.state.value.messages.isEmpty())
        assertFalse(controller.state.value.isGenerating)
        assertTrue(sessionA in controller.state.value.inFlightSessionIds)

        // Finish session A's reply
        releaseStreamA.complete(Unit)
        // Allow coroutine completion inside runBlocking
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()

        // Session B must remain completely clean and empty
        assertTrue(controller.state.value.messages.isEmpty())
        assertFalse(controller.state.value.isGenerating)

        // Session A must have both the user message and the completed AI reply saved under session A
        val savedA = storage.loadMessages(sessionA)
        assertEquals(2, savedA.size)
        assertEquals("Best beans spice?", savedA[0].text)
        assertEquals(sessionA, savedA[0].sessionId)
        assertEquals("Try cumin and coriander.", savedA[1].text)
        assertEquals(sessionA, savedA[1].sessionId)
        assertEquals("Best beans spice?", storage.sessions[sessionA])
        assertFalse("Session B must not be saved while empty", sessionB in storage.sessions)
    }

    @Test
    fun reopeningSession_usesOnlyThatSessionsMessagesAsContextAndKeepsOriginalTitle() = runBlocking {
        val storage = FakeChatStorage()
        val controller = ChatSessionController(storage = storage, idGenerator = sequentialIds())
        val sessionA = controller.state.value.currentSessionId

        controller.sendMessage(this, "How to cook rice?") { _, _, _, _ -> "Rinse and simmer." }
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()

        controller.startNewChat()
        val sessionB = controller.state.value.currentSessionId
        controller.sendMessage(this, "Substitute for butter?") { _, _, _, _ -> "Use olive oil." }
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()

        // Reopen session A and send follow-up; AI context must contain ONLY session A's turns
        controller.openSession(sessionA)
        var capturedHistory: List<ChatMessage> = emptyList()
        controller.sendMessage(this, "How long to rest?") { history, _, _, _ ->
            capturedHistory = history
            "Rest 5 minutes."
        }
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()

        assertEquals(listOf("How to cook rice?", "Rinse and simmer."), capturedHistory.map { it.text })
        assertTrue(capturedHistory.all { it.sessionId == sessionA })
        assertEquals("How to cook rice?", storage.sessions[sessionA])
        assertEquals("Substitute for butter?", storage.sessions[sessionB])
    }

    @Test
    fun reopeningInFlightSession_showsLiveStreamingBubble() = runBlocking {
        val storage = FakeChatStorage()
        val controller = ChatSessionController(storage = storage, idGenerator = sequentialIds())
        val sessionA = controller.state.value.currentSessionId
        val releaseStreamA = CompletableDeferred<Unit>()
        val startedStreamA = CompletableDeferred<Unit>()

        controller.sendMessage(this, "Quick breakfast?") { _, _, _, onChunk ->
            onChunk("Try eggs ")
            startedStreamA.complete(Unit)
            releaseStreamA.await()
            "Try eggs on toast."
        }
        startedStreamA.await()

        // Leave to a new chat, then reopen session A while still streaming
        controller.startNewChat()
        controller.openSession(sessionA)

        assertTrue(controller.state.value.isGenerating)
        val liveMsgs = controller.state.value.messages
        assertEquals(2, liveMsgs.size)
        assertEquals("Quick breakfast?", liveMsgs[0].text)
        assertEquals("Try eggs ", liveMsgs[1].text)
        assertTrue(liveMsgs[1].isStreaming)

        releaseStreamA.complete(Unit)
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()
    }

    @Test
    fun deletingSessionWhileStreaming_doesNotResurrectGhostMessage() = runBlocking {
        val storage = FakeChatStorage()
        val controller = ChatSessionController(storage = storage, idGenerator = sequentialIds())
        val sessionA = controller.state.value.currentSessionId
        val releaseStreamA = CompletableDeferred<Unit>()
        val startedStreamA = CompletableDeferred<Unit>()

        controller.sendMessage(this, "Delete me soon") { _, _, _, _ ->
            startedStreamA.complete(Unit)
            releaseStreamA.await()
            "Should never be saved."
        }
        startedStreamA.await()

        controller.deleteSession(this, sessionA)
        releaseStreamA.complete(Unit)
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()

        assertFalse(sessionA in storage.sessions)
        assertTrue(storage.loadMessages(sessionA).isEmpty())
        assertTrue(controller.state.value.messages.isEmpty())
    }

    @Test
    fun deleteOneAndDeleteAll_workIndependently() = runBlocking {
        val storage = FakeChatStorage()
        val controller = ChatSessionController(storage = storage, idGenerator = sequentialIds())

        val s1 = controller.state.value.currentSessionId
        controller.sendMessage(this, "First chat") { _, _, _, _ -> "Reply 1" }
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()

        controller.startNewChat()
        val s2 = controller.state.value.currentSessionId
        controller.sendMessage(this, "Second chat") { _, _, _, _ -> "Reply 2" }
        kotlinx.coroutines.yield()
        kotlinx.coroutines.yield()

        controller.deleteSession(this, s1)
        kotlinx.coroutines.yield()
        assertFalse(s1 in storage.sessions)
        assertTrue(s2 in storage.sessions)

        controller.deleteAllSessions(this)
        kotlinx.coroutines.yield()
        assertTrue(storage.sessions.isEmpty())
        assertTrue(controller.state.value.messages.isEmpty())
    }
}
