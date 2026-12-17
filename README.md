# DatePe – AI Profile Photo Analyzer

DatePe is an AI-powered Android application that helps users evaluate and improve their dating profile photos through intelligent image analysis and personalized recommendations.

## Features

- Select profile photos using Android Photo Picker.
- Analyze images using Google Gemini AI.
- Get a clear photo suitability verdict.
- Receive a photo quality score out of 10.
- View detailed analysis across six photo-quality criteria.
- Understand photo strengths and areas for improvement.
- Get practical photo improvement and retake suggestions.
- Compare and rank up to three photos.

## Tech Stack

- Kotlin
- Jetpack Compose
- MVVM Architecture
- Koin Dependency Injection
- Kotlin Coroutines
- StateFlow
- Firebase AI Logic
- Google Gemini AI
- Kotlinx Serialization

## Scoring Methodology

The overall photo quality score is calculated in Kotlin using six weighted criteria:

| Criterion | Weight |
|---|---:|
| Face visibility and clarity | 25% |
| Lighting and sharpness | 20% |
| Natural presentation | 20% |
| Composition and framing | 15% |
| Expression and eye contact | 10% |
| Background and distractions | 10% |

Gemini analyzes the image and provides visual observations and individual criterion scores. Kotlin applies the configured weights to calculate the final score.

## Architecture

The application follows MVVM architecture with a repository-based data layer.

- **Presentation:** Jetpack Compose UI and ViewModels.
- **Domain:** Business logic, models and scoring calculations.
- **Data:** Gemini integration, image processing, DTOs and data mapping.
- **Dependency Injection:** Koin.

## Responsible AI and Fairness

DatePe evaluates photo quality and presentation rather than personal attractiveness or identity. It does not attempt to identify individuals or infer sensitive personal attributes.

## Getting Started

1. Clone the repository.
2. Open the project in Android Studio.
3. Configure a Firebase project with Firebase AI Logic.
4. Add your `google-services.json` file inside the `app` directory.
5. Sync Gradle and run the application.

## Disclaimer

The score represents photo quality and presentation based on defined evaluation criteria. It is not a prediction of dating success.

---

**DatePe – Helping you put your best profile photo forward.**