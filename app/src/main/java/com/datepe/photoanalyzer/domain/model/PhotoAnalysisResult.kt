package com.datepe.photoanalyzer.domain.model

enum class PhotoSuitabilityVerdict(val label: String) {
    SUITABLE("Suitable"),
    NOT_SUITABLE("Not Suitable"),
    UNABLE_TO_DETERMINE("Unable to Determine")
}

data class PhotoAnalysisResult(
    val photoUri: String,
    val overallScore: Double,
    val verdict: PhotoSuitabilityVerdict,
    val verdictExplanation: String,
    val criteriaResults: List<CriterionResult>,
    val summary: String,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val retakeSuggestions: List<String>,
    val uncertainties: List<String>,
    val safetyObservations: List<String>,
    val scoreExplanationNote: String = "This overall score is calculated using engineered quality weights (Face Visibility 25%, Lighting 20%, Natural Presentation 20%, Composition 15%, Expression 10%, Background 10%). It evaluates photo presentation and quality, not personal attractiveness or scientifically proven dating outcomes."
)
