package com.datepe.photoanalyzer.domain.repository

import com.datepe.photoanalyzer.domain.model.PhotoAnalysisResult

interface PhotoAnalysisRepository {
    suspend fun testGeminiConnection(): Result<String>
    suspend fun analyzePhoto(photoUri: String): Result<PhotoAnalysisResult>
}
