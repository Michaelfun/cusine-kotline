package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiChefErrorMapper
import com.example.data.ai.AiRecipeError
import com.example.data.ai.AiRecipeResult
import com.example.data.ai.AiRecipeUiState
import com.example.data.model.ChatMessage
import com.example.data.prefs.UserPrefsRepository
import com.example.data.repository.AiChefRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "AiChefViewModel"

data class AiChefUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val activeRecipeContext: String? = null,
    val lastFailedPrompt: String? = null,
    val errorMessage: String? = null
)

class AiChefViewModel(
    private val aiChefRepository: AiChefRepository,
    private val prefsRepository: UserPrefsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiChefUiState())
    val uiState: StateFlow<AiChefUiState> = _uiState.asStateFlow()

    private val _aiRecipeState = MutableStateFlow<AiRecipeUiState>(AiRecipeUiState.Idle)
    val aiRecipeState: StateFlow<AiRecipeUiState> = _aiRecipeState.asStateFlow()

    init {
        viewModelScope.launch {
            aiChefRepository.messages.collect { stored ->
                if (stored.isEmpty() && _uiState.value.messages.isEmpty()) {
                    val introMessages = defaultIntroMessages()
                    _uiState.update { it.copy(messages = introMessages) }
                    introMessages.forEach { aiChefRepository.persistMessage(it) }
                } else if (!_uiState.value.isGenerating) {
                    _uiState.update { it.copy(messages = stored) }
                }
            }
        }
    }

    private fun defaultIntroMessages(): List<ChatMessage> {
        val now = System.currentTimeMillis()
        return listOf(
            ChatMessage(
                id = "welcome-1",
                isFromUser = false,
                text = "Hey Chef! I'm Chef AI, powered by Gemini. Tell me what's in your kitchen, ask for substitutions, or tap a recipe below and I'll walk you through every step.",
                timestampMillis = now - 60_000L,
                suggestedRecipeId = "wali-kuku",
                suggestedRecipeTitle = "Wali na Kuku wa Kupaka",
                suggestedRecipeMeta = "15 min · Easy · 460 kcal",
                suggestedRecipeImageKey = "wali_kuku"
            )
        )
    }

    fun setActiveRecipeContext(title: String?) {
        _uiState.update { it.copy(activeRecipeContext = title) }
    }

    fun clearConversation() {
        viewModelScope.launch {
            aiChefRepository.clearHistory()
            val intro = defaultIntroMessages()
            intro.forEach { aiChefRepository.persistMessage(it) }
            _uiState.update {
                AiChefUiState(messages = intro, activeRecipeContext = it.activeRecipeContext)
            }
        }
    }

    fun retryLastPrompt() {
        val failed = _uiState.value.lastFailedPrompt ?: return
        sendMessage(failed, isRetry = true)
    }

    fun generatePantryRecipe(ingredients: List<String>) {
        val cleaned = ingredients.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.isEmpty() || _aiRecipeState.value is AiRecipeUiState.Loading) return

        _aiRecipeState.value = AiRecipeUiState.Loading(cleaned)
        viewModelScope.launch {
            try {
                val profile = prefsRepository.userProfile.first()
                when (
                    val result = aiChefRepository.generateStructuredRecipe(
                        ingredients = cleaned,
                        dietaryPreferences = profile.dietaryPreferences,
                        favoriteCuisines = profile.favoriteCuisines,
                        skillLevel = profile.skillLevel
                    )
                ) {
                    is AiRecipeResult.Success -> {
                        _aiRecipeState.value = AiRecipeUiState.Ready(result.recipe)
                    }
                    is AiRecipeResult.Failure -> {
                        _aiRecipeState.value = AiRecipeUiState.Error(result.error, cleaned)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Structured recipe request timed out", e)
                _aiRecipeState.value = AiRecipeUiState.Error(AiRecipeError.Timeout(), cleaned)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Structured recipe request failed", e)
                _aiRecipeState.value = AiRecipeUiState.Error(AiChefErrorMapper.mapException(e), cleaned)
            }
        }
    }

    fun clearAiRecipe() {
        _aiRecipeState.value = AiRecipeUiState.Idle
    }

    fun sendMessage(rawText: String, isRetry: Boolean = false) {
        val prompt = rawText.trim()
        if (prompt.isEmpty() || _uiState.value.isGenerating) return

        val historySnapshot = _uiState.value.messages.filter { !it.isError && !it.isStreaming }
        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = true,
            text = prompt,
            timestampMillis = System.currentTimeMillis()
        )
        val streamingId = UUID.randomUUID().toString()
        val placeholderMessage = ChatMessage(
            id = streamingId,
            isFromUser = false,
            text = "",
            timestampMillis = System.currentTimeMillis() + 1L,
            isStreaming = true
        )

        _uiState.update { state ->
            val cleaned = if (isRetry) {
                state.messages.filterNot { it.isError || (it.isFromUser && it.text == prompt) }
            } else {
                state.messages
            }
            state.copy(
                messages = cleaned + userMessage + placeholderMessage,
                isGenerating = true,
                errorMessage = null,
                lastFailedPrompt = null
            )
        }

        viewModelScope.launch {
            try {
                aiChefRepository.persistMessage(userMessage)
                val dietaryPrefs = prefsRepository.userProfile.first().dietaryPreferences
                val fullReply = aiChefRepository.sendChefMessageStreaming(
                    history = historySnapshot,
                    userPrompt = prompt,
                    activeRecipeContext = _uiState.value.activeRecipeContext,
                    dietaryPreferences = dietaryPrefs
                ) { partial ->
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == streamingId) msg.copy(text = partial, isStreaming = true)
                                else msg
                            }
                        )
                    }
                }

                if (fullReply.isBlank()) {
                    throw IllegalStateException("Chef AI returned an empty response. Please try again.")
                }

                val finalAiMessage = ChatMessage(
                    id = streamingId,
                    isFromUser = false,
                    text = fullReply.trim(),
                    timestampMillis = System.currentTimeMillis(),
                    isStreaming = false
                )
                aiChefRepository.persistMessage(finalAiMessage)
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.map { msg ->
                            if (msg.id == streamingId) finalAiMessage else msg
                        },
                        isGenerating = false,
                        errorMessage = null
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Chef request timed out", e)
                handleError(streamingId, prompt, AiRecipeError.Timeout().userMessage)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Chef generation failed", e)
                handleError(streamingId, prompt, AiChefErrorMapper.mapException(e).userMessage)
            }
        }
    }

    private fun handleError(streamingId: String, prompt: String, errorText: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == streamingId) {
                        msg.copy(
                            text = errorText,
                            isStreaming = false,
                            isError = true
                        )
                    } else msg
                },
                isGenerating = false,
                errorMessage = errorText,
                lastFailedPrompt = prompt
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
