package com.example.data.ai

import kotlinx.serialization.Serializable

/**
 * Structured AI recipe matching cuisine_master_context_v4.md Section 5:
 * title, description, ingredients (name, quantity, optional), steps (order, instruction, minutes),
 * total time, difficulty, dietary tags, nutrition estimate.
 */
@Serializable
data class AiRecipeIngredient(
    val name: String,
    val quantity: String,
    val optional: Boolean = false
)

@Serializable
data class AiRecipeStep(
    val order: Int,
    val instruction: String,
    val minutes: Int
)

@Serializable
data class AiNutritionEstimate(
    val calories: Int,
    val protein: String,
    val carbs: String,
    val fat: String
)

@Serializable
data class AiRecipe(
    val title: String,
    val description: String,
    val ingredients: List<AiRecipeIngredient>,
    val steps: List<AiRecipeStep>,
    val totalTimeMinutes: Int,
    val difficulty: String,
    val dietaryTags: List<String>,
    val nutritionEstimate: AiNutritionEstimate
)

sealed class AiRecipeError(open val userMessage: String) {
    data class Offline(
        override val userMessage: String = "You're offline right now. Connect to the internet to generate a custom recipe, or browse saved recipes offline."
    ) : AiRecipeError(userMessage)

    data class Timeout(
        override val userMessage: String = "Chef AI took too long to reply. Please try again in a moment."
    ) : AiRecipeError(userMessage)

    data class QuotaExceeded(
        override val userMessage: String = "Chef AI is busy right now (rate limit reached). Please wait a minute and try again."
    ) : AiRecipeError(userMessage)

    data class ServiceUnavailable(
        override val userMessage: String = "Chef AI is temporarily unavailable. Please try again shortly."
    ) : AiRecipeError(userMessage)

    data class InvalidResponse(
        override val userMessage: String = "Chef AI sent back an incomplete recipe we couldn't verify. Please try again."
    ) : AiRecipeError(userMessage)

    data class DietaryConflict(
        val filterName: String,
        val matchedTerm: String,
        override val userMessage: String = "We hid that recipe because it mentioned \"$matchedTerm\", which conflicts with your $filterName setting. Try again or adjust your ingredients."
    ) : AiRecipeError(userMessage)

    data class Generic(
        override val userMessage: String = "We couldn't generate a recipe right now. Please try again."
    ) : AiRecipeError(userMessage)
}

sealed interface AiRecipeResult {
    data class Success(val recipe: AiRecipe) : AiRecipeResult
    data class Failure(val error: AiRecipeError) : AiRecipeResult
}

sealed interface AiRecipeUiState {
    data object Idle : AiRecipeUiState
    data class Loading(val ingredients: List<String>) : AiRecipeUiState
    data class Ready(val recipe: AiRecipe) : AiRecipeUiState
    data class Error(val error: AiRecipeError, val ingredients: List<String>) : AiRecipeUiState
}
