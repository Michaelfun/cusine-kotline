package com.example.data.ai

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    private fun assertRejectedBy(filter: String, ingredientName: String) {
        val json = validJson(
            ingredients = """[{"name": "$ingredientName", "quantity": "1 cup", "optional": false}]"""
        )
        val res = AiRecipeValidator.parseAndValidate(json, setOf(filter))
        assertTrue(
            "Expected $filter to reject '$ingredientName' but got $res",
            res is AiRecipeResult.Failure && res.error is AiRecipeError.DietaryConflict
        )
        assertEquals(
            filter,
            ((res as AiRecipeResult.Failure).error as AiRecipeError.DietaryConflict).filterName
        )
    }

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

    // --- Required dietaryTags Check ---

    @Test
    fun parseAndValidate_rejectsWhenDietaryTagsMissAnySelectedStrictFilter() {
        val missingGlutenFree = validJson(dietaryTags = """["Vegan", "Halal"]""")
        val res = AiRecipeValidator.parseAndValidate(
            rawJson = missingGlutenFree,
            dietaryPreferences = setOf("Vegan", "Gluten-Free")
        )
        assertTrue(res is AiRecipeResult.Failure && res.error is AiRecipeError.DietaryConflict)
        val error = (res as AiRecipeResult.Failure).error as AiRecipeError.DietaryConflict
        assertEquals("Gluten-Free", error.filterName)
        assertTrue(error.userMessage.contains("Gluten-Free"))

        val missingAll = validJson(dietaryTags = """[]""")
        val halalRes = AiRecipeValidator.parseAndValidate(missingAll, setOf("Halal"))
        assertTrue(halalRes is AiRecipeResult.Failure && halalRes.error is AiRecipeError.DietaryConflict)
    }

    // --- Expanded Singular & Plural Coverage ---

    @Test
    fun parseAndValidate_veganAndVegetarianRejectExpandedSingularAndPluralMeatSeafood() {
        val terms = listOf(
            "prawn", "prawns",
            "sausage", "sausages",
            "mussel", "mussels",
            "meatball", "meatballs",
            "venison",
            "rabbit",
            "anchovy", "anchovies",
            "oyster", "oysters",
            "oyster sauce",
            "worcestershire sauce",
            "beef broth",
            "gelatin"
        )
        terms.forEach { term ->
            assertRejectedBy("Vegan", term)
            assertRejectedBy("Vegetarian", term)
        }
    }

    @Test
    fun parseAndValidate_veganRejectsExpandedDairyCheesesEggsAndHoney() {
        val terms = listOf(
            "egg", "eggs",
            "butter",
            "honey",
            "paneer",
            "ricotta",
            "mascarpone",
            "halloumi",
            "brie",
            "pecorino",
            "kefir",
            "aioli"
        )
        terms.forEach { term ->
            assertRejectedBy("Vegan", term)
        }
    }

    @Test
    fun parseAndValidate_veganRejectsDairyEggsHoneyAndMeat_inStepsToo() {
        val eggStep = validJson(
            steps = """[{"order": 1, "instruction": "Crack in two eggs and stir.", "minutes": 3}]"""
        )
        val res = AiRecipeValidator.parseAndValidate(eggStep, setOf("Vegan"))
        assertTrue(res is AiRecipeResult.Failure && res.error is AiRecipeError.DietaryConflict)
        assertEquals("Vegan", ((res as AiRecipeResult.Failure).error as AiRecipeError.DietaryConflict).filterName)
    }

    @Test
    fun parseAndValidate_halalRejectsExpandedPorkAndAlcoholTerms() {
        val terms = listOf(
            "smoked bacon",
            "gelatine",
            "cognac",
            "marsala",
            "white wine",
            "bourbon",
            "prosecco",
            "pork chops"
        )
        terms.forEach { term ->
            assertRejectedBy("Halal", term)
        }

        val wineStep = validJson(
            steps = """[{"order": 1, "instruction": "Deglaze with cognac for 1 minute.", "minutes": 1}]"""
        )
        assertTrue((AiRecipeValidator.parseAndValidate(wineStep, setOf("Halal")) as AiRecipeResult.Failure).error is AiRecipeError.DietaryConflict)
    }

    @Test
    fun parseAndValidate_glutenFreeRejectsExpandedBreadsPastasNoodlesAndPastries() {
        val terms = listOf(
            "all-purpose flour",
            "soy sauce",
            "tortilla", "tortillas",
            "chapati", "chapatis",
            "roti", "rotis",
            "baguette", "baguettes",
            "bun", "buns",
            "udon",
            "ramen",
            "lasagna",
            "orzo",
            "crouton", "croutons",
            "cracker", "crackers",
            "pastry", "pastries",
            "panko",
            "teriyaki sauce"
        )
        terms.forEach { term ->
            assertRejectedBy("Gluten-Free", term)
        }
    }

    // --- Safe Foods Allowed ---

    @Test
    fun parseAndValidate_allowsOysterMushroomsAndOtherSafePlantOrGfFoods() {
        val oysterMushroomDish = validJson(
            title = "Garlic Oyster Mushrooms",
            ingredients = """
                [
                  {"name": "Oyster mushrooms", "quantity": "300g", "optional": false},
                  {"name": "King oyster mushroom, sliced", "quantity": "2 large", "optional": false},
                  {"name": "Thick coconut milk", "quantity": "1 cup", "optional": false},
                  {"name": "Peanut butter", "quantity": "1 tbsp", "optional": true},
                  {"name": "Eggplant, cubed", "quantity": "1 medium", "optional": false},
                  {"name": "Apple cider vinegar", "quantity": "1 tsp", "optional": false},
                  {"name": "Cream of tartar", "quantity": "1/4 tsp", "optional": true},
                  {"name": "Gluten-free pasta", "quantity": "200g", "optional": false},
                  {"name": "Gluten-free soy sauce", "quantity": "1 tbsp", "optional": false},
                  {"name": "Rice flour", "quantity": "1 tbsp", "optional": true}
                ]
            """.trimIndent(),
            steps = """[{"order": 1, "instruction": "Sauté oyster mushrooms with eggplant, coconut milk, and apple cider vinegar.", "minutes": 15}]"""
        )
        val res = AiRecipeValidator.parseAndValidate(
            rawJson = oysterMushroomDish,
            dietaryPreferences = setOf("Vegan", "Vegetarian", "Halal", "Gluten-Free")
        )
        assertTrue("Expected safe recipe to pass, got $res", res is AiRecipeResult.Success)
    }

    @Test
    fun parseAndValidate_blocksEastAfricanFishAndOffalTermsForVeganAndVegetarian() {
        val terms = listOf(
            "dagaa",
            "omena",
            "mukene",
            "nile perch",
            "mbuta",
            "sangara",
            "ngege",
            "liver",
            "beef liver",
            "tripe",
            "matumbo",
            "oxtail",
            "kidneys",
            "gizzards",
            "tongue",
            "beef heart",
            "bone marrow"
        )
        terms.forEach { term ->
            assertRejectedBy("Vegan", term)
            assertRejectedBy("Vegetarian", term)
        }
    }

    @Test
    fun parseAndValidate_glutenFreeBlocksMandaziSamosaWrappersAndCroissants() {
        val terms = listOf(
            "mandazi",
            "samosa wrapper",
            "samosa wrappers",
            "croissant",
            "croissants",
            "spring roll wrappers",
            "wonton wrapper"
        )
        terms.forEach { term ->
            assertRejectedBy("Gluten-Free", term)
        }
    }

    @Test
    fun parseAndValidate_allowsScotchBonnetGoatCheeseCoconutMeatTeffAndGramFlour() {
        val halalScotchBonnet = validJson(
            ingredients = """[{"name": "Scotch bonnet pepper", "quantity": "1 small", "optional": true}]"""
        )
        assertTrue(AiRecipeValidator.parseAndValidate(halalScotchBonnet, setOf("Halal")) is AiRecipeResult.Success)

        val vegetarianSafe = validJson(
            ingredients = """
                [
                  {"name": "Goat cheese, crumbled", "quantity": "60g", "optional": false},
                  {"name": "Fresh coconut meat", "quantity": "1/2 cup", "optional": false},
                  {"name": "Artichoke hearts", "quantity": "1 cup", "optional": true}
                ]
            """.trimIndent()
        )
        assertTrue(AiRecipeValidator.parseAndValidate(vegetarianSafe, setOf("Vegetarian")) is AiRecipeResult.Success)

        // Goat cheese must STILL be blocked for Vegan while coconut meat is allowed!
        val veganGoatCheese = validJson(
            ingredients = """[{"name": "Goat cheese", "quantity": "60g", "optional": false}]"""
        )
        assertRejectedBy("Vegan", "Goat cheese")
        assertTrue((AiRecipeValidator.parseAndValidate(veganGoatCheese, setOf("Vegan")) as AiRecipeResult.Failure).error is AiRecipeError.DietaryConflict)

        val veganCoconutMeat = validJson(
            ingredients = """[{"name": "Fresh coconut meat", "quantity": "1/2 cup", "optional": false}]"""
        )
        assertTrue(AiRecipeValidator.parseAndValidate(veganCoconutMeat, setOf("Vegan")) is AiRecipeResult.Success)

        val gfTeffAndGram = validJson(
            ingredients = """
                [
                  {"name": "Teff flour", "quantity": "1 cup", "optional": false},
                  {"name": "Whole teff grain", "quantity": "1/2 cup", "optional": false},
                  {"name": "Gram flour", "quantity": "1 cup", "optional": false}
                ]
            """.trimIndent()
        )
        assertTrue(AiRecipeValidator.parseAndValidate(gfTeffAndGram, setOf("Gluten-Free")) is AiRecipeResult.Success)
    }

    @Test
    fun parseAndValidate_ignoresUnknownLegacyDietaryValues() {
        val pastaWithButter = validJson(
            dietaryTags = """[]""",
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

    // --- Honest Wording & Friendly Error Mapping ---

    @Test
    fun errorMessages_neverClaimAiRecipesAreVerifiedOrGuaranteedSafe() {
        val errors = listOf(
            AiRecipeError.Offline(),
            AiRecipeError.Timeout(),
            AiRecipeError.QuotaExceeded(),
            AiRecipeError.ServiceUnavailable(),
            AiRecipeError.InvalidResponse(),
            AiRecipeError.DietaryConflict("Vegan", "butter"),
            AiRecipeError.Generic()
        )
        errors.forEach { err ->
            val lower = err.userMessage.lowercase()
            assertFalse("Unexpected 'verif' in '${err.userMessage}'", "verif" in lower)
            assertFalse("Unexpected 'guarantee' in '${err.userMessage}'", "guarantee" in lower)
            assertFalse("Unexpected 'safe' in '${err.userMessage}'", Regex("""\bsafe\b""").containsMatchIn(lower))
        }
    }

    @Test
    fun errorMapper_mapsOfflineTimeoutQuotaUnavailableAndInvalidReplies() {
        assertTrue(AiChefErrorMapper.mapException(UnknownHostException("Unable to resolve host")) is AiRecipeError.Offline)
        assertTrue(AiChefErrorMapper.mapException(RuntimeException("network is unreachable")) is AiRecipeError.Offline)
        assertTrue(AiChefErrorMapper.mapException(SocketTimeoutException("Read timed out")) is AiRecipeError.Timeout)
        assertTrue(AiChefErrorMapper.mapException(RuntimeException("HTTP 429 RESOURCE_EXHAUSTED")) is AiRecipeError.QuotaExceeded)
        assertTrue(AiChefErrorMapper.mapException(RuntimeException("503 Service Unavailable")) is AiRecipeError.ServiceUnavailable)
        assertTrue(AiChefErrorMapper.mapException(RuntimeException("empty response")) is AiRecipeError.InvalidResponse)
    }

    // --- Request Cancellation & Stale Reply Protection ---

    @Test
    fun requestController_cancelStopsLateReplyFromReopeningSheet() = runBlocking {
        val controller = AiRecipeRequestController()
        val firstGate = CompletableDeferred<AiRecipeResult>()
        val sampleRecipe = (AiRecipeValidator.parseAndValidate(validJson(), emptySet()) as AiRecipeResult.Success).recipe

        var wasCancelled = false
        controller.start(scope = this, ingredients = listOf("tomato")) {
            try {
                firstGate.await()
            } catch (e: kotlinx.coroutines.CancellationException) {
                wasCancelled = true
                throw e
            }
        }
        assertTrue(controller.state.value is AiRecipeUiState.Loading)
        kotlinx.coroutines.yield()

        // User closes sheet while reply is actively in flight.
        controller.cancel()
        assertEquals(AiRecipeUiState.Idle, controller.state.value)

        // Late reply completes — must not reopen sheet.
        firstGate.complete(AiRecipeResult.Success(sampleRecipe))
        kotlinx.coroutines.yield()

        assertTrue("Expected in-flight job to be cancelled", wasCancelled)
        assertEquals(AiRecipeUiState.Idle, controller.state.value)
    }

    @Test
    fun requestController_newerRequestCancelsOldAndIgnoresStaleReply() = runBlocking {
        val controller = AiRecipeRequestController()
        val firstGate = CompletableDeferred<AiRecipeResult>()
        val secondGate = CompletableDeferred<AiRecipeResult>()

        val oldRecipe = (AiRecipeValidator.parseAndValidate(validJson(title = "Old Recipe"), emptySet()) as AiRecipeResult.Success).recipe
        val newRecipe = (AiRecipeValidator.parseAndValidate(validJson(title = "New Recipe"), emptySet()) as AiRecipeResult.Success).recipe

        var firstCancelled = false
        controller.start(scope = this, ingredients = listOf("onion")) {
            try {
                firstGate.await()
            } catch (e: kotlinx.coroutines.CancellationException) {
                firstCancelled = true
                throw e
            }
        }
        kotlinx.coroutines.yield()
        controller.start(scope = this, ingredients = listOf("garlic")) {
            secondGate.await()
        }
        kotlinx.coroutines.yield()

        // Complete newer request first.
        secondGate.complete(AiRecipeResult.Success(newRecipe))
        kotlinx.coroutines.yield()
        assertTrue("Expected first request to be cancelled", firstCancelled)
        assertEquals("New Recipe", (controller.state.value as AiRecipeUiState.Ready).recipe.title)

        // Complete old request later — must NOT overwrite newer recipe.
        firstGate.complete(AiRecipeResult.Success(oldRecipe))
        kotlinx.coroutines.yield()
        assertEquals("New Recipe", (controller.state.value as AiRecipeUiState.Ready).recipe.title)
    }
}
