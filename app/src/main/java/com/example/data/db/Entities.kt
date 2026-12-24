package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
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
    val isFeatured: Boolean,
    val isTrending: Boolean,
    val badgeText: String?,
    val dietaryTagsJson: String,
    val ingredientsJson: String,
    val stepsJson: String,
    val isSaved: Boolean = false
)

@Entity(tableName = "pantry_items")
data class PantryItemEntity(
    @PrimaryKey val normalizedName: String,
    val displayName: String,
    val addedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "cooked_history")
data class CookedHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: String,
    val recipeTitle: String,
    val imageKey: String,
    val cookTimeMinutes: Int,
    val calories: Int,
    val cookedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val isFromUser: Boolean,
    val text: String,
    val timestampMillis: Long,
    val suggestedRecipeId: String? = null,
    val suggestedRecipeTitle: String? = null,
    val suggestedRecipeMeta: String? = null,
    val suggestedRecipeImageKey: String? = null
)
