package com.example.data.db

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
