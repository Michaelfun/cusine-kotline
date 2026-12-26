package com.example.data.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AiRecipeValidatorTest {

    private fun validJson(
        title: String = "Spiced Chickpea Tomato Skillet",
        description: String = "Warm one-pan chickpeas simmered in garlic tomato sauce.",
        ingredients: String = """
            [
              {"name": "Cooked chickpeas", "quantity": "2 cups", "optional": false},
              {"name": "Tomatoes", "quantity": "3 medium", "optional": false},
              {"name": "Fresh coriander", "quantity": "1 handful", "optional": true}
            ]
        """.trimIndent(),
        steps: String = """
            [
              {"order": 2, "instruction": "Simmer tomatoes and chickpeas until thick.", "minutes": 10},
              {"order": 1, "instruction": "Warm oil and sauté garlic until fragrant.", "minutes": 3}
            ]
        """.trimIndent(),
        totalTimeMinutes: Int = 15,
        difficulty: String = "easy",
        dietaryTags: String = """["Halal", "Vegetarian", "Vegan", "Gluten-Free"]""",
        calories: Int = 340
    ): String = """
        {
          "title": "$title",
          "description": "$description",
          "ingredients": $ingredients,
          "steps": $steps,
          "totalTimeMinutes": $totalTimeMinutes,
          "difficulty": "$difficulty",
          "dietaryTags": $dietaryTags,
          "nutritionEstimate": {
            "calories": $calories,
            "protein": "14g",
            "carbs": "46g",
            "fat": "10g"
          }
        }
    """.trimIndent()

    // --- Section 5 Structure Validation ---

    @Test
    fun parseAndValidate_validJson_returnsNormalizedAndSortedRecipe() {
        val result = AiRecipeValidator.parseAndValidate(
            rawJson = validJson(),
            dietaryPreferences = setOf("Vegan", "Halal", "Gluten-Free")
        )
        assertTrue(result is AiRecipeResult.Success)
        val recipe = (result as AiRecipeResult.Success).recipe
        assertEquals("Spiced Chickpea Tomato Skillet", recipe.title)
        assertEquals("Easy", recipe.difficulty)
        assertEquals(15, recipe.totalTimeMinutes)
        assertEquals(3, recipe.ingredients.size)
        assertTrue(recipe.ingredients.last().optional)
        assertEquals(listOf(1, 2), recipe.steps.map { it.order })
        assertEquals(340, recipe.nutritionEstimate.calories)
    }

    @Test
    fun parseAndValidate_rejectsEmptyMalformedMarkdownFencedAndInvalidFields() {
        val badInputs = listOf(
            "",
            "   ",
            "not json",
            "```json\n${validJson()}\n```",
            validJson(title = "   "),
            validJson(ingredients = "[]"),
            validJson(steps = "[]"),
            validJson(totalTimeMinutes = 0),
            validJson(difficulty = "Impossible"),
            validJson(calories = -50),
            """{"title": "Incomplete"}"""
        )
        badInputs.forEachIndexed { idx, input ->
            val result = AiRecipeValidator.parseAndValidate(input, emptySet())
            assertTrue(
                "Expected InvalidResponse for case #$idx",
                result is AiRecipeResult.Failure && result.error is AiRecipeError.InvalidResponse
            )
        }
    }

    // --- Strict Dietary Conflict Rejection ---

    @Test
    fun parseAndValidate_veganRejectsDairyEggsHoneyAndMeat_inIngredientsOrSteps() {
        val butterIng = validJson(
            ingredients = """[{"name": "Unsalted butter", "quantity": "2 tbsp", "optional": false}]"""
        )
        val eggStep = validJson(
            steps = """[{"order": 1, "instruction": "Crack in an egg and stir.", "minutes": 3}]"""
        )
        val honeyIng = validJson(
            ingredients = """[{"name": "Wildflower honey", "quantity": "1 tbsp", "optional": false}]"""
        )

        listOf(butterIng, eggStep, honeyIng).forEach { json ->
            val res = AiRecipeValidator.parseAndValidate(json, setOf("Vegan"))
            assertTrue(res is AiRecipeResult.Failure && res.error is AiRecipeError.DietaryConflict)
            assertEquals("Vegan", ((res as AiRecipeResult.Failure).error as AiRecipeError.DietaryConflict).filterName)
        }
    }

    @Test
    fun parseAndValidate_veganAllowsCoconutMilkPeanutButterAndEggplant() {
        val safeVegan = validJson(
            title = "Coconut Eggplant Curry",
            ingredients = """
                [
                  {"name": "Eggplant, cubed", "quantity": "1 large", "optional": false},
                  {"name": "Thick coconut milk", "quantity": "1 cup", "optional": false},
                  {"name": "Peanut butter", "quantity": "1 tbsp", "optional": true}
                ]
            """.trimIndent(),
            steps = """[{"order": 1, "instruction": "Simmer eggplant in coconut milk and peanut butter.", "minutes": 15}]"""
        )
        val res = AiRecipeValidator.parseAndValidate(safeVegan, setOf("Vegan"))
        assertTrue(res is AiRecipeResult.Success)
    }

    @Test
    fun parseAndValidate_vegetarianRejectsMeatAndSeafood_allowsEggsAndCheese() {
        val meat = validJson(
            ingredients = """[{"name": "Chicken breast", "quantity": "300g", "optional": false}]"""
        )
        val fishSauce = validJson(
            ingredients = """[{"name": "Fish sauce", "quantity": "1 tbsp", "optional": false}]"""
        )
        val eggsAndCheese = validJson(
            ingredients = """
                [
                  {"name": "Eggs", "quantity": "2 large", "optional": false},
                  {"name": "Feta cheese", "quantity": "50g", "optional": false}
                ]
            """.trimIndent()
        )
        assertTrue((AiRecipeValidator.parseAndValidate(meat, setOf("Vegetarian")) as AiRecipeResult.Failure).error is AiRecipeError.DietaryConflict)
        assertTrue((AiRecipeValidator.parseAndValidate(fishSauce, setOf("Vegetarian")) as AiRecipeResult.Failure).error is AiRecipeError.DietaryConflict)
        assertTrue(AiRecipeValidator.parseAndValidate(eggsAndCheese, setOf("Vegetarian")) is AiRecipeResult.Success)
    }

    @Test
    fun parseAndValidate_halalRejectsPorkGelatinAndWine() {
        val bacon = validJson(
            ingredients = """[{"name": "Smoked bacon", "quantity": "4 strips", "optional": false}]"""
        )
        val wineStep = validJson(
            steps = """[{"order": 1, "instruction": "Deglaze the pan with white wine.", "minutes": 2}]"""
        )
        val halalOk = validJson(
            ingredients = """[{"name": "Beef strips", "quantity": "400g", "optional": false}]"""
        )
        assertTrue((AiRecipeValidator.parseAndValidate(bacon, setOf("Halal")) as AiRecipeResult.Failure).error is AiRecipeError.DietaryConflict)
        assertTrue((AiRecipeValidator.parseAndValidate(wineStep, setOf("Halal")) as AiRecipeResult.Failure).error is AiRecipeError.DietaryConflict)
        assertTrue(AiRecipeValidator.parseAndValidate(halalOk, setOf("Halal")) is AiRecipeResult.Success)
    }

    @Test
    fun parseAndValidate_glutenFreeRejectsWheatAndSoySauce_allowsRiceFlourAndGfPasta() {
        val wheatFlour = validJson(
            ingredients = """[{"name": "All-purpose flour", "quantity": "1 cup", "optional": false}]"""
        )
        val regularSoy = validJson(
            ingredients = """[{"name": "Soy sauce", "quantity": "2 tbsp", "optional": false}]"""
        )
        val safeGf = validJson(
            ingredients = """
                [
                  {"name": "Rice flour", "quantity": "1 cup", "optional": false},
                  {"name": "Gluten-free pasta", "quantity": "200g", "optional": false},
                  {"name": "Gluten-free soy sauce", "quantity": "1 tbsp", "optional": false}
                ]
            """.trimIndent(),
            steps = """[{"order": 1, "instruction": "Boil gluten-free pasta and toss with gluten-free soy sauce.", "minutes": 10}]"""
        )
        assertTrue((AiRecipeValidator.parseAndValidate(wheatFlour, setOf("Gluten-Free")) as AiRecipeResult.Failure).error is AiRecipeError.DietaryConflict)
        assertTrue((AiRecipeValidator.parseAndValidate(regularSoy, setOf("Gluten-Free")) as AiRecipeResult.Failure).error is AiRecipeError.DietaryConflict)
        assertTrue(AiRecipeValidator.parseAndValidate(safeGf, setOf("Gluten-Free")) is AiRecipeResult.Success)
    }

    @Test
    fun parseAndValidate_ignoresUnknownLegacyDietaryValues() {
        val pastaWithButter = validJson(
            ingredients = """
                [
                  {"name": "Pasta", "quantity": "200g", "optional": false},
                  {"name": "Butter", "quantity": "1 tbsp", "optional": false}
                ]
            """.trimIndent()
        )
        val res = AiRecipeValidator.parseAndValidate(pastaWithButter, setOf("Gluten-tolerant"))
        assertTrue(res is AiRecipeResult.Success)
    }

    // --- Friendly Error Mapping ---

    @Test
    fun errorMapper_mapsOfflineTimeoutQuotaUnavailableAndInvalidReplies() {
        assertTrue(AiChefErrorMapper.mapException(UnknownHostException("Unable to resolve host")) is AiRecipeError.Offline)
        assertTrue(AiChefErrorMapper.mapException(RuntimeException("network is unreachable")) is AiRecipeError.Offline)
        assertTrue(AiChefErrorMapper.mapException(SocketTimeoutException("Read timed out")) is AiRecipeError.Timeout)
        assertTrue(AiChefErrorMapper.mapException(RuntimeException("HTTP 429 RESOURCE_EXHAUSTED")) is AiRecipeError.QuotaExceeded)
        assertTrue(AiChefErrorMapper.mapException(RuntimeException("503 Service Unavailable")) is AiRecipeError.ServiceUnavailable)
        assertTrue(AiChefErrorMapper.mapException(RuntimeException("empty response")) is AiRecipeError.InvalidResponse)
    }
}
