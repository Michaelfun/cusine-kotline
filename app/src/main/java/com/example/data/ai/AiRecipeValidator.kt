package com.example.data.ai

import com.example.data.matching.RecipeMatcher
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Pure Kotlin validator for structured AI recipes:
 * 1. Deserializes raw JSON directly (no regex or markdown code fence stripping).
 * 2. Checks every required Section 5 field is present, sensible, and non-empty.
 * 3. Rejects any recipe whose ingredients OR cooking steps conflict with the user's
 *    strict dietary filters (Halal, Vegetarian, Vegan, Gluten-Free).
 */
object AiRecipeValidator {

    private val json = Json {
        ignoreUnknownKeys = false
        isLenient = false
    }

    private val ALLOWED_DIFFICULTIES = mapOf(
        "easy" to "Easy",
        "medium" to "Medium",
        "hard" to "Hard"
    )

    private val MEAT_AND_SEAFOOD_TERMS = listOf(
        "beef", "steak", "pork", "bacon", "ham", "prosciutto", "pancetta",
        "sausage", "salami", "pepperoni", "chorizo", "lard", "gelatin", "gelatine",
        "lamb", "mutton", "goat", "veal", "chicken", "turkey", "duck",
        "fish sauce", "fish", "tilapia", "salmon", "tuna", "cod", "mackerel",
        "shrimp", "prawn", "crab", "lobster", "anchovy", "anchovies",
        "oyster", "squid", "calamari", "clam", "mussel", "scallop", "seafood", "meat"
    )

    private val DAIRY_EGG_HONEY_TERMS = listOf(
        "egg yolk", "egg white", "eggs", "egg",
        "buttermilk", "butter", "ghee", "milk",
        "heavy cream", "whipping cream", "sour cream", "cream cheese", "cream",
        "parmesan", "cheddar", "mozzarella", "feta", "cheese",
        "yoghurt", "yogurt", "whey", "casein",
        "mayonnaise", "mayo", "honey"
    )

    private val HALAL_FORBIDDEN_TERMS = listOf(
        "pork", "bacon", "ham", "prosciutto", "pancetta",
        "lard", "gelatin", "gelatine", "pepperoni", "salami", "chorizo",
        "wine", "beer", "rum", "vodka", "whiskey", "whisky", "brandy",
        "gin", "liquor", "liqueur", "sake", "mirin", "bourbon",
        "champagne", "sherry", "alcohol"
    )

    private val GLUTEN_FORBIDDEN_TERMS = listOf(
        "wheat", "barley", "rye", "spelt", "farro", "couscous", "bulgur",
        "semolina", "durum", "seitan", "malt", "beer", "panko",
        "breadcrumbs", "breadcrumb", "soy sauce",
        "spaghetti", "penne", "fettuccine", "linguine", "macaroni", "pasta",
        "noodles", "noodle", "chapati", "naan", "pita", "tortilla", "bread", "flour"
    )

    private val VEGAN_SAFE_PHRASES = listOf(
        "coconut milk", "oat milk", "almond milk", "soy milk", "soya milk",
        "rice milk", "cashew milk", "hemp milk", "pea milk",
        "peanut butter", "almond butter", "cashew butter", "hazelnut butter",
        "sunflower butter", "cocoa butter", "shea butter", "apple butter",
        "vegan butter", "vegan cheese", "vegan cream", "vegan mayo", "vegan mayonnaise",
        "dairy-free butter", "dairy-free cheese", "dairy-free cream", "dairy-free milk",
        "dairy-free yogurt", "dairy-free yoghurt", "plant-based milk", "coconut cream",
        "butternut", "eggplant"
    )

    private val GLUTEN_FREE_SAFE_PHRASES = listOf(
        "gluten-free soy sauce", "gluten free soy sauce",
        "gluten-free pasta", "gluten free pasta",
        "gluten-free spaghetti", "gluten free spaghetti",
        "gluten-free penne", "gluten free penne",
        "gluten-free noodles", "gluten free noodles",
        "gluten-free noodle", "gluten free noodle",
        "gluten-free bread", "gluten free bread",
        "gluten-free flour", "gluten free flour",
        "gluten-free tortilla", "gluten free tortilla",
        "gluten-free tortillas", "gluten free tortillas",
        "gluten-free breadcrumbs", "gluten free breadcrumbs",
        "gluten-free panko", "gluten free panko",
        "gluten-free beer", "gluten free beer",
        "rice flour", "maize flour", "corn flour", "almond flour",
        "chickpea flour", "coconut flour", "oat flour", "cassava flour",
        "tapioca flour", "buckwheat flour", "sorghum flour", "millet flour",
        "rice noodle", "rice noodles", "glass noodle", "glass noodles",
        "corn tortilla", "corn tortillas", "almond bread", "tamari"
    )

