package com.example.data.matching

import com.example.data.model.Recipe
import com.example.data.model.RecipeIngredient
import com.example.data.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeMatcherTest {

    private fun recipe(
        id: String,
        cuisine: String = "African",
        dietaryTags: List<String> = emptyList(),
        ingredients: List<String> = listOf("tomato", "onion")
    ): Recipe = Recipe(
        id = id,
        title = "Recipe $id",
        description = "",
        cuisine = cuisine,
        regionTag = "",
        difficulty = "Easy",
        cookTimeMinutes = 20,
        calories = 400,
        rating = 4.5f,
        protein = "15g",
        carbs = "40g",
        fat = "12g",
        imageKey = "tuscan_pasta",
        dietaryTags = dietaryTags,
        ingredients = ingredients.map { name ->
            RecipeIngredient(name = name, normalizedName = "", quantity = "1")
        }
    )

    // --- Dietary Filter Parsing & Hard Filtering ---

    @Test
    fun activeHardDietaryFilters_ignoresUnknownAndLegacyValues() {
        val active = RecipeMatcher.activeHardDietaryFilters(
            setOf("Halal", "Gluten-tolerant", "Low Carb", "  VEGAN  ", "High Protein", "UnknownTag")
        )
        assertEquals(setOf("halal", "vegan"), active)
    }

    @Test
    fun activeNutritionPreferences_extractsOnlyRecognizedNutritionTags() {
        val active = RecipeMatcher.activeNutritionPreferences(
            setOf("Halal", "Low Carb", "  high protein ", "Gluten-tolerant")
        )
        assertEquals(setOf("low carb", "high protein"), active)
    }

    @Test
    fun satisfiesHardDietaryFilters_enforcesEverySelectedHardFilter() {
        val halalOnly = recipe("halal", dietaryTags = listOf("Halal"))
        val halalAndVegan = recipe("halal-vegan", dietaryTags = listOf("Halal", "Vegan", "Vegetarian"))
        val untagged = recipe("plain", dietaryTags = emptyList())

        assertTrue(RecipeMatcher.satisfiesHardDietaryFilters(halalOnly, setOf("Halal")))
        assertFalse(RecipeMatcher.satisfiesHardDietaryFilters(halalOnly, setOf("Halal", "Vegan")))
        assertTrue(RecipeMatcher.satisfiesHardDietaryFilters(halalAndVegan, setOf("halal", "vegan")))
        assertFalse(RecipeMatcher.satisfiesHardDietaryFilters(untagged, setOf("Gluten-Free")))
    }

    @Test
    fun filterByHardDietary_ignoresLegacyGlutenTolerant() {
        val recipes = listOf(
            recipe("r1", dietaryTags = emptyList()),
            recipe("r2", dietaryTags = listOf("Gluten-Free"))
        )
        val filtered = RecipeMatcher.filterByHardDietary(recipes, setOf("Gluten-tolerant"))
        assertEquals(listOf("r1", "r2"), filtered.map { it.id })
    }

    @Test
    fun filterByHardDietary_combinesHalalVegetarianVeganGlutenFree() {
        val compliant = recipe(
            "compliant",
            dietaryTags = listOf("Halal", "Vegetarian", "Vegan", "Gluten-Free")
        )
        val missingGlutenFree = recipe(
            "missing-gf",
            dietaryTags = listOf("Halal", "Vegetarian", "Vegan")
        )
        val filtered = RecipeMatcher.filterByHardDietary(
            listOf(compliant, missingGlutenFree),
            setOf("Halal", "Vegetarian", "Vegan", "Gluten-Free")
        )
        assertEquals(listOf("compliant"), filtered.map { it.id })
    }

    // --- Normalization & Whole-Word Boundary Matching ---

    @Test
    fun normalizeIngredient_handlesPluralsSynonymsPunctuationAndHyphens() {
        assertEquals("egg", RecipeMatcher.normalizeIngredient("Eggs"))
        assertEquals("tomato", RecipeMatcher.normalizeIngredient("  Tomatoes! "))
        assertEquals("potato", RecipeMatcher.normalizeIngredient("potatoes"))
        assertEquals("onion", RecipeMatcher.normalizeIngredient("Onions"))
        assertEquals("chickpea", RecipeMatcher.normalizeIngredient("chickpeas"))
        assertEquals("cream", RecipeMatcher.normalizeIngredient("Heavy Cream"))
        assertEquals("cream", RecipeMatcher.normalizeIngredient("whipping-cream"))
        assertEquals("chilli", RecipeMatcher.normalizeIngredient("chili"))
        assertEquals("chilli", RecipeMatcher.normalizeIngredient("chilies"))
        assertEquals("chilli", RecipeMatcher.normalizeIngredient("chillies"))
        assertEquals("chilli", RecipeMatcher.normalizeIngredient("chiles"))
        assertEquals("chilli", RecipeMatcher.normalizeIngredient("chile"))
        assertEquals("berry", RecipeMatcher.normalizeIngredient("berries"))
        assertEquals("leaf", RecipeMatcher.normalizeIngredient("leaves"))
        assertEquals("clove", RecipeMatcher.normalizeIngredient("cloves"))
    }

    @Test
    fun normalizeIngredient_preservesExceptionsAndEmptyValues() {
        assertEquals("couscous", RecipeMatcher.normalizeIngredient("couscous"))
        assertEquals("hummus", RecipeMatcher.normalizeIngredient("hummus"))
        assertEquals("maize", RecipeMatcher.normalizeIngredient("maize"))
        assertEquals("cheese", RecipeMatcher.normalizeIngredient("cheese"))
        assertEquals("rice", RecipeMatcher.normalizeIngredient("rice"))
        assertEquals("sauce", RecipeMatcher.normalizeIngredient("sauce"))
        assertEquals("", RecipeMatcher.normalizeIngredient("  ---  "))
    }

    @Test
    fun ingredientsMatch_usesWholeWordBoundaries_eggDoesNotMatchEggplant() {
        val egg = RecipeMatcher.normalizeIngredient("egg")
        val eggs = RecipeMatcher.normalizeIngredient("eggs")
        val eggplant = RecipeMatcher.normalizeIngredient("eggplant")
        val boiledEgg = RecipeMatcher.normalizeIngredient("boiled egg")
        val corn = RecipeMatcher.normalizeIngredient("corn")
        val peppercorn = RecipeMatcher.normalizeIngredient("peppercorn")

        assertTrue(RecipeMatcher.ingredientsMatch(egg, egg))
        assertTrue(RecipeMatcher.ingredientsMatch(egg, eggs))
        assertTrue(RecipeMatcher.ingredientsMatch(eggs, boiledEgg))
        assertFalse(RecipeMatcher.ingredientsMatch(egg, eggplant))
        assertFalse(RecipeMatcher.ingredientsMatch(eggs, eggplant))
        assertFalse(RecipeMatcher.ingredientsMatch(corn, peppercorn))
    }

    @Test
    fun ingredientsMatch_supportsMultiWordPantryItems() {
        val coconutMilk = RecipeMatcher.normalizeIngredient("coconut milk")
        val thickCoconutMilk = RecipeMatcher.normalizeIngredient("thick coconut milk")
        val milkOnly = RecipeMatcher.normalizeIngredient("milk")

        assertTrue(RecipeMatcher.ingredientsMatch(coconutMilk, thickCoconutMilk))
        assertFalse(RecipeMatcher.ingredientsMatch(coconutMilk, milkOnly))
        assertFalse(RecipeMatcher.ingredientsMatch("", coconutMilk))
        assertFalse(RecipeMatcher.ingredientsMatch(coconutMilk, ""))
    }

    @Test
    fun normalizeIngredient_fixesSilentEPlurals() {
        val pairs = listOf(
            "limes" to "lime",
            "apples" to "apple",
            "olives" to "olive",
            "dates" to "date",
            "grapes" to "grape",
            "sausages" to "sausage",
            "spices" to "spice",
            "noodles" to "noodle"
        )
        pairs.forEach { (plural, expected) ->
            assertEquals("Plural failed for $plural", expected, RecipeMatcher.normalizeIngredient(plural))
            assertEquals("Singular failed for $expected", expected, RecipeMatcher.normalizeIngredient(expected))
        }
    }

    @Test
    fun ingredientsMatch_blocksDistinctIngredientFalseMatches_keepsCherryTomato() {
        assertFalse(RecipeMatcher.ingredientsMatch("butter", "peanut butter"))
        assertFalse(RecipeMatcher.ingredientsMatch("milk", "coconut milk"))
        assertFalse(RecipeMatcher.ingredientsMatch("pepper", "bell pepper"))
        assertFalse(RecipeMatcher.ingredientsMatch("pepper", "red bell pepper"))
        assertFalse(RecipeMatcher.ingredientsMatch("oil", "sesame oil"))
        assertFalse(RecipeMatcher.ingredientsMatch("potato", "sweet potato"))
        assertFalse(RecipeMatcher.ingredientsMatch("cream", "ice cream"))

        // Specific compound queries and benign variety modifiers still match.
        assertTrue(RecipeMatcher.ingredientsMatch("tomato", "cherry tomato"))
        assertTrue(RecipeMatcher.ingredientsMatch("sweet potato", "roasted sweet potato"))
        assertTrue(RecipeMatcher.ingredientsMatch("potato", "baked potato"))
        assertTrue(RecipeMatcher.ingredientsMatch("ice cream", "vanilla ice cream"))
        assertTrue(RecipeMatcher.ingredientsMatch("cream", "heavy cream"))
        assertTrue(RecipeMatcher.ingredientsMatch("peanut butter", "crunchy peanut butter"))
        assertTrue(RecipeMatcher.ingredientsMatch("coconut milk", "thick coconut milk"))
        assertTrue(RecipeMatcher.ingredientsMatch("bell pepper", "red bell pepper"))
        assertTrue(RecipeMatcher.ingredientsMatch("sesame oil", "toasted sesame oil"))
        assertTrue(RecipeMatcher.ingredientsMatch("butter", "unsalted butter"))
        assertTrue(RecipeMatcher.ingredientsMatch("oil", "cooking oil"))
        assertTrue(RecipeMatcher.ingredientsMatch("pepper", "black pepper"))
    }

    @Test
    fun loadedProfileGate_returnsEmptyWhenProfileIsNull() {
        val nonVegan = recipe("beef-dish", dietaryTags = listOf("Halal"), ingredients = listOf("beef"))
        val vegan = recipe("tofu-dish", dietaryTags = listOf("Halal", "Vegan"), ingredients = listOf("beef"))

        assertTrue(RecipeMatcher.filterForLoadedProfile(listOf(nonVegan, vegan), profile = null).isEmpty())
        assertTrue(
            RecipeMatcher.rankByPantryForLoadedProfile(
                allRecipes = listOf(nonVegan, vegan),
                pantryNames = listOf("beef"),
                profile = null
            ).isEmpty()
        )

        val veganProfile = UserProfile(dietaryPreferences = setOf("Vegan"))
        assertEquals(
            listOf("tofu-dish"),
            RecipeMatcher.filterForLoadedProfile(listOf(nonVegan, vegan), veganProfile).map { it.id }
        )
        assertEquals(
            listOf("tofu-dish"),
            RecipeMatcher.rankByPantryForLoadedProfile(
                allRecipes = listOf(nonVegan, vegan),
                pantryNames = listOf("beef"),
                profile = veganProfile
            ).map { it.id }
        )
    }

    // --- Weighted Scoring, 0.55 Cut-off & Sorting ---

    @Test
    fun rankRecipesByPantry_eggInPantryDoesNotMatchEggplantRecipe() {
        val eggplantDish = recipe("eggplant-dish", ingredients = listOf("eggplant"))
        val eggDish = recipe("egg-dish", ingredients = listOf("boiled egg"))

        val ranked = RecipeMatcher.rankRecipesByPantry(
            allRecipes = listOf(eggplantDish, eggDish),
            pantryNames = listOf("egg"),
            favoriteCuisines = emptySet(),
            dietaryPreferences = emptySet()
        )
        assertEquals(listOf("egg-dish"), ranked.map { it.id })
        assertEquals(1, ranked.first().matchedIngredientsCount)
    }

    @Test
    fun rankRecipesByPantry_appliesExactV4WeightedScoreWithNeutralDefaults() {
        // 3 of 4 ingredients match -> 0.75 * 0.6 = 0.45
        // cuisine unset -> 0.5 * 0.2 = 0.10
        // nutrition unset -> 0.5 * 0.2 = 0.10
        // total = 0.65
        val r = recipe("r", ingredients = listOf("tomato", "onion", "garlic", "basil"))
        val ranked = RecipeMatcher.rankRecipesByPantry(
            allRecipes = listOf(r),
            pantryNames = listOf("tomatoes", "onion", "garlic"),
            favoriteCuisines = emptySet(),
            dietaryPreferences = emptySet()
        )
        assertEquals(1, ranked.size)
        assertEquals(0.65f, ranked.first().matchScore, 0.0001f)
        assertEquals(3, ranked.first().matchedIngredientsCount)
    }

    @Test
    fun rankRecipesByPantry_enforces055Cutoff_rejectsBelowAndKeepsAtOrAbove() {
        // Cuisine matches (1.0 * 0.2 = 0.20), nutrition unset (0.5 * 0.2 = 0.10) => base = 0.30
        // Pass: 2/4 ingredients = 0.50 * 0.6 = 0.30 => 0.60 (>= 0.55)
        // Borderline pass: 5/12 = 0.4166667 * 0.6 = 0.25 => 0.55 (== 0.55)
        // Fail: 1/3 = 0.3333333 * 0.6 = 0.20 => 0.50 (< 0.55)
        val exactCutoffIngredients = (1..12).map { "item$it" }
        val pass = recipe("pass", cuisine = "Italian", ingredients = listOf("item1", "item2", "x", "y"))
        val exact = recipe("exact", cuisine = "Italian", ingredients = exactCutoffIngredients)
        val fail = recipe("fail", cuisine = "Italian", ingredients = listOf("item1", "x", "y"))

        val ranked = RecipeMatcher.rankRecipesByPantry(
            allRecipes = listOf(fail, exact, pass),
            pantryNames = listOf("item1", "item2", "item3", "item4", "item5"),
            favoriteCuisines = setOf("Italian"),
            dietaryPreferences = emptySet()
        )
        assertEquals(listOf("pass", "exact"), ranked.map { it.id })
        assertEquals(0.60f, ranked[0].matchScore, 0.0001f)
        assertEquals(0.55f, ranked[1].matchScore, 0.0001f)
    }

    @Test
    fun rankRecipesByPantry_scoresNutritionPreferencesFractionallyAndExcludesHardFilterViolations() {
        // 1/2 ingredients = 0.5 * 0.6 = 0.30
        // cuisine matched = 1.0 * 0.2 = 0.20
        // nutrition (Low Carb, High Protein):
        //   both matched -> 1.0 * 0.2 = 0.20 => 0.70 (PASS)
        //   one matched  -> 0.5 * 0.2 = 0.10 => 0.60 (PASS)
        //   none matched -> 0.0 * 0.2 = 0.00 => 0.50 (FAIL)
        // non-halal with both -> hard-filtered out
        val both = recipe("both", cuisine = "Asian", dietaryTags = listOf("Halal", "Low Carb", "High Protein"))
        val one = recipe("one", cuisine = "Asian", dietaryTags = listOf("Halal", "Low Carb"))
        val none = recipe("none", cuisine = "Asian", dietaryTags = listOf("Halal"))
        val nonHalal = recipe("non-halal", cuisine = "Asian", dietaryTags = listOf("Low Carb", "High Protein"))

        val ranked = RecipeMatcher.rankRecipesByPantry(
            allRecipes = listOf(nonHalal, none, one, both),
            pantryNames = listOf("tomato"),
            favoriteCuisines = setOf("Asian"),
            dietaryPreferences = setOf("Halal", "Low Carb", "High Protein", "Gluten-tolerant")
        )
        assertEquals(listOf("both", "one"), ranked.map { it.id })
        assertEquals(0.70f, ranked[0].matchScore, 0.0001f)
        assertEquals(0.60f, ranked[1].matchScore, 0.0001f)
    }

    @Test
    fun rankRecipesByPantry_rejectsEmptyPantryOrZeroMatchedIngredients() {
        val r = recipe("r", cuisine = "African", dietaryTags = listOf("High Protein"), ingredients = listOf("rice"))
        assertTrue(
            RecipeMatcher.rankRecipesByPantry(
                allRecipes = listOf(r),
                pantryNames = emptyList(),
                favoriteCuisines = setOf("African"),
                dietaryPreferences = setOf("High Protein")
            ).isEmpty()
        )
        assertTrue(
            RecipeMatcher.rankRecipesByPantry(
                allRecipes = listOf(r),
                pantryNames = listOf("garlic"),
                favoriteCuisines = setOf("African"),
                dietaryPreferences = setOf("High Protein")
            ).isEmpty()
        )
    }

    @Test
    fun rankRecipesByPantry_sortsByScoreThenMatchedIngredientCount() {
        // Both have 100% ingredient match, same cuisine and nutrition => score 0.80 (0.6 + 0.1 + 0.1)
        // Tie-break: more matched ingredients first
        val fewer = recipe("fewer", ingredients = listOf("tomato", "onion"))
        val more = recipe("more", ingredients = listOf("tomato", "onion", "garlic"))

        val ranked = RecipeMatcher.rankRecipesByPantry(
            allRecipes = listOf(fewer, more),
            pantryNames = listOf("tomato", "onion", "garlic"),
            favoriteCuisines = emptySet(),
            dietaryPreferences = emptySet()
        )
        assertEquals(listOf("more", "fewer"), ranked.map { it.id })
        assertEquals(ranked[0].matchScore, ranked[1].matchScore, 0.0001f)
        assertEquals(3, ranked[0].matchedIngredientsCount)
        assertEquals(2, ranked[1].matchedIngredientsCount)
    }

    @Test
    fun dietaryFilterSummary_showsRealCountsOnlyWhenStrictFiltersHideRecipes() {
        assertEquals(
            "Showing 11 of 29 · dietary filters on",
            RecipeMatcher.dietaryFilterSummary(
                safeCount = 11,
                totalCount = 29,
                dietaryPreferences = setOf("Vegan")
            )
        )
        assertEquals(
            "Showing 0 of 29 · dietary filters on",
            RecipeMatcher.dietaryFilterSummary(
                safeCount = 0,
                totalCount = 29,
                dietaryPreferences = setOf("Halal", "Vegan", "Gluten-Free")
            )
        )
        // Hidden when all recipes pass
        assertEquals(
            null,
            RecipeMatcher.dietaryFilterSummary(
                safeCount = 29,
                totalCount = 29,
                dietaryPreferences = setOf("Halal")
            )
        )
        // Hidden when no strict dietary filter is active (including nutrition goals & legacy tags)
        assertEquals(
            null,
            RecipeMatcher.dietaryFilterSummary(
                safeCount = 11,
                totalCount = 29,
                dietaryPreferences = setOf("Low Carb", "High Protein", "Gluten-tolerant")
            )
        )
        assertEquals(
            null,
            RecipeMatcher.dietaryFilterSummary(
                safeCount = 0,
                totalCount = 0,
                dietaryPreferences = setOf("Vegan")
            )
        )
    }
}
