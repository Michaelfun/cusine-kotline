package com.example.data.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Tracks a single active structured AI recipe request so closing the sheet cancels
 * in-flight work and stale replies can never reopen the sheet or overwrite a newer request.
 */
class AiRecipeRequestController {
    private var activeJob: Job? = null
    private var activeRequestId: Long = 0L

    private val _state = MutableStateFlow<AiRecipeUiState>(AiRecipeUiState.Idle)
    val state: StateFlow<AiRecipeUiState> = _state.asStateFlow()

    fun start(
        scope: CoroutineScope,
        ingredients: List<String>,
        onErrorLog: (Throwable) -> Unit = {},
        block: suspend () -> AiRecipeResult
    ) {
        val cleaned = ingredients.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.isEmpty()) return

        activeJob?.cancel()
        val requestId = ++activeRequestId
        _state.value = AiRecipeUiState.Loading(cleaned)

        activeJob = scope.launch {
            try {
                val result = block()
                if (requestId != activeRequestId) return@launch
                _state.value = when (result) {
                    is AiRecipeResult.Success -> AiRecipeUiState.Ready(result.recipe)
                    is AiRecipeResult.Failure -> AiRecipeUiState.Error(result.error, cleaned)
                }
            } catch (e: TimeoutCancellationException) {
                if (requestId != activeRequestId) return@launch
                onErrorLog(e)
                _state.value = AiRecipeUiState.Error(AiRecipeError.Timeout(), cleaned)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId != activeRequestId) return@launch
                onErrorLog(e)
                _state.value = AiRecipeUiState.Error(AiChefErrorMapper.mapException(e), cleaned)
            }
        }
    }

    fun cancel() {
        activeRequestId++
        activeJob?.cancel()
        activeJob = null
        _state.value = AiRecipeUiState.Idle
    }
}
