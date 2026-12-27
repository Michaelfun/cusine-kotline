package com.example.data.db

import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CuisineCatalogMeta
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class SeedRecipesTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val nonVeganTokenRegex = Regex("""\b(butter|eggs?|milk|cheese|cream|honey)\b""", RegexOption.IGNORE_CASE)

    @Test
    fun allVeganSeedRecipes_containNoButterEggsMilkCheeseCreamOrHoneyExceptCoconutMilk() {
        val veganRecipes = SeedRecipes.all().filter { entity ->
            val tags = json.decodeFromString<List<String>>(entity.dietaryTagsJson)
            tags.any { it.equals("Vegan", ignoreCase = true) }
        }
        assertTrue("Expected at least one Vegan seed recipe", veganRecipes.isNotEmpty())

        veganRecipes.forEach { entity ->
            val ingredients = json.decodeFromString<List<SerializedIngredient>>(entity.ingredientsJson)
            val steps = json.decodeFromString<List<SerializedStep>>(entity.stepsJson)

            ingredients.forEach { ing ->
                val sanitizedName = sanitizeAllowedVeganPhrases(ing.name)
                val sanitizedNorm = sanitizeAllowedVeganPhrases(ing.normalizedName)
                assertFalse(
                    "Vegan recipe '${entity.id}' has non-vegan ingredient name: '${ing.name}'",
                    nonVeganTokenRegex.containsMatchIn(sanitizedName)
                )
                assertFalse(
                    "Vegan recipe '${entity.id}' has non-vegan normalized ingredient: '${ing.normalizedName}'",
                    nonVeganTokenRegex.containsMatchIn(sanitizedNorm)
                )
            }

            steps.forEach { step ->
                val sanitizedStep = sanitizeAllowedVeganPhrases(step.instruction)
                assertFalse(
                    "Vegan recipe '${entity.id}' step ${step.order} mentions non-vegan ingredient: '${step.instruction}'",
                    nonVeganTokenRegex.containsMatchIn(sanitizedStep)
                )
            }

            val sanitizedDesc = sanitizeAllowedVeganPhrases(entity.description)
            assertFalse(
                "Vegan recipe '${entity.id}' description mentions non-vegan ingredient: '${entity.description}'",
                nonVeganTokenRegex.containsMatchIn(sanitizedDesc)
            )
        }
    }

    private fun sanitizeAllowedVeganPhrases(text: String): String = text
        .replace(Regex("coconut\\s+milk", RegexOption.IGNORE_CASE), "")
        .replace(Regex("egg[-\\s]free", RegexOption.IGNORE_CASE), "")

    @Test
    fun chapatiAndUgaliRosti_useOilOnly() {
        val byId = SeedRecipes.all().associateBy { it.id }

        val chapati = requireNotNull(byId["chapati"])
        val chapatiIngredients = json.decodeFromString<List<SerializedIngredient>>(chapati.ingredientsJson)
        val chapatiSteps = json.decodeFromString<List<SerializedStep>>(chapati.stepsJson)
        assertTrue(chapatiIngredients.any { it.normalizedName == "oil" })
        assertTrue(chapatiIngredients.none { it.name.contains("butter", ignoreCase = true) || it.normalizedName.contains("butter", ignoreCase = true) })
        assertTrue(chapatiSteps.none { it.instruction.contains("butter", ignoreCase = true) })

        val rosti = requireNotNull(byId["ugali-rosti"])
        val rostiIngredients = json.decodeFromString<List<SerializedIngredient>>(rosti.ingredientsJson)
        val rostiSteps = json.decodeFromString<List<SerializedStep>>(rosti.stepsJson)
        assertTrue(rostiIngredients.any { it.normalizedName == "oil" })
        assertTrue(rostiIngredients.none { it.name.contains("butter", ignoreCase = true) || it.normalizedName.contains("butter", ignoreCase = true) })
        assertTrue(rostiSteps.none { it.instruction.contains("butter", ignoreCase = true) })
        assertEquals(2, CuisineDatabase.MIGRATION_1_2.endVersion)
        assertEquals(1, CuisineDatabase.MIGRATION_1_2.startVersion)
    }

    @Test
    fun veganChecker_allowsCoconutMilkAndRejectsDairyOrHoney() {
        val coconutOnly = "Thick coconut milk".replace(Regex("coconut\\s+milk", RegexOption.IGNORE_CASE), "")
        assertFalse(nonVeganTokenRegex.containsMatchIn(coconutOnly))
        assertTrue(nonVeganTokenRegex.containsMatchIn("whole milk"))
        assertTrue(nonVeganTokenRegex.containsMatchIn("butter"))
        assertTrue(nonVeganTokenRegex.containsMatchIn("egg"))
        assertTrue(nonVeganTokenRegex.containsMatchIn("eggs"))
        assertTrue(nonVeganTokenRegex.containsMatchIn("cheese"))
        assertTrue(nonVeganTokenRegex.containsMatchIn("heavy cream"))
        assertTrue(nonVeganTokenRegex.containsMatchIn("honey"))
    }

    @Test
    fun phase5bBatch1Recipes_matchApprovedDetailsAndHaveNoInventedRatings() {
        val all = SeedRecipes.all()
        assertEquals(29, all.size)
        assertEquals(29, all.map { it.id }.toSet().size)

        val byId = all.associateBy { it.id }
        val batchIds = CuisineDatabase.PHASE_5B_BATCH_1_IDS
        assertEquals(8, batchIds.size)

        batchIds.forEach { id ->
            val recipe = requireNotNull(byId[id]) { "Missing batch 1 recipe: $id" }
            assertEquals("New recipe '$id' must have rating 0f", 0f, recipe.rating, 0f)
            assertTrue("New recipe '$id' must state servings in description", recipe.description.contains("Serves "))
            val steps = json.decodeFromString<List<SerializedStep>>(recipe.stepsJson)
            assertEquals(
                "Step times should sum to cookTimeMinutes for '$id'",
                recipe.cookTimeMinutes,
                steps.sumOf { it.timeMinutes }
            )
        }

        // Beef pilau final rules
        val pilau = requireNotNull(byId["beef-pilau"])
        assertEquals(110, pilau.cookTimeMinutes)
        val pilauSteps = json.decodeFromString<List<SerializedStep>>(pilau.stepsJson)
        val braiseStep = requireNotNull(pilauSteps.find { it.title.contains("Braise", ignoreCase = true) })
        assertEquals(60, braiseStep.timeMinutes)
        assertTrue(pilau.ingredientsJson.contains("Halal beef", ignoreCase = true))
        assertTrue(pilau.ingredientsJson.contains("check the label is gluten-free and halal", ignoreCase = true))
        assertTrue(pilauSteps.any { it.instruction.contains("3 cups total", ignoreCase = true) })

        // Ugali final rules
        val ugali = requireNotNull(byId["sukuma-wiki-ugali"])
        assertEquals(30, ugali.cookTimeMinutes)
        val ugaliIngredients = json.decodeFromString<List<SerializedIngredient>>(ugali.ingredientsJson)
        assertTrue(ugaliIngredients.any { it.normalizedName == "water" && it.quantity.contains("4½ cups") })
        val ugaliSteps = json.decodeFromString<List<SerializedStep>>(ugali.stepsJson)
        val ugaliStep = requireNotNull(ugaliSteps.find { it.title.contains("Ugali", ignoreCase = true) })
        assertEquals(15, ugaliStep.timeMinutes)
        assertTrue(ugaliStep.instruction.contains("4½ cups"))

        // Bean soaking & boiling warnings
        listOf("githeri", "maharagwe-nazi").forEach { id ->
            val recipe = requireNotNull(byId[id])
            assertTrue(recipe.description.contains("soak overnight and boil thoroughly", ignoreCase = true))
            assertTrue(recipe.ingredientsJson.contains("soak overnight and boil thoroughly", ignoreCase = true))
        }

        // Vegetarian, halal-suitable feta
        val salad = requireNotNull(byId["mediterranean-chickpea-salad"])
        assertTrue(salad.description.contains("vegetarian, halal-suitable feta", ignoreCase = true))
        assertTrue(salad.ingredientsJson.contains("vegetarian, halal-suitable feta", ignoreCase = true))
        assertFalse(json.decodeFromString<List<String>>(salad.dietaryTagsJson).contains("Vegan"))

        // Mandazi not Gluten-Free
        val mandaziTags = json.decodeFromString<List<String>>(requireNotNull(byId["mandazi"]).dietaryTagsJson)
        assertFalse(mandaziTags.contains("Gluten-Free"))

        // High Protein dropped from egg stir-fry and lentil soup
        val eggTags = json.decodeFromString<List<String>>(requireNotNull(byId["tomato-egg-stir-fry"]).dietaryTagsJson)
        assertFalse(eggTags.contains("High Protein"))
        val soup = requireNotNull(byId["shorbat-adas"])
        val soupTags = json.decodeFromString<List<String>>(soup.dietaryTagsJson)
        assertFalse(soupTags.contains("High Protein"))
        assertTrue(soup.ingredientsJson.contains("check the label is gluten-free and halal", ignoreCase = true))

        // Cuisine filters added
        val filterIds = CuisineCatalogMeta.categories.map { it.id }.toSet()
        assertTrue(filterIds.containsAll(setOf("Chinese", "Mediterranean", "Middle Eastern")))
    }

    @Test
    fun migration2To3_insertsOnlyNewRecipesWithInsertOrIgnore_preservingExistingUserData() {
        assertEquals(2, CuisineDatabase.MIGRATION_2_3.startVersion)
        assertEquals(3, CuisineDatabase.MIGRATION_2_3.endVersion)

        // Simulated v2 database state with user-saved recipe and existing non-recipe rows.
        val recipeRows = mutableMapOf<String, Boolean>("ugali-choma" to true, "chapati" to true, "githeri" to true)
        val pantryItems = mutableSetOf("tomato", "onion")
        val cookedHistory = mutableListOf("ugali-choma")
        val chatMessages = mutableListOf("welcome-1")
        val recordedSql = mutableListOf<Pair<String, Array<Any?>>>()

        val fakeDb = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.size == 2) {
                val sql = args[0] as String
                @Suppress("UNCHECKED_CAST")
                val bindArgs = args[1] as Array<Any?>
                recordedSql.add(sql to bindArgs)

                // Simulate INSERT OR IGNORE on recipes primary key `id` (arg index 0).
                val normalizedSql = sql.replace(Regex("\\s+"), " ").trim().uppercase()
                assertTrue("Expected INSERT OR IGNORE INTO RECIPES, got: $normalizedSql", normalizedSql.startsWith("INSERT OR IGNORE INTO RECIPES"))
                assertFalse("Must not delete data", normalizedSql.contains("DELETE"))
                assertFalse("Must not drop tables", normalizedSql.contains("DROP"))
                assertFalse("Must not overwrite rows", normalizedSql.contains("REPLACE"))
                assertFalse("Must not update existing rows", normalizedSql.contains("UPDATE"))

                val id = bindArgs[0] as String
                val isSaved = (bindArgs[19] as Int) == 1
                recipeRows.putIfAbsent(id, isSaved)
                null
            } else {
                error("Unexpected DB call during MIGRATION_2_3: ${method.name}")
            }
        } as SupportSQLiteDatabase

        CuisineDatabase.MIGRATION_2_3.migrate(fakeDb)

        // Exactly the 8 new recipes are inserted, each with 20 placeholders matching 20 bound args.
        assertEquals(8, recordedSql.size)
        val insertedIds = recordedSql.map { (_, bindArgs) -> bindArgs[0] as String }.toSet()
        assertEquals(CuisineDatabase.PHASE_5B_BATCH_1_IDS, insertedIds)
        recordedSql.forEach { (sql, bindArgs) ->
            assertEquals(20, sql.count { it == '?' })
            assertEquals(20, bindArgs.size)
            assertEquals(0f, bindArgs[8] as Float, 0f) // rating
            assertEquals(0, bindArgs[19] as Int) // isSaved
        }

        // Pre-existing saved flags (including an already-present batch ID) and user tables stay untouched.
        assertEquals(true, recipeRows["ugali-choma"])
        assertEquals(true, recipeRows["chapati"])
        assertEquals(true, recipeRows["githeri"]) // preserved by INSERT OR IGNORE
        assertEquals(false, recipeRows["beef-pilau"])
        assertEquals(10, recipeRows.size) // 2 original + 8 batch IDs (no duplicate githeri)
        assertEquals(setOf("tomato", "onion"), pantryItems)
        assertEquals(listOf("ugali-choma"), cookedHistory)
        assertEquals(listOf("welcome-1"), chatMessages)
    }

    @Test
    fun phase5bBatch2Recipes_matchMarkdownSpecAndReclassifyExistingCuisines() {
        val byId = SeedRecipes.all().associateBy { it.id }

        // Reclassified existing recipes
        assertEquals("African", requireNotNull(byId["wali-pilau"]).cuisine)
        assertEquals("Middle Eastern", requireNotNull(byId["shakshuka"]).cuisine)

        data class ExpectedSpec(
            val id: String,
            val cuisine: String,
            val minutes: Int,
            val difficulty: String,
            val calories: Int,
            val protein: String,
            val carbs: String,
            val fat: String,
            val tags: List<String>
        )

        val expected = listOf(
            ExpectedSpec("chipsi-mayai", "African", 35, "Easy", 530, "18g", "46g", "31g", listOf("Vegetarian", "Halal", "Gluten-Free")),
            ExpectedSpec("vitumbua", "African", 105, "Medium", 395, "6g", "62g", "14g", listOf("Vegan", "Vegetarian", "Halal", "Gluten-Free")),
            ExpectedSpec("ndizi-nyama", "African", 110, "Medium", 620, "31g", "55g", "32g", listOf("Halal", "Gluten-Free")),
            ExpectedSpec("mchicha-na-karanga", "African", 20, "Easy", 205, "9g", "11g", "15g", listOf("Vegan", "Vegetarian", "Halal", "Gluten-Free")),
            ExpectedSpec("chana-masala", "Indian", 35, "Easy", 290, "13g", "40g", "10g", listOf("Vegan", "Vegetarian", "Halal", "Gluten-Free")),
            ExpectedSpec("egg-fried-rice", "Chinese", 15, "Easy", 470, "14g", "67g", "16g", listOf("Vegetarian", "Halal", "Gluten-Free")),
            ExpectedSpec("black-bean-tacos", "Mexican", 25, "Easy", 450, "16g", "66g", "16g", listOf("Vegan", "Vegetarian", "Halal", "Gluten-Free")),
            ExpectedSpec("spaghetti-aglio-e-olio", "Italian", 20, "Easy", 540, "14g", "75g", "21g", listOf("Vegan", "Vegetarian", "Halal"))
        )

        assertEquals(CuisineDatabase.PHASE_5B_BATCH_2_IDS, expected.map { it.id }.toSet())

        expected.forEach { spec ->
            val recipe = requireNotNull(byId[spec.id]) { "Missing Batch 2 recipe: ${spec.id}" }
            assertEquals(spec.cuisine, recipe.cuisine)
            assertEquals(spec.minutes, recipe.cookTimeMinutes)
            assertEquals(spec.difficulty, recipe.difficulty)
            assertEquals(spec.calories, recipe.calories)
            assertEquals(0f, recipe.rating, 0f)
            assertEquals(spec.protein, recipe.protein)
            assertEquals(spec.carbs, recipe.carbs)
            assertEquals(spec.fat, recipe.fat)
            assertEquals(spec.tags, json.decodeFromString<List<String>>(recipe.dietaryTagsJson))
            assertTrue("Recipe '${spec.id}' must state servings", recipe.description.contains("Serves "))
            val steps = json.decodeFromString<List<SerializedStep>>(recipe.stepsJson)
            assertEquals(spec.minutes, steps.sumOf { it.timeMinutes })
        }

        // Required notes and allergen/safety callouts
        assertTrue(requireNotNull(byId["chipsi-mayai"]).description.contains("shared oil may contain gluten", ignoreCase = true))
        assertTrue(requireNotNull(byId["vitumbua"]).description.contains("overnight soak", ignoreCase = true))
        assertTrue(requireNotNull(byId["mchicha-na-karanga"]).description.contains("Allergen: contains peanuts", ignoreCase = true))
        assertTrue(requireNotNull(byId["chana-masala"]).description.contains("Check spice labels for gluten", ignoreCase = true))
        assertTrue(requireNotNull(byId["egg-fried-rice"]).description.contains("refrigerate cooked rice within 1 hour and use it within a day", ignoreCase = true))
    }

    @Test
    fun phase5bBatch2DietaryTags_matchIngredientRules() {
        val meatSeafoodRegex = Regex("""\b(beef|pork|bacon|ham|chicken|lamb|goat|fish|tilapia|shrimp|prawn|liver|tripe|oxtail|dagaa|omena)\b""", RegexOption.IGNORE_CASE)
        val halalForbiddenRegex = Regex("""\b(pork|bacon|ham|lard|gelatin|gelatine|wine|beer|rum|vodka|whiskey|brandy|mirin|sake|alcohol)\b""", RegexOption.IGNORE_CASE)
        val glutenForbiddenRegex = Regex("""\b(wheat|barley|rye|spelt|semolina|couscous|bulgur|spaghetti|pasta|bread|flour|soy\s+sauce|tortilla|tortillas|mandazi|chapati|naan|roti)\b""", RegexOption.IGNORE_CASE)

        val byId = SeedRecipes.all().associateBy { it.id }

        CuisineDatabase.PHASE_5B_BATCH_2_IDS.forEach { id ->
            val recipe = requireNotNull(byId[id])
            val tags = json.decodeFromString<List<String>>(recipe.dietaryTagsJson).toSet()
            val ingredients = json.decodeFromString<List<SerializedIngredient>>(recipe.ingredientsJson)
            val ingText = ingredients.joinToString(" | ") { it.name }

            if ("Vegan" in tags) {
                val safeVeganText = sanitizeAllowedVeganPhrases(ingText)
                assertFalse("Vegan '$id' has dairy/egg/honey: $ingText", nonVeganTokenRegex.containsMatchIn(safeVeganText))
                assertFalse("Vegan '$id' has meat/seafood: $ingText", meatSeafoodRegex.containsMatchIn(ingText))
            }
            if ("Vegetarian" in tags) {
                assertFalse("Vegetarian '$id' has meat/seafood: $ingText", meatSeafoodRegex.containsMatchIn(ingText))
            }
            if ("Halal" in tags) {
                assertFalse("Halal '$id' has forbidden term: $ingText", halalForbiddenRegex.containsMatchIn(ingText))
            }
            if ("Gluten-Free" in tags) {
                val safeGfText = ingText
                    .replace(Regex("gluten[-\\s]free,?\\s*(halal\\s+)?soy\\s+sauce", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("100%\\s+corn\\s+tortillas?", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("corn\\s+tortillas?", RegexOption.IGNORE_CASE), "")
                assertFalse("Gluten-Free '$id' has gluten ingredient: $ingText", glutenForbiddenRegex.containsMatchIn(safeGfText))
            }
        }

        // Explicit negative assertions for non-qualifying dishes
        val spaghettiTags = json.decodeFromString<List<String>>(requireNotNull(byId["spaghetti-aglio-e-olio"]).dietaryTagsJson)
        assertFalse(spaghettiTags.contains("Gluten-Free"))

        val chipsiTags = json.decodeFromString<List<String>>(requireNotNull(byId["chipsi-mayai"]).dietaryTagsJson)
        assertFalse(chipsiTags.contains("Vegan"))

        val friedRiceTags = json.decodeFromString<List<String>>(requireNotNull(byId["egg-fried-rice"]).dietaryTagsJson)
        assertFalse(friedRiceTags.contains("Vegan"))

        val ndiziTags = json.decodeFromString<List<String>>(requireNotNull(byId["ndizi-nyama"]).dietaryTagsJson)
        assertFalse(ndiziTags.contains("Vegetarian"))
        assertFalse(ndiziTags.contains("Vegan"))

        // Safe phrase check for egg-free
        assertFalse(nonVeganTokenRegex.containsMatchIn(sanitizeAllowedVeganPhrases("Spaghetti (egg-free)")))
        assertTrue(nonVeganTokenRegex.containsMatchIn(sanitizeAllowedVeganPhrases("Eggs")))
    }

    @Test
    fun migration3To4_insertsBatch2AndReclassifiesTwoCuisines_preservingExistingUserData() {
        assertEquals(3, CuisineDatabase.MIGRATION_3_4.startVersion)
        assertEquals(4, CuisineDatabase.MIGRATION_3_4.endVersion)

        data class RowState(val cuisine: String, val isSaved: Boolean)

        val recipeRows = mutableMapOf(
            "ugali-choma" to RowState("African", true),
            "wali-pilau" to RowState("Indian", true),
            "shakshuka" to RowState("Mexican", true),
            "chipsi-mayai" to RowState("African", true) // pre-existing row must not be overwritten
        )
        val pantryItems = mutableSetOf("garlic", "rice")
        val cookedHistory = mutableListOf("wali-pilau")
        val chatMessages = mutableListOf("msg-1")

        val insertCalls = mutableListOf<Pair<String, Array<Any?>>>()
        val updateCalls = mutableListOf<Pair<String, Array<Any?>>>()

        val fakeDb = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.size == 2) {
                val sql = args[0] as String
                @Suppress("UNCHECKED_CAST")
                val bindArgs = args[1] as Array<Any?>
                val normalizedSql = sql.replace(Regex("\\s+"), " ").trim().uppercase()

                assertFalse("Must not delete data", normalizedSql.contains("DELETE"))
                assertFalse("Must not drop tables", normalizedSql.contains("DROP"))
                assertFalse("Must not replace rows", normalizedSql.contains("REPLACE"))

                when {
                    normalizedSql.startsWith("INSERT OR IGNORE INTO RECIPES") -> {
                        insertCalls.add(sql to bindArgs)
                        val id = bindArgs[0] as String
                        val cuisine = bindArgs[3] as String
                        val isSaved = (bindArgs[19] as Int) == 1
                        recipeRows.putIfAbsent(id, RowState(cuisine, isSaved))
                    }
                    normalizedSql == "UPDATE RECIPES SET CUISINE = ? WHERE ID = ?" -> {
                        updateCalls.add(sql to bindArgs)
                        val newCuisine = bindArgs[0] as String
                        val id = bindArgs[1] as String
                        val existing = recipeRows[id]
                        if (existing != null) {
                            recipeRows[id] = existing.copy(cuisine = newCuisine)
                        }
                    }
                    else -> error("Unexpected SQL in MIGRATION_3_4: $normalizedSql")
                }
                null
            } else {
                error("Unexpected DB call during MIGRATION_3_4: ${method.name}")
            }
        } as SupportSQLiteDatabase

        CuisineDatabase.MIGRATION_3_4.migrate(fakeDb)

        // Exactly 8 new recipes inserted, each with 20 placeholders, rating 0f, isSaved 0.
        assertEquals(8, insertCalls.size)
        assertEquals(CuisineDatabase.PHASE_5B_BATCH_2_IDS, insertCalls.map { it.second[0] as String }.toSet())
        insertCalls.forEach { (sql, bindArgs) ->
            assertEquals(20, sql.count { it == '?' })
            assertEquals(20, bindArgs.size)
            assertEquals(0f, bindArgs[8] as Float, 0f)
            assertEquals(0, bindArgs[19] as Int)
        }

        // Exactly 2 cuisine updates, touching only cuisine column.
        assertEquals(2, updateCalls.size)
        assertEquals(
            mapOf("wali-pilau" to "African", "shakshuka" to "Middle Eastern"),
            updateCalls.associate { (it.second[1] as String) to (it.second[0] as String) }
        )

        // Existing saved flags and tables preserved; cuisines updated.
        assertEquals(RowState("African", true), recipeRows["ugali-choma"])
        assertEquals(RowState("African", true), recipeRows["wali-pilau"])
        assertEquals(RowState("Middle Eastern", true), recipeRows["shakshuka"])
        assertEquals(RowState("African", true), recipeRows["chipsi-mayai"]) // preserved
        assertEquals(RowState("Italian", false), recipeRows["spaghetti-aglio-e-olio"])
        assertEquals(11, recipeRows.size) // 3 existing + 7 new (chipsi-mayai already existed)
        assertEquals(setOf("garlic", "rice"), pantryItems)
        assertEquals(listOf("wali-pilau"), cookedHistory)
        assertEquals(listOf("msg-1"), chatMessages)
    }

    @Test
    fun allSeedRecipes_haveZeroRating() {
        val all = SeedRecipes.all()
        assertEquals(29, all.size)
        all.forEach { recipe ->
            assertEquals("Recipe '${recipe.id}' must have rating 0f", 0f, recipe.rating, 0f)
        }
    }

    @Test
    fun migration4To5_resetsRatingsToZero_preservingAllUserData() {
        assertEquals(4, CuisineDatabase.MIGRATION_4_5.startVersion)
        assertEquals(5, CuisineDatabase.MIGRATION_4_5.endVersion)

        data class RowState(val rating: Float, val isSaved: Boolean, val title: String)

        val recipeRows = mutableMapOf(
            "ugali-choma" to RowState(5.0f, true, "Ugali & Nyama Choma"),
            "chapati" to RowState(4.8f, true, "Chapati"),
            "wali-pilau" to RowState(4.9f, false, "Coconut Pilau Rice"),
            "githeri" to RowState(0f, true, "Githeri")
        )
        val pantryItems = mutableSetOf("tomato", "onion", "garlic")
        val cookedHistory = mutableListOf("ugali-choma", "chapati")
        val chatMessages = mutableListOf("msg-1", "msg-2")
        val recordedSql = mutableListOf<String>()

        val fakeDb = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.size == 1) {
                val sql = args[0] as String
                val normalizedSql = sql.replace(Regex("\\s+"), " ").trim().uppercase()
                recordedSql.add(normalizedSql)

                assertFalse("Must not delete data", normalizedSql.contains("DELETE"))
                assertFalse("Must not drop tables", normalizedSql.contains("DROP"))
                assertFalse("Must not replace rows", normalizedSql.contains("REPLACE"))
                assertEquals("UPDATE RECIPES SET RATING = 0", normalizedSql)

                recipeRows.replaceAll { _, state -> state.copy(rating = 0f) }
                null
            } else {
                error("Unexpected DB call during MIGRATION_4_5: ${method.name}")
            }
        } as SupportSQLiteDatabase

        CuisineDatabase.MIGRATION_4_5.migrate(fakeDb)

        assertEquals(listOf("UPDATE RECIPES SET RATING = 0"), recordedSql)
        assertEquals(RowState(0f, true, "Ugali & Nyama Choma"), recipeRows["ugali-choma"])
        assertEquals(RowState(0f, true, "Chapati"), recipeRows["chapati"])
        assertEquals(RowState(0f, false, "Coconut Pilau Rice"), recipeRows["wali-pilau"])
        assertEquals(RowState(0f, true, "Githeri"), recipeRows["githeri"])
        assertEquals(setOf("tomato", "onion", "garlic"), pantryItems)
        assertEquals(listOf("ugali-choma", "chapati"), cookedHistory)
        assertEquals(listOf("msg-1", "msg-2"), chatMessages)
    }
}
