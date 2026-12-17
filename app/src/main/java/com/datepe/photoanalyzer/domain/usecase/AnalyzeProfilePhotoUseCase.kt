package com.datepe.photoanalyzer.domain.usecase

import com.datepe.photoanalyzer.domain.model.PhotoAnalysisResult
import com.datepe.photoanalyzer.domain.model.PhotoRankingResult
import com.datepe.photoanalyzer.domain.model.RankedPhotoItem
import com.datepe.photoanalyzer.domain.repository.PhotoAnalysisRepository

data class BatchAnalysisResult(
    val results: List<PhotoAnalysisResult>,
    val ranking: PhotoRankingResult?
)

class AnalyzeProfilePhotoUseCase(
    private val repository: PhotoAnalysisRepository
) {

    suspend fun analyzeSingle(photoUri: String): Result<PhotoAnalysisResult> {
        return repository.analyzePhoto(photoUri)
    }

    suspend fun analyzeMultiple(photoUris: List<String>): Result<BatchAnalysisResult> {
        if (photoUris.isEmpty()) {
            return Result.failure(IllegalArgumentException("No photos provided for analysis"))
        }

        val results = mutableListOf<PhotoAnalysisResult>()
        for (uri in photoUris) {
            val res = repository.analyzePhoto(uri)
            if (res.isFailure) {
                return Result.failure(res.exceptionOrNull()!!)
            }
            results.add(res.getOrThrow())
        }

        if (results.size == 1) {
            return Result.success(BatchAnalysisResult(results = results, ranking = null))
        }

        // Rank photos by overallScore descending (Highest Scoring first)
        val sorted = results.sortedByDescending { it.overallScore }

        val rankedItems = sorted.mapIndexed { index, item ->
            RankedPhotoItem(
                rank = index + 1,
                photoUri = item.photoUri,
                score = item.overallScore,
                result = item
            )
        }

        val bestPhoto = sorted.firstOrNull()
        val rankingSummary = if (bestPhoto != null) {
            when (rankedItems.first().rank) {
                1 -> "Photo #1 scored highest with ${bestPhoto.overallScore}/10 (Highest Scoring)."
                else -> "Ranked by quality score."
            }
        } else {
            "Ranking complete."
        }

        val rankingResult = PhotoRankingResult(
            rankedPhotos = rankedItems,
            bestPhotoUri = bestPhoto?.photoUri,
            rankingSummary = rankingSummary
        )

        return Result.success(
            BatchAnalysisResult(
                results = results,
                ranking = rankingResult
            )
        )
    }
}
