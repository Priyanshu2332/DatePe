package com.datepe.photoanalyzer.presentation.analyzer

import android.net.Uri

sealed interface PhotoAnalyzerUiEvent {
    data class PhotosSelected(val uris: List<Uri>) : PhotoAnalyzerUiEvent
    data class PhotoRemoved(val index: Int) : PhotoAnalyzerUiEvent
    data class PhotoReplaced(val index: Int, val newUri: Uri) : PhotoAnalyzerUiEvent
    data class ActiveTabSelected(val index: Int) : PhotoAnalyzerUiEvent
    data object AnalyzeClicked : PhotoAnalyzerUiEvent
    data object RetryClicked : PhotoAnalyzerUiEvent
    data object ResetClicked : PhotoAnalyzerUiEvent
    data object TestConnectionClicked : PhotoAnalyzerUiEvent
    data object BackButtonPressed : PhotoAnalyzerUiEvent
}
