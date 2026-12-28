package com.example.data.matching

import com.example.data.model.Recipe
import com.example.data.model.UserProfile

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
     * Modifiers that turn a base ingredient into a fundamentally different ingredient
     * (e.g. "peanut butter" is not "butter", "coconut milk" is not "milk",
     * "bell pepper" is not "pepper", "sesame oil" is not "oil").
     * Harmless variety/prep words like "cherry" in "cherry tomato" are NOT listed here.
     */
    private val DISTINCT_INGREDIENT_MODIFIERS: Map<String, Set<String>> = mapOf(
        "butter" to setOf(
            "peanut", "almond", "cashew", "hazelnut", "sunflower",
            "sesame", "cocoa", "shea", "apple", "pumpkin", "mango"
        ),
        "milk" to setOf(
            "coconut", "oat", "almond", "soy", "soya", "rice",
            "cashew", "hemp", "pea", "condensed", "evaporated"
        ),
        "pepper" to setOf(
            "bell", "sweet", "chili", "chilli", "jalapeno", "cayenne",
            "serrano", "habanero", "poblano", "ghost", "banana",
            "red", "green", "yellow", "orange", "roasted"
        ),
        "oil" to setOf(
            "sesame", "chili", "chilli", "truffle", "fish", "coconut",
            "peanut", "walnut", "avocado", "flax", "flaxseed", "mustard", "essential"
        ),
        "potato" to setOf("sweet"),
        "cream" to setOf("ice")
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
     * Returns a user-facing summary string when active strict dietary filters hide
     * at least one recipe from the catalog, or null otherwise.
     */
    fun dietaryFilterSummary(
        safeCount: Int,
        totalCount: Int,
        dietaryPreferences: Set<String>
    ): String? {
        if (totalCount <= 0) return null
        if (activeHardDietaryFilters(dietaryPreferences).isEmpty()) return null
        if (safeCount >= totalCount) return null
        return "Showing $safeCount of $totalCount · dietary filters on"
    }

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
            (token.endsWith("ches") ||
                token.endsWith("shes") ||
                token.endsWith("xes") ||
                token.endsWith("zes") ||
                token.endsWith("sses")) && token.length > 4 -> token.dropLast(2)
            token.endsWith("s") && token.length > 3 &&
                !token.endsWith("ss") &&
                token != "cuscus" &&
                token != "couscous" &&
                token != "hummus" -> token.dropLast(1)
            else -> token
        }
    }

    /**
     * Whole-word token match with distinct-ingredient modifier protection:
     * - "egg" matches "egg", "eggs", or "boiled egg", never "eggplant".
     * - "tomato" matches "cherry tomato".
     * - "butter" does NOT match "peanut butter".
     * - "milk" does NOT match "coconut milk".
     * - "pepper" does NOT match "bell pepper".
     * - "oil" does NOT match "sesame oil".
     */
    fun ingredientsMatch(pantryNormalized: String, recipeIngredientNormalized: String): Boolean {
        if (pantryNormalized.isEmpty() || recipeIngredientNormalized.isEmpty()) return false
        if (pantryNormalized == recipeIngredientNormalized) return true

        val pantryTokens = pantryNormalized.split(' ').filter { it.isNotEmpty() }
        val recipeTokens = recipeIngredientNormalized.split(' ').filter { it.isNotEmpty() }
        if (pantryTokens.isEmpty() || recipeTokens.isEmpty()) return false

        val pantryTokenSet = pantryTokens.toSet()
        if (!pantryTokenSet.all { it in recipeTokens }) return false

        val extraRecipeTokens = recipeTokens.toSet() - pantryTokenSet
        val hasDistinctModifier = pantryTokenSet.any { base ->
            val blocked = DISTINCT_INGREDIENT_MODIFIERS[base]
            blocked != null &&
                pantryTokenSet.none { it in blocked } &&
                extraRecipeTokens.any { it in blocked }
        }
        return !hasDistinctModifier
    }

    /**
     * Returns empty until DataStore finishes loading the user's real profile so
     * unfiltered recipes are never shown against an empty default profile.
     */
    fun filterForLoadedProfile(
        allRecipes: List<Recipe>,
        profile: UserProfile?
    ): List<Recipe> =
        if (profile == null) {
            emptyList()
        } else {
            filterByHardDietary(allRecipes, profile.dietaryPreferences)
        }

    /**
     * Returns empty until DataStore finishes loading the user's real profile so
     * pantry matches never run against an empty default profile.
     */
    fun rankByPantryForLoadedProfile(
        allRecipes: List<Recipe>,
        pantryNames: List<String>,
        profile: UserProfile?
    ): List<Recipe> =
        if (profile == null) {
            emptyList()
        } else {
            rankRecipesByPantry(
                allRecipes = allRecipes,
                pantryNames = pantryNames,
                favoriteCuisines = profile.favoriteCuisines,
                dietaryPreferences = profile.dietaryPreferences
            )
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
