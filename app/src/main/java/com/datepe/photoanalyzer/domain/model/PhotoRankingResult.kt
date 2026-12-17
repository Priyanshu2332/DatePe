package com.datepe.photoanalyzer.domain.model

data class RankedPhotoItem(
    val rank: Int,
    val photoUri: String,
    val score: Double,
    val result: PhotoAnalysisResult
)

data class PhotoRankingResult(
    val rankedPhotos: List<RankedPhotoItem>,
    val bestPhotoUri: String?,
    val rankingSummary: String
)
