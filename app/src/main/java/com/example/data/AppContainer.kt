package com.example.data

import android.content.Context
import com.example.data.db.CuisineDatabase
import com.example.data.prefs.UserPrefsRepository
import com.example.data.repository.AiChefRepository
import com.example.data.repository.RecipeRepository

class AppContainer(context: Context) {
    private val database = CuisineDatabase.getInstance(context)
    private val dao = database.cuisineDao()

    val recipeRepository = RecipeRepository(dao)
    val aiChefRepository = AiChefRepository(dao)
    val userPrefsRepository = UserPrefsRepository(context)
}
