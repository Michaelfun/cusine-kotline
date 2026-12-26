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
                val sanitizedName = ing.name.replace(Regex("coconut\\s+milk", RegexOption.IGNORE_CASE), "")
                val sanitizedNorm = ing.normalizedName.replace(Regex("coconut\\s+milk", RegexOption.IGNORE_CASE), "")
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
                val sanitizedStep = step.instruction.replace(Regex("coconut\\s+milk", RegexOption.IGNORE_CASE), "")
                assertFalse(
                    "Vegan recipe '${entity.id}' step ${step.order} mentions non-vegan ingredient: '${step.instruction}'",
                    nonVeganTokenRegex.containsMatchIn(sanitizedStep)
                )
            }

            val sanitizedDesc = entity.description.replace(Regex("coconut\\s+milk", RegexOption.IGNORE_CASE), "")
            assertFalse(
                "Vegan recipe '${entity.id}' description mentions non-vegan ingredient: '${entity.description}'",
                nonVeganTokenRegex.containsMatchIn(sanitizedDesc)
            )
        }
    }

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
        assertEquals(21, all.size)
        assertEquals(21, all.map { it.id }.toSet().size)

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
}
