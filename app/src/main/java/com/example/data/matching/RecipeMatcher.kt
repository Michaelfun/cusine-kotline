package com.example.data.matching

import com.example.data.model.Recipe

/**
 * Pure Kotlin matching engine implementing cuisine_master_context_v4.md Section 4:
 * 1. Normalize ingredient names cleanly with word-boundary token matching
 *    (so "egg" never matches "eggplant").
 * 2. Hard-filter out recipes that break ANY selected dietary requirement:
 *    Halal, Vegetarian, Vegan, Gluten-Free. Unknown/legacy tags (e.g. "Gluten-tolerant")
 *    are ignored safely.
 * 3. score = ingredient_match * 0.6 + cuisine_preference * 0.2 + nutrition_preference * 0.2
 *    (Low Carb, High Protein).
 * 4. Keep only results with score >= 0.55f and at least one matched ingredient.
 */
object RecipeMatcher {
    const val MIN_MATCH_SCORE = 0.55f

    private val HARD_DIETARY_FILTERS = setOf(
        "halal",
        "vegetarian",
        "vegan",
        "gluten-free"
    )

    private val NUTRITION_PREFERENCES = setOf(
        "low carb",
        "high protein"
    )

    private val SYNONYM_MAP = mapOf(
        "heavy cream" to "cream",
        "whipping cream" to "cream",
        "chili" to "chilli",
        "chilies" to "chilli",
        "chillies" to "chilli",
        "chiles" to "chilli",
        "chile" to "chilli",
        "tomatoes" to "tomato",
        "potatoes" to "potato",
        "onions" to "onion",
        "eggs" to "egg",
        "chickpeas" to "chickpea",
        "berries" to "berry",
        "leaves" to "leaf",
        "cloves" to "clove"
    )

    /**
     * Returns only recognized strict dietary filters (Halal, Vegetarian, Vegan, Gluten-Free),
     * ignoring legacy or unknown values such as "Gluten-tolerant".
     */
    fun activeHardDietaryFilters(dietaryPreferences: Set<String>): Set<String> =
        dietaryPreferences
            .map { it.trim().lowercase() }
            .filter { it in HARD_DIETARY_FILTERS }
            .toSet()

    /**
     * Returns only recognized nutrition preferences (Low Carb, High Protein).
     */
    fun activeNutritionPreferences(dietaryPreferences: Set<String>): Set<String> =
        dietaryPreferences
            .map { it.trim().lowercase() }
            .filter { it in NUTRITION_PREFERENCES }
            .toSet()

    /**
     * Hard filter check: returns true only if the recipe satisfies EVERY active strict dietary filter.
     */
    fun satisfiesHardDietaryFilters(
        recipe: Recipe,
        dietaryPreferences: Set<String>
    ): Boolean {
        val required = activeHardDietaryFilters(dietaryPreferences)
        if (required.isEmpty()) return true
        val recipeTags = recipe.dietaryTags.map { it.trim().lowercase() }.toSet()
        return required.all { it in recipeTags }
    }

    /**
     * Filters any recipe list (recommendations, explorer, pantry) by strict dietary requirements.
     */
    fun filterByHardDietary(
        recipes: List<Recipe>,
        dietaryPreferences: Set<String>
    ): List<Recipe> {
        val required = activeHardDietaryFilters(dietaryPreferences)
        if (required.isEmpty()) return recipes
        return recipes.filter { satisfiesHardDietaryFilters(it, required) }
    }

    /**
     * Normalizes an ingredient string to lowercase space-separated singular word tokens.
     */
    fun normalizeIngredient(raw: String): String {
        val cleaned = raw
            .trim()
            .lowercase()
            .replace('-', ' ')
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (cleaned.isEmpty()) return ""

        SYNONYM_MAP[cleaned]?.let { return it }

        return cleaned
            .split(' ')
            .filter { it.isNotEmpty() }
            .joinToString(" ") { normalizeToken(it) }
    }

