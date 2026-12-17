package com.datepe.photoanalyzer.domain.model

data class CriterionResult(
    val criteria: PhotoAnalysisCriteria,
    val score: Double,
    val observations: String,
    val explanation: String,
    val improvement: String
)
