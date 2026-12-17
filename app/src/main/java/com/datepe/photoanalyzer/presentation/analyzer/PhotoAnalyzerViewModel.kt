package com.datepe.photoanalyzer.presentation.analyzer

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datepe.photoanalyzer.domain.model.PhotoAnalysisResult
import com.datepe.photoanalyzer.domain.repository.PhotoAnalysisRepository
import com.datepe.photoanalyzer.domain.usecase.AnalyzeProfilePhotoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PhotoAnalyzerViewModel(
    private val analyzeProfilePhotoUseCase: AnalyzeProfilePhotoUseCase,
    private val repository: PhotoAnalysisRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PhotoAnalyzerUiState>(PhotoAnalyzerUiState.Idle)
    val uiState: StateFlow<PhotoAnalyzerUiState> = _uiState.asStateFlow()

    fun onEvent(event: PhotoAnalyzerUiEvent) {
        when (event) {
            is PhotoAnalyzerUiEvent.PhotosSelected -> handlePhotosSelected(event.uris)
            is PhotoAnalyzerUiEvent.PhotoRemoved -> handlePhotoRemoved(event.index)
            is PhotoAnalyzerUiEvent.PhotoReplaced -> handlePhotoReplaced(event.index, event.newUri)
            is PhotoAnalyzerUiEvent.ActiveTabSelected -> handleActiveTabSelected(event.index)
            is PhotoAnalyzerUiEvent.AnalyzeClicked -> analyzeSelectedPhotos()
            is PhotoAnalyzerUiEvent.RetryClicked -> retryAnalysis()
            is PhotoAnalyzerUiEvent.ResetClicked -> resetState()
            is PhotoAnalyzerUiEvent.TestConnectionClicked -> testGeminiConnection()
            is PhotoAnalyzerUiEvent.BackButtonPressed -> handleBackButtonPressed()
        }
    }

    private fun handleBackButtonPressed() {
        when (val currentState = _uiState.value) {
            is PhotoAnalyzerUiState.Success -> {
                val uris = currentState.items.map { it.uri }
                _uiState.value = PhotoAnalyzerUiState.Selected(uris = uris, activeIndex = 0)
            }
            is PhotoAnalyzerUiState.Selected -> {
                _uiState.value = PhotoAnalyzerUiState.Idle
            }
            is PhotoAnalyzerUiState.Error -> {
                if (currentState.uris.isNotEmpty()) {
                    _uiState.value = PhotoAnalyzerUiState.Selected(uris = currentState.uris, activeIndex = 0)
                } else {
                    _uiState.value = PhotoAnalyzerUiState.Idle
                }
            }
            else -> {
                _uiState.value = PhotoAnalyzerUiState.Idle
            }
        }
    }

    private fun handlePhotosSelected(newUris: List<Uri>) {
        if (newUris.isEmpty()) return

        val currentUris = when (val currentState = _uiState.value) {
            is PhotoAnalyzerUiState.Selected -> currentState.uris
            else -> emptyList()
        }

        // Limit to 3 photos maximum
        val combined = (currentUris + newUris).distinct().take(3)
        _uiState.value = PhotoAnalyzerUiState.Selected(uris = combined, activeIndex = 0)
    }

    private fun handlePhotoRemoved(index: Int) {
        val currentState = _uiState.value as? PhotoAnalyzerUiState.Selected ?: return
        val updatedList = currentState.uris.toMutableList()
        if (index in updatedList.indices) {
            updatedList.removeAt(index)
        }

        if (updatedList.isEmpty()) {
            _uiState.value = PhotoAnalyzerUiState.Idle
        } else {
            val newActiveIndex = (currentState.activeIndex).coerceAtMost(updatedList.lastIndex)
            _uiState.value = PhotoAnalyzerUiState.Selected(uris = updatedList, activeIndex = newActiveIndex)
        }
    }

    private fun handlePhotoReplaced(index: Int, newUri: Uri) {
        val currentState = _uiState.value as? PhotoAnalyzerUiState.Selected ?: return
        val updatedList = currentState.uris.toMutableList()
        if (index in updatedList.indices) {
            updatedList[index] = newUri
            _uiState.value = PhotoAnalyzerUiState.Selected(uris = updatedList, activeIndex = index)
        }
    }

    private fun handleActiveTabSelected(index: Int) {
        when (val currentState = _uiState.value) {
            is PhotoAnalyzerUiState.Selected -> {
                if (index in currentState.uris.indices) {
                    _uiState.value = currentState.copy(activeIndex = index)
                }
            }
            is PhotoAnalyzerUiState.Success -> {
                if (index in currentState.items.indices) {
                    _uiState.value = currentState.copy(activeIndex = index)
                }
            }
            else -> {}
        }
    }

    fun analyzeSelectedPhotos() {
        val urisToAnalyze = when (val currentState = _uiState.value) {
            is PhotoAnalyzerUiState.Selected -> currentState.uris
            is PhotoAnalyzerUiState.Error -> currentState.uris
            else -> emptyList()
        }

        if (urisToAnalyze.isEmpty()) {
            _uiState.value = PhotoAnalyzerUiState.Error(
                message = "Please select at least one photo to analyze."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = PhotoAnalyzerUiState.Analyzing(
                uris = urisToAnalyze,
                progressMessage = "Analyzing photo with Gemini AI..."
            )

            val uriStrings = urisToAnalyze.map { it.toString() }
            
            // Retry with exponential backoff for transient failures
            var currentAttempt = 0
            val maxAttempts = 3
            var lastResult: Result<com.datepe.photoanalyzer.domain.usecase.BatchAnalysisResult>? = null

            while (currentAttempt < maxAttempts) {
                currentAttempt++
                val res = analyzeProfilePhotoUseCase.analyzeMultiple(uriStrings)
                if (res.isSuccess) {
                    lastResult = res
                    break
                } else {
                    val ex = res.exceptionOrNull()
                    val errorMessage = ex?.localizedMessage ?: ""
                    val isTransient = errorMessage.contains("503") ||
                            errorMessage.contains("overloaded") ||
                            errorMessage.contains("rate limit") ||
                            errorMessage.contains("timeout") ||
                            errorMessage.contains("unavailable")

                    if (!isTransient || currentAttempt >= maxAttempts) {
                        lastResult = res
                        break
                    } else {
                        val backoffMillis = (1000 * (1 shl (currentAttempt - 1))).toLong() // 1s, 2s, 4s
                        Log.w("PhotoAnalyzerViewModel", "Transient Gemini error (attempt $currentAttempt/$maxAttempts). Retrying in ${backoffMillis}ms...", ex)
                        _uiState.value = PhotoAnalyzerUiState.Analyzing(
                            uris = urisToAnalyze,
                            progressMessage = "Gemini server busy. Retrying (attempt $currentAttempt/$maxAttempts)..."
                        )
                        kotlinx.coroutines.delay(backoffMillis)
                    }
                }
            }

            lastResult?.onSuccess { batchResult ->
                val sortedResults = batchResult.results.sortedByDescending { it.overallScore }
                val analyzedItems = sortedResults.mapIndexed { index, res ->
                    AnalyzedPhotoItem(
                        id = res.photoUri,
                        uri = Uri.parse(res.photoUri),
                        result = res,
                        rank = index + 1
                    )
                }

                _uiState.value = PhotoAnalyzerUiState.Success(
                    items = analyzedItems,
                    rankingResult = batchResult.ranking,
                    activeIndex = 0
                )
            }?.onFailure { exception ->
                val rawMessage = exception.localizedMessage ?: "Unknown error"
                val errorMessage = when {
                    rawMessage.contains("503") || rawMessage.contains("overloaded") ->
                        "Gemini AI is currently overloaded. Please try again in a few moments."
                    rawMessage.contains("quota") || rawMessage.contains("429") ->
                        "API rate limit or quota exceeded. Please wait before retrying."
                    rawMessage.contains("Unable to decode") || rawMessage.contains("corrupt") ->
                        "Selected photo could not be read. Please choose another image."
                    else -> rawMessage
                }
                Log.e("PhotoAnalyzerViewModel", "Analysis failed after attempts: $errorMessage", exception)
                _uiState.value = PhotoAnalyzerUiState.Error(
                    message = errorMessage,
                    uris = urisToAnalyze
                )
            }
        }
    }

    fun retryAnalysis() {
        analyzeSelectedPhotos()
    }

    fun resetState() {
        _uiState.value = PhotoAnalyzerUiState.Idle
    }

    fun testGeminiConnection() {
        viewModelScope.launch {
            val previousUris = when (val s = _uiState.value) {
                is PhotoAnalyzerUiState.Selected -> s.uris
                is PhotoAnalyzerUiState.Error -> s.uris
                is PhotoAnalyzerUiState.Success -> s.items.map { it.uri }
                else -> emptyList()
            }
            _uiState.value = PhotoAnalyzerUiState.Analyzing(
                uris = previousUris,
                progressMessage = "Testing connection to Firebase Gemini AI..."
            )
            repository.testGeminiConnection()
                .onSuccess {
                    if (previousUris.isNotEmpty()) {
                        _uiState.value = PhotoAnalyzerUiState.Selected(uris = previousUris)
                    } else {
                        _uiState.value = PhotoAnalyzerUiState.Idle
                    }
                }
                .onFailure { exception ->
                    val errorMessage = exception.localizedMessage ?: "Connection test failed."
                    _uiState.value = PhotoAnalyzerUiState.Error(
                        message = errorMessage,
                        uris = previousUris
                    )
                }
        }
    }
}
