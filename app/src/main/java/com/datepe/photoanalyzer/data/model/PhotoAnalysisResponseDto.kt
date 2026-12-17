package com.datepe.photoanalyzer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PhotoAnalysisResponseDto(
    @SerialName("summary") val summary: String? = null,
    @SerialName("criteria") val criteria: List<CriterionDto>? = null,
    @SerialName("strengths") val strengths: List<String>? = null,
    @SerialName("weaknesses") val weaknesses: List<String>? = null,
    @SerialName("retakeSuggestions") val retakeSuggestions: List<String>? = null,
    @SerialName("uncertainties") val uncertainties: List<String>? = null,
    @SerialName("safetyObservations") val safetyObservations: List<String>? = null
)

@Serializable
data class CriterionDto(
    @SerialName("name") val name: String? = null,
    @SerialName("score") val score: Double? = null,
    @SerialName("observations") val observations: String? = null,
    @SerialName("explanation") val explanation: String? = null,
    @SerialName("improvement") val improvement: String? = null
)
