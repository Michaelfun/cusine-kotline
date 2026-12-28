package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CookedHistoryItem
import com.example.data.model.Recipe
import com.example.data.model.UserProfile
import com.example.data.matching.PantryQuickAdd
import com.example.data.matching.RecipeMatcher
import com.example.data.prefs.UserPrefsRepository
import com.example.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecipeFilters(
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val maxCookTimeMinutes: Int? = null,
    val difficulty: String? = null,
    val isGridLayout: Boolean = true
)

class CuisineViewModel(
    private val recipeRepository: RecipeRepository,
    private val prefsRepository: UserPrefsRepository
) : ViewModel() {

    val recipes: StateFlow<List<Recipe>> = recipeRepository.recipes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pantryItems: StateFlow<List<String>> = recipeRepository.pantryItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** User-added custom ingredients remembered for quick-add under "Yours", even after removal. */
    val customPantryIngredients: StateFlow<List<String>> = combine(
        prefsRepository.customPantryIngredients,
        pantryItems
    ) { saved, current ->
        PantryQuickAdd.mergeCustomIngredients(saved, current)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cookedHistory: StateFlow<List<CookedHistoryItem>> = recipeRepository.cookedHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Emits null until DataStore completes its first read so Welcome and unfiltered recipes never flash. */
    val loadedUserProfile: StateFlow<UserProfile?> = prefsRepository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _filters = MutableStateFlow(RecipeFilters())
    val filters: StateFlow<RecipeFilters> = _filters.asStateFlow()

    private val _selectedHomeCategory = MutableStateFlow("African")
    val selectedHomeCategory: StateFlow<String> = _selectedHomeCategory.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    /** Recipes strictly passing all selected hard dietary filters once the real profile has loaded. */
    val safeRecipes: StateFlow<List<Recipe>> = combine(recipes, loadedUserProfile) { all, profile ->
        RecipeMatcher.filterForLoadedProfile(all, profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredRecipes: StateFlow<List<Recipe>> = combine(safeRecipes, filters) { safe, f ->
        safe.filter { recipe ->
            val matchesCat = f.selectedCategory == "All" ||
                recipe.cuisine.equals(f.selectedCategory, ignoreCase = true)
            val matchesQuery = f.searchQuery.isBlank() ||
                recipe.title.contains(f.searchQuery, ignoreCase = true) ||
                recipe.cuisine.contains(f.searchQuery, ignoreCase = true) ||
                recipe.regionTag.contains(f.searchQuery, ignoreCase = true) ||
                recipe.ingredients.any { it.name.contains(f.searchQuery, ignoreCase = true) }
            val matchesTime = f.maxCookTimeMinutes == null || recipe.cookTimeMinutes <= f.maxCookTimeMinutes
            val matchesDiff = f.difficulty == null || recipe.difficulty.equals(f.difficulty, ignoreCase = true)
            matchesCat && matchesQuery && matchesTime && matchesDiff
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pantryMatches: StateFlow<List<Recipe>> = combine(
        recipes,
        pantryItems,
        loadedUserProfile
    ) { all, pantry, profile ->
        RecipeMatcher.rankByPantryForLoadedProfile(
            allRecipes = all,
            pantryNames = pantry,
            profile = profile
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedRecipes: StateFlow<List<Recipe>> = combine(recipes) { (all) ->
        all.filter { it.isSaved }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            recipeRepository.ensureSeeded()
        }
    }

    fun selectHomeCategory(category: String) {
        _selectedHomeCategory.value = category
    }

    fun selectExploreCategory(category: String) {
        _filters.value = _filters.value.copy(selectedCategory = category)
    }

    fun updateSearchQuery(query: String) {
        _filters.value = _filters.value.copy(searchQuery = query)
    }

    fun updateFilterCriteria(maxMinutes: Int?, difficulty: String?) {
        _filters.value = _filters.value.copy(maxCookTimeMinutes = maxMinutes, difficulty = difficulty)
    }

    fun toggleExploreLayout() {
        _filters.value = _filters.value.copy(isGridLayout = !_filters.value.isGridLayout)
    }

    fun toggleSaved(recipeId: String) {
        viewModelScope.launch {
            recipeRepository.toggleSaved(recipeId)
        }
    }

    fun addPantryIngredient(name: String) {
        viewModelScope.launch {
            prefsRepository.addCustomPantryIngredients(listOf(name))
            recipeRepository.addPantryIngredient(name)
        }
    }

    fun removePantryIngredient(name: String) {
        viewModelScope.launch {
            prefsRepository.addCustomPantryIngredients(listOf(name))
            recipeRepository.removePantryIngredient(name)
        }
    }

    fun clearPantry() {
        val current = pantryItems.value
        viewModelScope.launch {
            prefsRepository.addCustomPantryIngredients(current)
            recipeRepository.clearPantry()
        }
    }

    fun markRecipeCooked(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepository.recordCookedMeal(recipe)
            prefsRepository.incrementCookedCount()
            _toastMessage.value = "Saved to your cooking diary."
        }
    }

    fun selectSkillLevel(level: String) {
        viewModelScope.launch {
            prefsRepository.updateSkillLevel(level)
        }
    }

    fun updateDietaryPreferences(tags: Set<String>, showToast: Boolean = true) {
        viewModelScope.launch {
            prefsRepository.updateDietaryPreferences(tags)
            if (showToast) {
                _toastMessage.value = "Dietary preferences saved."
            }
        }
    }

    fun updateFavoriteCuisines(cuisines: Set<String>) {
        viewModelScope.launch {
            prefsRepository.updateFavoriteCuisines(cuisines)
        }
    }

    fun updateProfile(name: String, bio: String) {
        viewModelScope.launch {
            prefsRepository.updateProfile(name, bio)
            _toastMessage.value = "Profile updated."
        }
    }

    fun completeOnboardingGuest() {
        viewModelScope.launch {
            prefsRepository.completeOnboardingGuest()
        }
    }

    fun resetOnboarding() {
        viewModelScope.launch {
            prefsRepository.resetOnboarding()
        }
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    class Factory(
        private val recipeRepository: RecipeRepository,
        private val prefsRepository: UserPrefsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CuisineViewModel(recipeRepository, prefsRepository) as T
        }
    }
}
