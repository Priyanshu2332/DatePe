package com.datepe.photoanalyzer.domain.usecase

import com.datepe.photoanalyzer.domain.model.CriterionResult
import com.datepe.photoanalyzer.domain.model.PhotoAnalysisCriteria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatePhotoScoreUseCaseTest {

    private val useCase = CalculatePhotoScoreUseCase()

    @Test
    fun `calculateScore returns correct weighted score for perfect 10 criteria`() {
        val criteria = PhotoAnalysisCriteria.entries.map { req ->
            CriterionResult(
                criteria = req,
                score = 10.0,
                observations = "Perfect",
                explanation = "Perfect",
                improvement = "None"
            )
        }

        val result = useCase(criteria)

        assertTrue(result.isSuccess)
        assertEquals(10.0, result.getOrThrow(), 0.01)
    }

    @Test
    fun `calculateScore returns correct weighted score for mixed scores`() {
        // Face Visibility (25% * 8 = 2.0)
        // Lighting (20% * 6 = 1.2)
        // Composition (15% * 10 = 1.5)
        // Expression (10% * 7 = 0.7)
        // Background (10% * 5 = 0.5)
        // Natural Presentation (20% * 9 = 1.8)
        // Expected weighted sum = 2.0 + 1.2 + 1.5 + 0.7 + 0.5 + 1.8 = 7.7
        val criteria = listOf(
            CriterionResult(PhotoAnalysisCriteria.FACE_VISIBILITY, 8.0, "", "", ""),
            CriterionResult(PhotoAnalysisCriteria.LIGHTING_SHARPNESS, 6.0, "", "", ""),
            CriterionResult(PhotoAnalysisCriteria.COMPOSITION_FRAMING, 10.0, "", "", ""),
            CriterionResult(PhotoAnalysisCriteria.EXPRESSION_EYE_CONTACT, 7.0, "", "", ""),
            CriterionResult(PhotoAnalysisCriteria.BACKGROUND, 5.0, "", "", ""),
            CriterionResult(PhotoAnalysisCriteria.NATURAL_PRESENTATION, 9.0, "", "", "")
        )

        val result = useCase(criteria)

        assertTrue(result.isSuccess)
        assertEquals(7.7, result.getOrThrow(), 0.01)
    }

    @Test
    fun `calculateScore fails when score is out of range`() {
        val criteria = PhotoAnalysisCriteria.entries.map { req ->
            CriterionResult(
                criteria = req,
                score = if (req == PhotoAnalysisCriteria.FACE_VISIBILITY) 12.0 else 8.0,
                observations = "",
                explanation = "",
                improvement = ""
            )
        }

        val result = useCase(criteria)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `calculateScore fails when score is negative`() {
        val criteria = PhotoAnalysisCriteria.entries.map { req ->
            CriterionResult(
                criteria = req,
                score = if (req == PhotoAnalysisCriteria.LIGHTING_SHARPNESS) -2.0 else 8.0,
                observations = "",
                explanation = "",
                improvement = ""
            )
        }

        val result = useCase(criteria)

        assertTrue(result.isFailure)
    }

    @Test
    fun `calculateScore fails when missing required criteria`() {
        val partialCriteria = listOf(
            CriterionResult(PhotoAnalysisCriteria.FACE_VISIBILITY, 8.0, "", "", ""),
            CriterionResult(PhotoAnalysisCriteria.LIGHTING_SHARPNESS, 7.0, "", "", "")
        )

        val result = useCase(partialCriteria)

        assertTrue(result.isFailure)
    }
}
