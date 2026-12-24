package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val cuisine: String,
    val regionTag: String,
    val difficulty: String,
    val cookTimeMinutes: Int,
    val calories: Int,
    val rating: Float,
    val protein: String,
    val carbs: String,
    val fat: String,
    val imageKey: String,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val badgeText: String? = null,
    val dietaryTags: List<String> = emptyList(),
    val ingredients: List<RecipeIngredient> = emptyList(),
    val steps: List<CookingStep> = emptyList(),
    val isSaved: Boolean = false,
    val matchScore: Float = 0f,
    val matchedIngredientsCount: Int = 0
)

data class RecipeIngredient(
    val name: String,
    val normalizedName: String,
    val quantity: String,
    val optional: Boolean = false
)

data class CookingStep(
    val order: Int,
    val title: String,
    val instruction: String,
    val timeMinutes: Int
)

data class CookedHistoryItem(
    val id: Long,
    val recipeId: String,
    val recipeTitle: String,
    val imageKey: String,
    val cookTimeMinutes: Int,
    val calories: Int,
    val cookedAtMillis: Long
)

data class CuisineCategory(
    val id: String,
    val label: String,
    val emoji: String,
    val description: String
)

data class PantrySuggestion(
    val id: Int,
    val emoji: String,
    val label: String,
    val category: String
)

data class SkillLevelOption(
    val id: String,
    val title: String,
    val description: String
)

data class ChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val suggestedRecipeId: String? = null,
    val suggestedRecipeTitle: String? = null,
    val suggestedRecipeMeta: String? = null,
    val suggestedRecipeImageKey: String? = null,
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

data class UserProfile(
    val name: String = "Julian Thorne",
    val email: String = "julian@cuisine.app",
    val bio: String = "Home Chef & East African Food Enthusiast",
    val skillLevel: String = "Home Cook",
    val dietaryPreferences: Set<String> = setOf("Halal", "Gluten-tolerant"),
    val favoriteCuisines: Set<String> = setOf("African", "Italian"),
    val streakDays: Int = 7,
    val xp: Int = 620,
    val xpTarget: Int = 1000,
    val cookedCount: Int = 124,
    val followersLabel: String = "1.2k",
    val hasCompletedOnboarding: Boolean = false,
    val isSignedIn: Boolean = true
)

@DrawableRes
fun resolveRecipeImage(imageKey: String): Int = when (imageKey) {
    "ugali_choma" -> R.drawable.img_ugali_choma
    "ugali_rosti" -> R.drawable.img_ugali_rosti
    "ugali_samaki" -> R.drawable.img_ugali_samaki
    "wali_kuku" -> R.drawable.img_wali_kuku
    "wali_pilau" -> R.drawable.img_wali_pilau
    "chapati" -> R.drawable.img_chapati
    "burger" -> R.drawable.img_burger
    "nyama_choma" -> R.drawable.img_nyama_choma
    "chicken_wings" -> R.drawable.img_chicken_wings
    "shakshuka" -> R.drawable.img_shakshuka
    "summer_roll" -> R.drawable.img_summer_roll
    "quinoa_bowl" -> R.drawable.img_quinoa_bowl
    "tuscan_pasta" -> R.drawable.img_tuscan_pasta
    "hero_welcome" -> R.drawable.img_hero_welcome
    else -> R.drawable.img_tuscan_pasta
}

object CuisineCatalogMeta {
    val categories = listOf(
        CuisineCategory("All", "All", "🍽️", "Handpicked recipes from every kitchen"),
        CuisineCategory("African", "African", "🍖", "Bold East African & continental classics"),
        CuisineCategory("Healthy", "Healthy", "🥗", "Wholesome, fresh, nutrient-rich bowls"),
        CuisineCategory("Italian", "Italian", "🍝", "Creamy comfort pastas and rustic sauces"),
        CuisineCategory("Mexican", "Mexican", "🌮", "Vibrant spiced skillets and street eats"),
        CuisineCategory("Asian", "Asian", "🍣", "Crisp wraps, rice, and aromatic glazes"),
        CuisineCategory("Indian", "Indian", "🫓", "Warm cardamom, coconut, and layered breads"),
        CuisineCategory("American", "American", "🍔", "Smoky grills and crispy comfort bites")
    )

    val pantrySuggestions = listOf(
        PantrySuggestion(1, "🍗", "Chicken", "protein"),
        PantrySuggestion(2, "🥩", "Beef", "protein"),
        PantrySuggestion(3, "🐟", "Fish", "protein"),
        PantrySuggestion(4, "🥚", "Eggs", "protein"),
        PantrySuggestion(5, "🫘", "Chickpeas", "protein"),
        PantrySuggestion(6, "🧅", "Onion", "veg"),
        PantrySuggestion(7, "🍅", "Tomato", "veg"),
        PantrySuggestion(8, "🥦", "Spinach", "veg"),
        PantrySuggestion(9, "🥑", "Avocado", "veg"),
        PantrySuggestion(10, "🥭", "Mango", "veg"),
        PantrySuggestion(11, "🧄", "Garlic", "pantry"),
        PantrySuggestion(12, "🥥", "Coconut Milk", "pantry"),
        PantrySuggestion(13, "🌶️", "Chilli", "pantry"),
        PantrySuggestion(14, "🧂", "Salt", "pantry"),
        PantrySuggestion(15, "🧈", "Butter", "dairy"),
        PantrySuggestion(16, "🧀", "Cheese", "dairy"),
        PantrySuggestion(17, "🥛", "Cream", "dairy"),
        PantrySuggestion(18, "🌾", "Rice", "grain"),
        PantrySuggestion(19, "🌽", "Maize Flour", "grain"),
        PantrySuggestion(20, "🫓", "Flour", "grain"),
        PantrySuggestion(21, "🍝", "Pasta", "grain")
    )

    val pantryCategories = listOf(
        "all" to "All",
        "protein" to "Protein",
        "veg" to "Veg",
        "dairy" to "Dairy",
        "pantry" to "Pantry",
        "grain" to "Grains"
    )

    val skillLevels = listOf(
        SkillLevelOption("Beginner", "Beginner", "Starting with the basics"),
        SkillLevelOption("Home Cook", "Home Cook", "Comfortable with everyday meals"),
        SkillLevelOption("Advanced", "Advanced", "Mastering techniques & flavors"),
        SkillLevelOption("Chef", "Chef", "Professional or culinary expert")
    )

    val dietaryOptions = listOf(
        "Halal", "Vegetarian", "Vegan", "Gluten-Free", "Gluten-tolerant", "Low Carb", "High Protein"
    )

    val quickAiReplies = listOf(
        "Substitute for egg?",
        "Dish is too salty!",
        "Shorter version?",
        "Make it spicier",
        "Vegan version?"
    )
}
