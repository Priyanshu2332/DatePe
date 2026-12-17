package com.datepe.photoanalyzer.data.mapper

import com.datepe.photoanalyzer.data.model.CriterionDto
import com.datepe.photoanalyzer.data.model.PhotoAnalysisResponseDto
import com.datepe.photoanalyzer.domain.model.PhotoSuitabilityVerdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoAnalysisMapperTest {

    private val mapper = PhotoAnalysisMapper()

    @Test
    fun `mapToDomain creates valid domain model when all criteria are provided`() {
        val dto = PhotoAnalysisResponseDto(
            summary = "Great portrait photo",
            criteria = listOf(
                CriterionDto("Face visibility and image clarity", 8.0, "Obs 1", "Exp 1", "Imp 1"),
                CriterionDto("Lighting and sharpness", 8.0, "Obs 2", "Exp 2", "Imp 2"),
                CriterionDto("Composition and framing", 8.0, "Obs 3", "Exp 3", "Imp 3"),
                CriterionDto("Expression and eye contact", 8.0, "Obs 4", "Exp 4", "Imp 4"),
                CriterionDto("Background and distractions", 8.0, "Obs 5", "Exp 5", "Imp 5"),
                CriterionDto("Natural presentation and photo quality", 8.0, "Obs 6", "Exp 6", "Imp 6")
            ),
            strengths = listOf("Good lighting"),
            weaknesses = listOf("Minor background clutter"),
            retakeSuggestions = listOf("Try outdoors")
        )

        val result = mapper.mapToDomain(dto, "content://media/external/images/1")

        assertTrue(result.isSuccess)
        val domain = result.getOrThrow()
        assertEquals(8.0, domain.overallScore, 0.01)
        assertEquals("Great portrait photo", domain.summary)
        assertEquals(PhotoSuitabilityVerdict.SUITABLE, domain.verdict)
        assertEquals(6, domain.criteriaResults.size)
    }

    @Test
    fun `mapToDomain fails when score is missing`() {
        val dto = PhotoAnalysisResponseDto(
            summary = "Incomplete",
            criteria = listOf(
                CriterionDto("Face visibility and image clarity", null, "Obs 1", "Exp 1", "Imp 1")
            )
        )

        val result = mapper.mapToDomain(dto, "content://test")

        assertTrue(result.isFailure)
    }

    @Test
    fun `mapToDomain fails when criteria is missing`() {
        val dto = PhotoAnalysisResponseDto(
            summary = "Missing criteria",
            criteria = null
        )

        val result = mapper.mapToDomain(dto, "content://test")

        assertTrue(result.isFailure)
    }
}
