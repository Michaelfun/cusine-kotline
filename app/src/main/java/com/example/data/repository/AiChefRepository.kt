package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.ai.AiChefErrorMapper
import com.example.data.ai.AiRecipeError
import com.example.data.ai.AiRecipeResult
import com.example.data.ai.AiRecipeValidator
import com.example.data.ai.CHAT_FALLBACK_MODEL
import com.example.data.ai.CHAT_MAX_OUTPUT_TOKENS
import com.example.data.ai.CHAT_PRIMARY_MODEL
import com.example.data.ai.ChatStreamRunner
import com.example.data.ai.DEFAULT_CHAT_FALLBACK_TIMEOUT_MS
import com.example.data.ai.DEFAULT_CHAT_FIRST_TEXT_TIMEOUT_MS
import com.example.data.ai.selectChatHistoryWindow
import com.example.data.db.ChatMessageEntity
import com.example.data.db.ChatSessionEntity
import com.example.data.db.CuisineDao
import com.example.data.matching.RecipeMatcher
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSessionSummary
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
- Answer simple questions in 2 to 4 sentences; give full steps only when asked for a recipe.
- Give clear, concise, practical cooking instructions and substitutions.
- Keep responses friendly, structured with short bullet points when listing options, and easy to scan while cooking at the stove.
- Always strictly honor any dietary requirements listed in the prompt context (Halal, Vegetarian, Vegan, Gluten-Free). Never suggest forbidden ingredients or dishes.
- When suggesting a recipe or substitution, include a brief reminder to double-check ingredient labels for allergens.
- Never return raw JSON code blocks in conversational chat; write warmly like an experienced chef standing beside them.
- When helpful, mention a brief cook time and practical tip.
"""

private const val STRUCTURED_RECIPE_SYSTEM_PROMPT = """
You are Chef AI, a warm, expert chef creating one practical home-cooked recipe using the user's pantry ingredients (plus minimal basic pantry staples like salt, water, and cooking oil when needed).
Rules:
- Favor common household ingredients and clear, simple steps (East African and global comfort food style).
- STRICTLY obey every dietary requirement provided (Halal, Vegetarian, Vegan, Gluten-Free). NEVER include any forbidden ingredient in the title, description, ingredients, or cooking steps.
- Only list dietaryTags that the recipe genuinely satisfies.
- Return realistic totalTimeMinutes, difficulty (Easy, Medium, or Hard), and nutritionEstimate.
"""

private val structuredRecipeSchema = Schema.obj(
    properties = mapOf(
        "title" to Schema.string(description = "Concise recipe title"),
        "description" to Schema.string(description = "1-2 sentence appetizing summary"),
        "ingredients" to Schema.array(
            items = Schema.obj(
                properties = mapOf(
                    "name" to Schema.string(description = "Ingredient name"),
                    "quantity" to Schema.string(description = "Measured quantity"),
                    "optional" to Schema.boolean(description = "True if ingredient is optional")
                )
            ),
            description = "List of ingredients"
        ),
        "steps" to Schema.array(
            items = Schema.obj(
                properties = mapOf(
                    "order" to Schema.integer(description = "1-based step order"),
                    "instruction" to Schema.string(description = "Clear cooking instruction"),
                    "minutes" to Schema.integer(description = "Approximate minutes for this step")
                )
            ),
            description = "Ordered cooking steps"
        ),
        "totalTimeMinutes" to Schema.integer(description = "Total cooking and prep time in minutes"),
        "difficulty" to Schema.enumeration(
            values = listOf("Easy", "Medium", "Hard"),
            description = "Difficulty level"
        ),
        "dietaryTags" to Schema.array(
            items = Schema.string(),
            description = "Applicable tags such as Halal, Vegetarian, Vegan, Gluten-Free, Low Carb, High Protein"
        ),
        "nutritionEstimate" to Schema.obj(
            properties = mapOf(
                "calories" to Schema.integer(description = "Estimated calories per serving"),
                "protein" to Schema.string(description = "Estimated protein, e.g. 24g"),
                "carbs" to Schema.string(description = "Estimated carbs, e.g. 38g"),
                "fat" to Schema.string(description = "Estimated fat, e.g. 14g")
            )
        )
    )
)

class AiChefRepository(private val dao: CuisineDao) {

    val sessions: Flow<List<ChatSessionSummary>> = dao.observeChatSessions().map { entities ->
        entities.map {
            ChatSessionSummary(
                id = it.id,
                title = it.title,
                createdAtMillis = it.createdAtMillis,
                updatedAtMillis = it.updatedAtMillis
            )
        }
    }

    private fun ChatMessageEntity.toDomain(): ChatMessage = ChatMessage(
        id = id,
        isFromUser = isFromUser,
        text = text,
        timestampMillis = timestampMillis,
        suggestedRecipeId = suggestedRecipeId,
        suggestedRecipeTitle = suggestedRecipeTitle,
        suggestedRecipeMeta = suggestedRecipeMeta,
        suggestedRecipeImageKey = suggestedRecipeImageKey,
        sessionId = sessionId
    )

    private fun ChatMessage.toEntity(targetSessionId: String): ChatMessageEntity = ChatMessageEntity(
        id = id,
        isFromUser = isFromUser,
        text = text,
        timestampMillis = timestampMillis,
        suggestedRecipeId = suggestedRecipeId,
        suggestedRecipeTitle = suggestedRecipeTitle,
        suggestedRecipeMeta = suggestedRecipeMeta,
        suggestedRecipeImageKey = suggestedRecipeImageKey,
        sessionId = targetSessionId
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(CHEF_SYSTEM_PROMPT.trimIndent()) },
            generationConfig = generationConfig {
                maxOutputTokens = CHAT_MAX_OUTPUT_TOKENS
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createRecipeModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(STRUCTURED_RECIPE_SYSTEM_PROMPT.trimIndent()) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = structuredRecipeSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = CHAT_PRIMARY_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val fallbackModel by lazy {
        createModel(modelName = CHAT_FALLBACK_MODEL, level = ThinkingLevel.LOW)
    }

    private val primaryRecipeModel by lazy {
        createRecipeModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackRecipeModel by lazy {
        createRecipeModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun getSessionMessages(sessionId: String): List<ChatMessage> {
        return dao.getChatMessagesForSession(sessionId).map { it.toDomain() }
    }

    suspend fun ensureSessionAndPersistUserMessage(
        sessionId: String,
        title: String,
        message: ChatMessage
    ) {
        dao.insertChatSessionIgnore(
            ChatSessionEntity(
                id = sessionId,
                title = title,
                createdAtMillis = message.timestampMillis,
                updatedAtMillis = message.timestampMillis
            )
        )
        dao.updateChatSessionTimestamp(sessionId, message.timestampMillis)
        dao.insertChatMessage(message.toEntity(sessionId))
    }

    suspend fun persistReplyIfSessionExists(
        sessionId: String,
        message: ChatMessage
    ): Boolean {
        if (!dao.chatSessionExists(sessionId)) return false
        dao.insertChatMessage(message.toEntity(sessionId))
        dao.updateChatSessionTimestamp(sessionId, message.timestampMillis)
        return true
    }

    suspend fun deleteSession(sessionId: String) {
        dao.deleteSessionWithMessages(sessionId)
    }

    suspend fun clearHistory() {
        dao.clearAllChatHistory()
    }

    suspend fun sendChefMessageStreaming(
        history: List<ChatMessage>,
        userPrompt: String,
        activeRecipeContext: String?,
        dietaryPreferences: Set<String> = emptySet(),
        onChunk: (String) -> Unit
    ): String {
        val sdkHistory = selectChatHistoryWindow(history).map { msg ->
            content(role = if (msg.isFromUser) "user" else "model") {
                text(msg.text)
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

        val runner = ChatStreamRunner(
            firstTextTimeoutMs = DEFAULT_CHAT_FIRST_TEXT_TIMEOUT_MS,
            fallbackTimeoutMs = DEFAULT_CHAT_FALLBACK_TIMEOUT_MS,
            isTransientFailure = ::isTransientAiFailure,
            onFallback = { reason, error ->
                if (error != null) {
                    Log.w(TAG, "Chat primary model hit $reason; falling back to $CHAT_FALLBACK_MODEL", error)
                } else {
                    Log.w(TAG, "Chat primary model hit $reason after ${DEFAULT_CHAT_FIRST_TEXT_TIMEOUT_MS}ms; falling back to $CHAT_FALLBACK_MODEL")
                }
            }
        )

        val outcome = runner.run(
            primaryStream = {
                primaryModel.startChat(history = sdkHistory)
                    .sendMessageStream(enrichedPrompt)
                    .map { it.text }
            },
            fallbackStream = {
                fallbackModel.startChat(history = sdkHistory)
                    .sendMessageStream(enrichedPrompt)
                    .map { it.text }
            },
            onAccumulatedText = onChunk
        )

        if (BuildConfig.DEBUG) {
            val modelUsed = if (outcome.usedFallback) CHAT_FALLBACK_MODEL else CHAT_PRIMARY_MODEL
            val ttftLabel = outcome.timeToFirstTextMs?.let { "${it}ms" } ?: "none"
            Log.d(
                TAG,
                "Chef chat timing: model=$modelUsed fallback=${outcome.usedFallback} " +
                    "ttft=$ttftLabel total=${outcome.totalTimeMs}ms chars=${outcome.text.length}"
            )
        }

        return outcome.text
    }

    suspend fun generateStructuredRecipe(
        ingredients: List<String>,
        dietaryPreferences: Set<String>,
        favoriteCuisines: Set<String>,
        skillLevel: String
    ): AiRecipeResult {
        val cleanedIngredients = ingredients.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanedIngredients.isEmpty()) {
            return AiRecipeResult.Failure(
                AiRecipeError.Generic("Add at least one pantry ingredient first.")
            )
        }

        val strictDietary = RecipeMatcher.activeHardDietaryFilters(dietaryPreferences)
            .sorted()
            .map { tag ->
                when (tag) {
                    "gluten-free" -> "Gluten-Free"
                    else -> tag.replaceFirstChar { it.uppercase() }
                }
            }
        val nutritionPrefs = RecipeMatcher.activeNutritionPreferences(dietaryPreferences)
            .sorted()
            .map { tag ->
                when (tag) {
                    "low carb" -> "Low Carb"
                    "high protein" -> "High Protein"
                    else -> tag
                }
            }

        val prompt = buildString {
            appendLine("Create one delicious, practical home recipe using these pantry ingredients:")
            appendLine(cleanedIngredients.joinToString(", "))
            if (strictDietary.isNotEmpty()) {
                appendLine("STRICT DIETARY REQUIREMENTS (MUST NOT violate in ingredients or steps): ${strictDietary.joinToString(", ")}")
            }
            if (nutritionPrefs.isNotEmpty()) {
                appendLine("Nutrition goals (prefer if natural): ${nutritionPrefs.joinToString(", ")}")
            }
            if (favoriteCuisines.isNotEmpty()) {
                appendLine("Preferred cuisines (if natural): ${favoriteCuisines.sorted().joinToString(", ")}")
            }
            if (skillLevel.isNotBlank()) {
                appendLine("Cook skill level: $skillLevel")
            }
            appendLine("Keep extra ingredients to common pantry basics (salt, pepper, oil, water). Mark optional extras clearly.")
        }

        return try {
            val rawJson = runWithFallback(
                primary = primaryRecipeModel,
                fallback = fallbackRecipeModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                AiRecipeResult.Failure(AiRecipeError.InvalidResponse())
            } else {
                AiRecipeValidator.parseAndValidate(rawJson, dietaryPreferences)
            }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.e(TAG, "Structured recipe generation timed out", e)
                AiRecipeResult.Failure(AiRecipeError.Timeout())
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Structured recipe generation failed", e)
            AiRecipeResult.Failure(AiChefErrorMapper.mapException(e))
        }
    }
}
