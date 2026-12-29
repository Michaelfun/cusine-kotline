package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CuisineDao {
    @Query("SELECT * FROM recipes ORDER BY isFeatured DESC, rating DESC")
    fun observeAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    fun observeRecipeById(id: String): Flow<RecipeEntity?>

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getRecipeCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>)

    @Query("UPDATE recipes SET isSaved = NOT isSaved WHERE id = :id")
    suspend fun toggleRecipeSaved(id: String)

    @Query("SELECT * FROM pantry_items ORDER BY addedAtMillis ASC")
    fun observePantryItems(): Flow<List<PantryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPantryItem(item: PantryItemEntity)

    @Query("DELETE FROM pantry_items WHERE normalizedName = :normalizedName")
    suspend fun deletePantryItem(normalizedName: String)

    @Query("DELETE FROM pantry_items")
    suspend fun clearPantry()

    @Query("SELECT * FROM cooked_history ORDER BY cookedAtMillis DESC")
    fun observeCookedHistory(): Flow<List<CookedHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCookedHistory(entry: CookedHistoryEntity)

    @Query("SELECT * FROM chat_sessions ORDER BY updatedAtMillis DESC")
    fun observeChatSessions(): Flow<List<ChatSessionEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM chat_sessions WHERE id = :sessionId)")
    suspend fun chatSessionExists(sessionId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChatSessionIgnore(session: ChatSessionEntity)

    @Query("UPDATE chat_sessions SET updatedAtMillis = :updatedAtMillis WHERE id = :sessionId")
    suspend fun updateChatSessionTimestamp(sessionId: String, updatedAtMillis: Long)

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestampMillis ASC")
    suspend fun getChatMessagesForSession(sessionId: String): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId")
    suspend fun deleteMessagesForSession(sessionId: String)

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteChatSession(sessionId: String)

    @Transaction
    suspend fun deleteSessionWithMessages(sessionId: String) {
        deleteMessagesForSession(sessionId)
        deleteChatSession(sessionId)
    }

    @Query("DELETE FROM chat_sessions")
    suspend fun clearChatSessions()

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()

    @Transaction
    suspend fun clearAllChatHistory() {
        clearChatMessages()
        clearChatSessions()
    }
}
