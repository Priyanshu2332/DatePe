package com.datepe.photoanalyzer.domain.usecase

import com.datepe.photoanalyzer.domain.model.CriterionResult
import com.datepe.photoanalyzer.domain.model.PhotoAnalysisCriteria
import kotlin.math.roundToInt

class CalculatePhotoScoreUseCase {

    operator fun invoke(criteriaResults: List<CriterionResult>): Result<Double> {
        if (criteriaResults.size != PhotoAnalysisCriteria.entries.size) {
            return Result.failure(
                IllegalArgumentException("Analysis must contain exactly 6 criteria. Provided: ${criteriaResults.size}")
            )
        }

        val missingCriteria = PhotoAnalysisCriteria.entries.filter { req ->
            criteriaResults.none { it.criteria == req }
        }
        if (missingCriteria.isNotEmpty()) {
            val names = missingCriteria.joinToString { it.title }
            return Result.failure(
                IllegalArgumentException("Missing required criteria evaluation for: $names")
            )
        }

        var weightedSum = 0.0
        for (item in criteriaResults) {
            val score = item.score
            if (score < 0.0 || score > 10.0) {
                return Result.failure(
                    IllegalArgumentException("Invalid score $score for '${item.criteria.title}'. Scores must be between 0.0 and 10.0.")
                )
            }
            weightedSum += score * item.criteria.weight
        }

        val roundedScore = (weightedSum * 10.0).roundToInt() / 10.0
        return Result.success(roundedScore)
    }
}
