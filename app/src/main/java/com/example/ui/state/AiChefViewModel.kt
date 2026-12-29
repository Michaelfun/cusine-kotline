package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRecipeRequestController
import com.example.data.ai.AiRecipeUiState
import com.example.data.ai.ChatSessionController
import com.example.data.ai.ChatSessionStorage
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSessionSummary
import com.example.data.prefs.UserPrefsRepository
import com.example.data.repository.AiChefRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

private const val TAG = "AiChefViewModel"

data class AiChefUiState(
    val currentSessionId: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val sessions: List<ChatSessionSummary> = emptyList(),
    val isGenerating: Boolean = false,
    val activeRecipeContext: String? = null,
    val lastFailedPrompt: String? = null,
    val errorMessage: String? = null,
    val inFlightSessionIds: Set<String> = emptySet()
)

class AiChefViewModel(
    private val aiChefRepository: AiChefRepository,
    private val prefsRepository: UserPrefsRepository
) : ViewModel() {

    private val sessionController = ChatSessionController(
        storage = object : ChatSessionStorage {
            override suspend fun loadMessages(sessionId: String): List<ChatMessage> =
                aiChefRepository.getSessionMessages(sessionId)

            override suspend fun saveUserMessage(
                sessionId: String,
                title: String,
                message: ChatMessage
            ) {
                aiChefRepository.ensureSessionAndPersistUserMessage(sessionId, title, message)
            }

            override suspend fun saveAssistantReplyIfSessionExists(
                sessionId: String,
                message: ChatMessage
            ): Boolean = aiChefRepository.persistReplyIfSessionExists(sessionId, message)

            override suspend fun deleteSession(sessionId: String) {
                aiChefRepository.deleteSession(sessionId)
            }

            override suspend fun clearAll() {
                aiChefRepository.clearHistory()
            }
        },
        onErrorLog = { e -> Log.e(TAG, "AI Chef generation failed", e) }
    )

    val uiState: StateFlow<AiChefUiState> = combine(
        sessionController.state,
        aiChefRepository.sessions
    ) { sessionState, sessions ->
        AiChefUiState(
            currentSessionId = sessionState.currentSessionId,
            messages = sessionState.messages,
            sessions = sessions,
            isGenerating = sessionState.isGenerating,
            activeRecipeContext = sessionState.activeRecipeContext,
            lastFailedPrompt = sessionState.lastFailedPrompt,
            errorMessage = sessionState.errorMessage,
            inFlightSessionIds = sessionState.inFlightSessionIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AiChefUiState(currentSessionId = sessionController.state.value.currentSessionId)
    )

    private val recipeRequestController = AiRecipeRequestController()
    val aiRecipeState: StateFlow<AiRecipeUiState> = recipeRequestController.state

    fun setActiveRecipeContext(title: String?) {
        sessionController.setActiveRecipeContext(title)
    }

    fun startNewChat() {
        sessionController.startNewChat()
    }

    fun openSession(sessionId: String) {
        viewModelScope.launch {
            sessionController.openSession(sessionId)
        }
    }

    fun deleteSession(sessionId: String) {
        sessionController.deleteSession(viewModelScope, sessionId)
    }

    fun deleteAllSessions() {
        sessionController.deleteAllSessions(viewModelScope)
    }

    fun retryLastPrompt() {
        val failed = uiState.value.lastFailedPrompt ?: return
        sendMessage(failed, isRetry = true)
    }

    fun generatePantryRecipe(ingredients: List<String>) {
        recipeRequestController.start(
            scope = viewModelScope,
            ingredients = ingredients,
            onErrorLog = { e -> Log.e(TAG, "Structured recipe request failed", e) }
        ) {
            val profile = prefsRepository.userProfile.first()
            aiChefRepository.generateStructuredRecipe(
                ingredients = ingredients.map { it.trim() }.filter { it.isNotEmpty() },
                dietaryPreferences = profile.dietaryPreferences,
                favoriteCuisines = profile.favoriteCuisines,
                skillLevel = profile.skillLevel
            )
        }
    }

    fun clearAiRecipe() {
        recipeRequestController.cancel()
    }

    fun sendMessage(rawText: String, isRetry: Boolean = false) {
        sessionController.sendMessage(
            scope = viewModelScope,
            rawText = rawText,
            isRetry = isRetry
        ) { history, prompt, activeRecipeContext, onChunk ->
            val dietaryPrefs = prefsRepository.userProfile.first().dietaryPreferences
            aiChefRepository.sendChefMessageStreaming(
                history = history,
                userPrompt = prompt,
                activeRecipeContext = activeRecipeContext,
                dietaryPreferences = dietaryPrefs,
                onChunk = onChunk
            )
        }
    }

    class Factory(
        private val aiChefRepository: AiChefRepository,
        private val prefsRepository: UserPrefsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AiChefViewModel(aiChefRepository, prefsRepository) as T
        }
    }
}