    private fun normalizeToken(token: String): String {
        SYNONYM_MAP[token]?.let { return it }
        return when {
            token == "maize" -> "maize"
            token.endsWith("ies") && token.length > 4 -> token.dropLast(3) + "y"
            token.endsWith("oes") && token.length > 4 -> token.dropLast(2)
            token.endsWith("es") && token.length > 4 &&
                !token.endsWith("cheese") &&
                !token.endsWith("rice") &&
                !token.endsWith("sauce") -> token.dropLast(2)
            token.endsWith("s") && token.length > 3 &&
                !token.endsWith("ss") &&
                token != "cuscus" &&
                token != "couscous" &&
                token != "hummus" -> token.dropLast(1)
            else -> token
        }
    }

    /**
     * Whole-word token match so "egg" matches "egg", "eggs", or "boiled egg",
     * while NEVER matching "eggplant".
     */
    fun ingredientsMatch(pantryNormalized: String, recipeIngredientNormalized: String): Boolean {
        if (pantryNormalized.isEmpty() || recipeIngredientNormalized.isEmpty()) return false
        if (pantryNormalized == recipeIngredientNormalized) return true

        val pantryTokens = pantryNormalized.split(' ').filter { it.isNotEmpty() }
        val recipeTokens = recipeIngredientNormalized.split(' ').filter { it.isNotEmpty() }
        if (pantryTokens.isEmpty() || recipeTokens.isEmpty()) return false

        // All words in the pantry query must appear as whole tokens in the recipe ingredient
        // (e.g. pantry "tomato" matches "cherry tomato", pantry "coconut milk" matches "thick coconut milk",
        // but "egg" does NOT match "eggplant" and "corn" does NOT match "peppercorn").
        return pantryTokens.all { it in recipeTokens }
    }

    /**
     * Applies dietary hard filters, calculates the v4 weighted score, enforces the 0.55 cut-off,
     * and returns matches ordered by highest score then matched ingredient count.
     */
    fun rankRecipesByPantry(
        allRecipes: List<Recipe>,
        pantryNames: List<String>,
        favoriteCuisines: Set<String>,
        dietaryPreferences: Set<String>
    ): List<Recipe> {
        val normalizedPantry = pantryNames
            .map { normalizeIngredient(it) }
            .filter { it.isNotEmpty() }
            .toSet()
        if (normalizedPantry.isEmpty()) return emptyList()

        val activeCuisines = favoriteCuisines
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()
        val activeNutrition = activeNutritionPreferences(dietaryPreferences)

        return filterByHardDietary(allRecipes, dietaryPreferences).mapNotNull { recipe ->
            val matchCount = recipe.ingredients.count { ingredient ->
                val ingNorm = normalizeIngredient(
                    ingredient.normalizedName.ifBlank { ingredient.name }
                )
                normalizedPantry.any { p -> ingredientsMatch(p, ingNorm) }
            }
            if (matchCount == 0 || recipe.ingredients.isEmpty()) return@mapNotNull null

            val ingredientMatch = (matchCount.toFloat() / recipe.ingredients.size.toFloat())
                .coerceIn(0f, 1f)

            val cuisineScore = when {
                activeCuisines.isEmpty() -> 0.5f
                recipe.cuisine.trim().lowercase() in activeCuisines -> 1.0f
                else -> 0.0f
            }

            val recipeTagsLower = recipe.dietaryTags.map { it.trim().lowercase() }.toSet()
            val nutritionScore = when {
                activeNutrition.isEmpty() -> 0.5f
                else -> {
                    val matchedNutrition = activeNutrition.count { it in recipeTagsLower }
                    matchedNutrition.toFloat() / activeNutrition.size.toFloat()
                }
            }

            val weightedScore =
                (ingredientMatch * 0.6f) +
                    (cuisineScore * 0.2f) +
                    (nutritionScore * 0.2f)

            if (weightedScore >= MIN_MATCH_SCORE) {
                recipe.copy(
                    matchScore = weightedScore,
                    matchedIngredientsCount = matchCount
                )
            } else {
                null
            }
        }.sortedWith(
            compareByDescending<Recipe> { it.matchScore }
                .thenByDescending { it.matchedIngredientsCount }
        )
    }
}
