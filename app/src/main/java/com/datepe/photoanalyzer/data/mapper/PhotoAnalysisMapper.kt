package com.datepe.photoanalyzer.data.mapper

import com.datepe.photoanalyzer.data.model.PhotoAnalysisResponseDto
import com.datepe.photoanalyzer.domain.model.CriterionResult
import com.datepe.photoanalyzer.domain.model.PhotoAnalysisCriteria
import com.datepe.photoanalyzer.domain.model.PhotoAnalysisResult
import com.datepe.photoanalyzer.domain.model.PhotoSuitabilityVerdict
import com.datepe.photoanalyzer.domain.usecase.CalculatePhotoScoreUseCase

class PhotoAnalysisMapper(
    private val calculatePhotoScoreUseCase: CalculatePhotoScoreUseCase = CalculatePhotoScoreUseCase()
) {

    fun mapToDomain(dto: PhotoAnalysisResponseDto, photoUri: String): Result<PhotoAnalysisResult> {
        val criteriaDtos = dto.criteria
            ?: return Result.failure(IllegalArgumentException("Gemini response missing criteria evaluations"))

        if (criteriaDtos.isEmpty()) {
            return Result.failure(IllegalArgumentException("No criteria entries found in response"))
        }

        val domainCriteria = mutableListOf<CriterionResult>()
        val mappedTypes = mutableSetOf<PhotoAnalysisCriteria>()

        for (cDto in criteriaDtos) {
            val rawName = cDto.name
                ?: return Result.failure(IllegalArgumentException("Criterion name is missing"))

            val criteriaType = PhotoAnalysisCriteria.fromName(rawName)
                ?: return Result.failure(IllegalArgumentException("Unrecognized criterion name: '$rawName'"))

            if (mappedTypes.contains(criteriaType)) {
                continue // Avoid duplicate mapping for same criterion
            }

            val score = cDto.score
                ?: return Result.failure(IllegalArgumentException("Score is missing for criterion '${criteriaType.title}'"))

            if (score < 0.0 || score > 10.0) {
                return Result.failure(
                    IllegalArgumentException("Score $score for '${criteriaType.title}' is out of range [0, 10]")
                )
            }

            mappedTypes.add(criteriaType)
            domainCriteria.add(
                CriterionResult(
                    criteria = criteriaType,
                    score = score,
                    observations = cDto.observations ?: "No specific observation provided.",
                    explanation = cDto.explanation ?: "Evaluated based on standard dating profile guidelines.",
                    improvement = cDto.improvement ?: "No specific improvement needed."
                )
            )
        }

        val scoreCalculation = calculatePhotoScoreUseCase(domainCriteria)
        if (scoreCalculation.isFailure) {
            return Result.failure(scoreCalculation.exceptionOrNull()!!)
        }

        val finalScore = scoreCalculation.getOrThrow()

        // Determine face visibility score for verdict logic
        val faceScore = domainCriteria.find { it.criteria == PhotoAnalysisCriteria.FACE_VISIBILITY }?.score ?: 5.0
        val uncertainties = dto.uncertainties.orEmpty()

        val (verdict, verdictExplanation) = when {
            uncertainties.isNotEmpty() && finalScore < 6.0 -> {
                PhotoSuitabilityVerdict.UNABLE_TO_DETERMINE to "Insufficient visual evidence or uncertainties prevent a definite suitability verdict."
            }
            finalScore >= 6.5 && faceScore >= 6.0 -> {
                PhotoSuitabilityVerdict.SUITABLE to "Meets key dating profile standards with clear face visibility and good overall presentation."
            }
            finalScore < 5.0 || faceScore < 4.0 -> {
                PhotoSuitabilityVerdict.NOT_SUITABLE to "Low quality, blur, or obstructed face visibility makes this photo unsuitable for a dating profile."
            }
            else -> {
                PhotoSuitabilityVerdict.UNABLE_TO_DETERMINE to "Borderline quality or mixed presentation factors. Consider addressing improvement tips before use."
            }
        }

        return Result.success(
            PhotoAnalysisResult(
                photoUri = photoUri,
                overallScore = finalScore,
                verdict = verdict,
                verdictExplanation = verdictExplanation,
                criteriaResults = domainCriteria,
                summary = dto.summary ?: "Photo analysis completed.",
                strengths = dto.strengths.orEmpty(),
                weaknesses = dto.weaknesses.orEmpty(),
                retakeSuggestions = dto.retakeSuggestions.orEmpty(),
                uncertainties = uncertainties,
                safetyObservations = dto.safetyObservations.orEmpty()
            )
        )
    }
}
