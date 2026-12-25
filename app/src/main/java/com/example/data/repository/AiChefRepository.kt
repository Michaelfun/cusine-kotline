package com.example.data.repository

import android.util.Log
import com.example.data.db.ChatMessageEntity
import com.example.data.db.CuisineDao
import com.example.data.model.ChatMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout

private const val TAG = "AiChefRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val CHEF_SYSTEM_PROMPT = """
You are Chef AI, the warm, expert personal chef assistant inside the Cuisine cooking app.
Your job is to help users cook real, delicious meals using available household ingredients, with special mastery of East African (Swahili, Kenyan) and global comfort cuisines.

Rules:
- Prefer common household ingredients; avoid exotic ingredients unless requested.
- Give clear, concise, practical cooking instructions and substitutions.
- Keep responses friendly, structured with short bullet points when listing options, and easy to scan while cooking at the stove.
- Always strictly honor any dietary requirements listed in the prompt context (Halal, Vegetarian, Vegan, Gluten-Free). Never suggest forbidden ingredients or dishes.
- When suggesting a recipe or substitution, include a brief reminder to double-check ingredient labels for allergens.
- Never return raw JSON code blocks in conversational chat; write warmly like an experienced chef standing beside them.
- When helpful, mention a brief cook time and practical tip.
"""

class AiChefRepository(private val dao: CuisineDao) {

    val messages: Flow<List<ChatMessage>> = dao.observeChatMessages().map { entities ->
        entities.map {
            ChatMessage(
                id = it.id,
                isFromUser = it.isFromUser,
                text = it.text,
                timestampMillis = it.timestampMillis,
                suggestedRecipeId = it.suggestedRecipeId,
                suggestedRecipeTitle = it.suggestedRecipeTitle,
                suggestedRecipeMeta = it.suggestedRecipeMeta,
                suggestedRecipeImageKey = it.suggestedRecipeImageKey
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(CHEF_SYSTEM_PROMPT.trimIndent()) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun persistMessage(message: ChatMessage) {
        dao.insertChatMessage(
            ChatMessageEntity(
                id = message.id,
                isFromUser = message.isFromUser,
                text = message.text,
                timestampMillis = message.timestampMillis,
                suggestedRecipeId = message.suggestedRecipeId,
                suggestedRecipeTitle = message.suggestedRecipeTitle,
                suggestedRecipeMeta = message.suggestedRecipeMeta,
                suggestedRecipeImageKey = message.suggestedRecipeImageKey
            )
        )
    }

    suspend fun clearHistory() {
        dao.clearChatMessages()
    }

    suspend fun sendChefMessageStreaming(
        history: List<ChatMessage>,
        userPrompt: String,
        activeRecipeContext: String?,
        dietaryPreferences: Set<String> = emptySet(),
        onChunk: (String) -> Unit
    ): String {
        val sdkHistory = mutableListOf<Content>()
        history.takeLast(10).forEach { msg ->
            if (!msg.isError && msg.text.isNotBlank()) {
                sdkHistory.add(
                    content(role = if (msg.isFromUser) "user" else "model") {
                        text(msg.text)
                    }
                )
            }
        }

        val strictDietary = com.example.data.matching.RecipeMatcher.activeHardDietaryFilters(dietaryPreferences)
            .sorted()
            .map { tag ->
                when (tag) {
                    "gluten-free" -> "Gluten-Free"
                    else -> tag.replaceFirstChar { it.uppercase() }
                }
            }
        val nutritionPrefs = com.example.data.matching.RecipeMatcher.activeNutritionPreferences(dietaryPreferences)
            .sorted()
            .map { tag ->
                when (tag) {
                    "low carb" -> "Low Carb"
                    "high protein" -> "High Protein"
                    else -> tag
                }
            }

        val contextLines = buildList {
            if (!activeRecipeContext.isNullOrBlank()) {
                add("User is viewing recipe: \"$activeRecipeContext\"")
            }
            if (strictDietary.isNotEmpty()) {
                add("STRICT DIETARY REQUIREMENTS (never violate): ${strictDietary.joinToString(", ")}")
            }
            if (nutritionPrefs.isNotEmpty()) {
                add("Nutrition preferences: ${nutritionPrefs.joinToString(", ")}")
            }
        }

        val enrichedPrompt = if (contextLines.isNotEmpty()) {
            "[Context: ${contextLines.joinToString(" | ")}]\n$userPrompt"
        } else {
            userPrompt
        }

        return runWithFallback { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }
}
