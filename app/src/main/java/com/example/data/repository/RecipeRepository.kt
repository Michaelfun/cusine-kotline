package com.example.data.repository

import com.example.data.db.CookedHistoryEntity
import com.example.data.db.CuisineDao
import com.example.data.db.CuisineDatabase
import com.example.data.db.PantryItemEntity
import com.example.data.db.RecipeEntity
import com.example.data.db.SerializedIngredient
import com.example.data.db.SerializedStep
import com.example.data.model.CookedHistoryItem
import com.example.data.model.CookingStep
import com.example.data.model.Recipe
import com.example.data.model.RecipeIngredient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class RecipeRepository(private val dao: CuisineDao) {
    private val json = Json { ignoreUnknownKeys = true }

    val recipes: Flow<List<Recipe>> = dao.observeAllRecipes().map { entities ->
        entities.map { it.toDomain() }
    }

    val pantryItems: Flow<List<String>> = dao.observePantryItems().map { list ->
        list.map { it.displayName }
    }

    val cookedHistory: Flow<List<CookedHistoryItem>> = dao.observeCookedHistory().map { list ->
        list.map {
            CookedHistoryItem(
                id = it.id,
                recipeId = it.recipeId,
                recipeTitle = it.recipeTitle,
                imageKey = it.imageKey,
                cookTimeMinutes = it.cookTimeMinutes,
                calories = it.calories,
                cookedAtMillis = it.cookedAtMillis
            )
        }
    }

    fun observeRecipe(id: String): Flow<Recipe?> = dao.observeRecipeById(id).map { it?.toDomain() }

    suspend fun ensureSeeded() {
        CuisineDatabase.seedIfNeeded(dao)
    }

    suspend fun toggleSaved(recipeId: String) {
        dao.toggleRecipeSaved(recipeId)
    }

    suspend fun addPantryIngredient(raw: String) {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return
        val normalized = normalizeIngredient(cleaned)
        dao.insertPantryItem(
            PantryItemEntity(
                normalizedName = normalized,
                displayName = cleaned.replaceFirstChar { it.uppercase() }
            )
        )
    }

    suspend fun removePantryIngredient(displayName: String) {
        dao.deletePantryItem(normalizeIngredient(displayName))
    }

    suspend fun clearPantry() {
        dao.clearPantry()
    }

    suspend fun recordCookedMeal(recipe: Recipe) {
        dao.insertCookedHistory(
            CookedHistoryEntity(
                recipeId = recipe.id,
                recipeTitle = recipe.title,
                imageKey = recipe.imageKey,
                cookTimeMinutes = recipe.cookTimeMinutes,
                calories = recipe.calories,
                cookedAtMillis = System.currentTimeMillis()
            )
        )
    }

    /**
     * Delegates to pure-Kotlin RecipeMatcher implementing cuisine_master_context_v4.md Section 4.
     */
    fun rankRecipesByPantry(
        allRecipes: List<Recipe>,
        pantryNames: List<String>,
        favoriteCuisines: Set<String>,
        dietaryPreferences: Set<String>
    ): List<Recipe> = com.example.data.matching.RecipeMatcher.rankRecipesByPantry(
        allRecipes = allRecipes,
        pantryNames = pantryNames,
        favoriteCuisines = favoriteCuisines,
        dietaryPreferences = dietaryPreferences
    )

    fun normalizeIngredient(raw: String): String =
        com.example.data.matching.RecipeMatcher.normalizeIngredient(raw)

    private fun RecipeEntity.toDomain(): Recipe {
        val dietary = runCatching { json.decodeFromString<List<String>>(dietaryTagsJson) }.getOrDefault(emptyList())
        val ingredients = runCatching {
            json.decodeFromString<List<SerializedIngredient>>(ingredientsJson).map {
                RecipeIngredient(it.name, it.normalizedName, it.quantity, it.optional)
            }
        }.getOrDefault(emptyList())
        val steps = runCatching {
            json.decodeFromString<List<SerializedStep>>(stepsJson).map {
                CookingStep(it.order, it.title, it.instruction, it.timeMinutes)
            }
        }.getOrDefault(emptyList())

        return Recipe(
            id = id,
            title = title,
            description = description,
            cuisine = cuisine,
            regionTag = regionTag,
            difficulty = difficulty,
            cookTimeMinutes = cookTimeMinutes,
            calories = calories,
            rating = rating,
            protein = protein,
            carbs = carbs,
            fat = fat,
            imageKey = imageKey,
            isFeatured = isFeatured,
            isTrending = isTrending,
            badgeText = badgeText,
            dietaryTags = dietary,
            ingredients = ingredients,
            steps = steps,
            isSaved = isSaved
        )
    }
}
