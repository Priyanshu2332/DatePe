package com.datepe.photoanalyzer.domain.model

enum class PhotoAnalysisCriteria(
    val title: String,
    val weight: Double,
    val description: String
) {
    FACE_VISIBILITY(
        title = "Face visibility and image clarity",
        weight = 0.25,
        description = "Face visibility, resolution, focus, and clear presentation."
    ),
    LIGHTING_SHARPNESS(
        title = "Lighting and sharpness",
        weight = 0.20,
        description = "Balanced exposure, sharp details, and clean lighting."
    ),
    COMPOSITION_FRAMING(
        title = "Composition and framing",
        weight = 0.15,
        description = "Framing, subject distance, and photo orientation."
    ),
    EXPRESSION_EYE_CONTACT(
        title = "Expression and eye contact",
        weight = 0.10,
        description = "Engaging expression, warmth, and clear eye direction."
    ),
    BACKGROUND(
        title = "Background and distractions",
        weight = 0.10,
        description = "Background environment, clutter, and subject separation."
    ),
    NATURAL_PRESENTATION(
        title = "Natural presentation and photo quality",
        weight = 0.20,
        description = "Authenticity, overall photo quality, and unforced posture."
    );

    companion object {
        fun fromName(name: String?): PhotoAnalysisCriteria? {
            if (name.isNullOrBlank()) return null
            val normalized = name.lowercase()
            return when {
                normalized.contains("face") || normalized.contains("clarity") -> FACE_VISIBILITY
                normalized.contains("lighting") || normalized.contains("sharpness") || normalized.contains("exposure") -> LIGHTING_SHARPNESS
                normalized.contains("composition") || normalized.contains("framing") -> COMPOSITION_FRAMING
                normalized.contains("expression") || normalized.contains("eye") -> EXPRESSION_EYE_CONTACT
                normalized.contains("background") || normalized.contains("distraction") -> BACKGROUND
                normalized.contains("natural") || normalized.contains("presentation") || normalized.contains("quality") -> NATURAL_PRESENTATION
                else -> null
            }
        }
    }
}
