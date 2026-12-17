package com.datepe.photoanalyzer.data.repository

import android.content.Context
import android.util.Log
import com.datepe.photoanalyzer.data.mapper.PhotoAnalysisMapper
import com.datepe.photoanalyzer.data.model.PhotoAnalysisResponseDto
import com.datepe.photoanalyzer.domain.model.PhotoAnalysisResult
import com.datepe.photoanalyzer.domain.repository.PhotoAnalysisRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class PhotoAnalysisRepositoryImpl(
    context: Context,
    private val mapper: PhotoAnalysisMapper = PhotoAnalysisMapper(),
    private val imageProcessor: ImageProcessor = ImageProcessor(context)
) : PhotoAnalysisRepository {

    private val model by lazy {
        Firebase.ai(
            backend = GenerativeBackend.googleAI()
        ).generativeModel("gemini-3.5-flash-lite")
    }
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override suspend fun testGeminiConnection(): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                Log.d("PhotoAnalysisRepo", "Sending test prompt to Gemini...")
                val response = model.generateContent(
                    "Reply with exactly: DatePe Gemini connection successful"
                )
                val text = response.text ?: "Gemini returned an empty response"
                Log.d("PhotoAnalysisRepo", "Gemini response received: $text")
                text
            }.onFailure { exception ->
                Log.e("PhotoAnalysisRepo", "Error calling Gemini API: ${exception.message}", exception)
            }
        }

    override suspend fun analyzePhoto(photoUri: String): Result<PhotoAnalysisResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                Log.d("PhotoAnalysisRepo", "Processing image URI for analysis...")
                val bitmapResult = imageProcessor.processUriToBitmap(photoUri)
                val bitmap = bitmapResult.getOrElse { exception ->
                    throw IllegalArgumentException("Unable to decode or process selected photo: ${exception.message}", exception)
                }

                val prompt = buildAnalysisPrompt()

                Log.d("PhotoAnalysisRepo", "Sending photo and prompt to Gemini model...")
                val inputContent = content {
                    image(bitmap)
                    text(prompt)
                }

                val response = model.generateContent(inputContent)
                val rawText = response.text
                    ?: throw IllegalStateException("Gemini API returned empty analysis response.")

                Log.d("PhotoAnalysisRepo", "Raw Gemini response received. Cleaning JSON...")
                val cleanedJson = cleanJsonResponse(rawText)

                val responseDto = try {
                    json.decodeFromString<PhotoAnalysisResponseDto>(cleanedJson)
                } catch (e: Exception) {
                    Log.e("PhotoAnalysisRepo", "JSON parsing failure. Raw text: $rawText", e)
                    throw IllegalStateException("Failed to parse analysis output from AI response.", e)
                }

                val domainResult = mapper.mapToDomain(responseDto, photoUri).getOrElse { mapException ->
                    throw IllegalStateException("Analysis validation failed: ${mapException.message}", mapException)
                }

                // Clean up bitmap resource
                bitmap.recycle()

                Log.d("PhotoAnalysisRepo", "Photo analysis completed successfully. Overall score: ${domainResult.overallScore}")
                domainResult
            }.onFailure { exception ->
                Log.e("PhotoAnalysisRepo", "Error during photo analysis: ${exception.message}", exception)
            }
        }

    private fun cleanJsonResponse(rawText: String): String {
        return rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun buildAnalysisPrompt(): String {
        return """
            You are a professional profile photo analyzer for dating applications. Analyze the provided image according to these strict guidelines:

            FAIRNESS AND RESPONSIBLE ANALYSIS RULES:
            1. Evaluate ONLY photo quality, lighting, composition, clarity, expression, background, and presentation.
            2. NEVER judge or comment on physical attractiveness, personal worth, or facial aesthetics.
            3. NEVER identify or name the person.
            4. NEVER infer ethnicity, race, religion, identity, age, or sensitive personal attributes.
            5. Do NOT penalize skin tone or physical body characteristics.
            6. Do NOT assume gender.
            7. Do NOT automatically penalize a neutral facial expression.
            8. Do NOT claim that the score predicts dating success.
            9. Do NOT make unsupported claims about personality.
            10. Treat sunglasses, group photos, or partially covered faces as photo suitability factors (explain their impact on profile usefulness), NOT as automatic safety violations.
            11. If a face is not clearly visible, communicate uncertainty rather than inventing observations.

            EVALUATE THESE 6 CRITERIA (each scored 0.0 to 10.0):
            1. "Face visibility and image clarity"
            2. "Lighting and sharpness"
            3. "Composition and framing"
            4. "Expression and eye contact"
            5. "Background and distractions"
            6. "Natural presentation and photo quality"

            For each criterion, provide:
            - "name": Exact criterion name from above list
            - "score": A number between 0.0 and 10.0
            - "observations": Short visual facts observed in the photo
            - "explanation": Why this aspect matters for a profile photo
            - "improvement": One practical suggestion for improvement

            ALSO PROVIDE:
            - "summary": A concise overall summary of the photo suitability.
            - "strengths": 2-3 positive photo attributes.
            - "weaknesses": 1-3 areas needing attention.
            - "retakeSuggestions": Concrete tips if retaking the photo.
            - "isSuitableAsPrimaryPhoto": true if this photo is great as a main profile photo, false if better as secondary or retaken.
            - "uncertainties": List of any unclear aspects (e.g. "Low resolution makes eye direction hard to verify").
            - "safetyObservations": List of safety or moderation notes (e.g. "Sunglasses obscure eyes"). Keep separate from quality score.

            Return ONLY valid JSON matching this structure with no surrounding markdown text outside the JSON:
            {
              "summary": "Concise summary",
              "criteria": [
                {
                  "name": "Face visibility and image clarity",
                  "score": 8.0,
                  "observations": "Observations text",
                  "explanation": "Explanation text",
                  "improvement": "Improvement tip"
                },
                {
                  "name": "Lighting and sharpness",
                  "score": 7.5,
                  "observations": "Observations text",
                  "explanation": "Explanation text",
                  "improvement": "Improvement tip"
                },
                {
                  "name": "Composition and framing",
                  "score": 8.5,
                  "observations": "Observations text",
                  "explanation": "Explanation text",
                  "improvement": "Improvement tip"
                },
                {
                  "name": "Expression and eye contact",
                  "score": 7.0,
                  "observations": "Observations text",
                  "explanation": "Explanation text",
                  "improvement": "Improvement tip"
                },
                {
                  "name": "Background and distractions",
                  "score": 6.5,
                  "observations": "Observations text",
                  "explanation": "Explanation text",
                  "improvement": "Improvement tip"
                },
                {
                  "name": "Natural presentation and photo quality",
                  "score": 8.0,
                  "observations": "Observations text",
                  "explanation": "Explanation text",
                  "improvement": "Improvement tip"
                }
              ],
              "strengths": ["Strength 1", "Strength 2"],
              "weaknesses": ["Weakness 1"],
              "retakeSuggestions": ["Suggestion 1"],
              "isSuitableAsPrimaryPhoto": true,
              "uncertainties": [],
              "safetyObservations": []
            }
        """.trimIndent()
    }
}
