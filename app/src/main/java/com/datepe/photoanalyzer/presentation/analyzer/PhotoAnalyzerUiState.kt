package com.datepe.photoanalyzer.presentation.analyzer

import android.net.Uri
import com.datepe.photoanalyzer.domain.model.PhotoAnalysisResult
import com.datepe.photoanalyzer.domain.model.PhotoRankingResult

data class AnalyzedPhotoItem(
    val id: String,
    val uri: Uri,
    val result: PhotoAnalysisResult,
    val rank: Int
)

sealed interface PhotoAnalyzerUiState {
    data object Idle : PhotoAnalyzerUiState

    data class Selected(
        val uris: List<Uri>,
        val activeIndex: Int = 0
    ) : PhotoAnalyzerUiState

    data class Analyzing(
        val uris: List<Uri>,
        val progressMessage: String = "Analyzing photo quality with Gemini AI..."
    ) : PhotoAnalyzerUiState

    data class Success(
        val items: List<AnalyzedPhotoItem>,
        val rankingResult: PhotoRankingResult?,
        val activeIndex: Int = 0
    ) : PhotoAnalyzerUiState

    data class Error(
        val message: String,
        val uris: List<Uri> = emptyList()
    ) : PhotoAnalyzerUiState
}