    fun parseAndValidate(
        rawJson: String,
        dietaryPreferences: Set<String>
    ): AiRecipeResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("{") || !trimmed.endsWith("}")) {
            return AiRecipeResult.Failure(AiRecipeError.InvalidResponse())
        }

        val parsed = try {
            json.decodeFromString<AiRecipe>(trimmed)
        } catch (_: SerializationException) {
            return AiRecipeResult.Failure(AiRecipeError.InvalidResponse())
        } catch (_: IllegalArgumentException) {
            return AiRecipeResult.Failure(AiRecipeError.InvalidResponse())
        }

        val normalized = validateStructure(parsed)
            ?: return AiRecipeResult.Failure(AiRecipeError.InvalidResponse())

        val conflict = findStrictDietaryConflict(normalized, dietaryPreferences)
        if (conflict != null) {
            return AiRecipeResult.Failure(conflict)
        }

        return AiRecipeResult.Success(normalized)
    }

    private fun validateStructure(recipe: AiRecipe): AiRecipe? {
        val title = recipe.title.trim()
        val description = recipe.description.trim()
        if (title.isEmpty() || description.isEmpty()) return null
        if (recipe.totalTimeMinutes <= 0) return null

        val difficulty = ALLOWED_DIFFICULTIES[recipe.difficulty.trim().lowercase()] ?: return null

        if (recipe.ingredients.isEmpty()) return null
        val ingredients = recipe.ingredients.map { ing ->
            val name = ing.name.trim()
            val qty = ing.quantity.trim()
            if (name.isEmpty() || qty.isEmpty()) return null
            AiRecipeIngredient(name = name, quantity = qty, optional = ing.optional)
        }

        if (recipe.steps.isEmpty()) return null
        val steps = recipe.steps.map { step ->
            val instruction = step.instruction.trim()
            if (step.order < 1 || step.minutes < 0 || instruction.isEmpty()) return null
            AiRecipeStep(order = step.order, instruction = instruction, minutes = step.minutes)
        }.sortedBy { it.order }

        val nutrition = recipe.nutritionEstimate
        if (nutrition.calories < 0 ||
            nutrition.protein.isBlank() ||
            nutrition.carbs.isBlank() ||
            nutrition.fat.isBlank()
        ) {
            return null
        }

        val cleanTags = recipe.dietaryTags
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        return AiRecipe(
            title = title,
            description = description,
            ingredients = ingredients,
            steps = steps,
            totalTimeMinutes = recipe.totalTimeMinutes,
            difficulty = difficulty,
            dietaryTags = cleanTags,
            nutritionEstimate = AiNutritionEstimate(
                calories = nutrition.calories,
                protein = nutrition.protein.trim(),
                carbs = nutrition.carbs.trim(),
                fat = nutrition.fat.trim()
            )
        )
    }

    fun findStrictDietaryConflict(
        recipe: AiRecipe,
        dietaryPreferences: Set<String>
    ): AiRecipeError.DietaryConflict? {
        val activeFilters = RecipeMatcher.activeHardDietaryFilters(dietaryPreferences)
        if (activeFilters.isEmpty()) return null

        val textsToCheck = buildList {
            add(recipe.title)
            add(recipe.description)
            recipe.ingredients.forEach { add(it.name) }
            recipe.steps.forEach { add(it.instruction) }
        }

        for (filter in activeFilters.sorted()) {
            val (displayName, forbiddenTerms, safePhrases) = when (filter) {
                "vegan" -> Triple(
                    "Vegan",
                    MEAT_AND_SEAFOOD_TERMS + DAIRY_EGG_HONEY_TERMS,
                    VEGAN_SAFE_PHRASES
                )
                "vegetarian" -> Triple(
                    "Vegetarian",
                    MEAT_AND_SEAFOOD_TERMS,
                    emptyList()
                )
                "halal" -> Triple(
                    "Halal",
                    HALAL_FORBIDDEN_TERMS,
                    emptyList()
                )
                "gluten-free" -> Triple(
                    "Gluten-Free",
                    GLUTEN_FORBIDDEN_TERMS,
                    GLUTEN_FREE_SAFE_PHRASES
                )
                else -> continue
            }

            for (rawText in textsToCheck) {
                val sanitized = stripSafePhrases(rawText, safePhrases)
                val match = findFirstForbiddenTerm(sanitized, forbiddenTerms)
                if (match != null) {
                    return AiRecipeError.DietaryConflict(
                        filterName = displayName,
                        matchedTerm = match
                    )
                }
            }
        }
        return null
    }

    private fun stripSafePhrases(raw: String, safePhrases: List<String>): String {
        var result = raw.lowercase()
        for (phrase in safePhrases) {
            result = result.replace(Regex("""\b${Regex.escape(phrase)}\b"""), " ")
        }
        return result
    }

    private fun findFirstForbiddenTerm(text: String, terms: List<String>): String? {
        for (term in terms) {
            if (Regex("""\b${Regex.escape(term)}\b""").containsMatchIn(text)) {
                return term
            }
        }
        return null
    }
}
