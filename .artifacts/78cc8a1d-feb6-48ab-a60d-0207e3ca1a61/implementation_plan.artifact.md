# Implementation Plan - DatePe Strict Assignment Alignment & Code Simplification

This plan outlines the code cleanup, removal of primary/secondary classification, addition of the assignment's required Suitability Verdict, and code architecture simplification.

## User Review Required

> [!IMPORTANT]
> - **Removal of Primary/Secondary Classification**: We will completely remove `isSuitableAsPrimaryPhoto` and "Primary/Secondary" UI badges per the prompt instructions.
> - **Addition of Suitability Verdict**: We will introduce a clear engineering-defined Verdict (`Suitable`, `Not Suitable`, `Unable to Determine`) based on score and face clarity thresholds.
> - **Ranking Labels**: Multi-photo comparison will use "Highest Scoring", "Second Highest", and "Third Highest" instead of primary recommendations.

## Proposed Changes

### Domain & Data Models
- #### [MODIFY] [PhotoAnalysisResponseDto.kt](file:///C:/Users/HP-PC/AndroidStudioProjects/DatePe/app/src/main/java/com/datepe/photoanalyzer/data/model/PhotoAnalysisResponseDto.kt)
  - Remove `isSuitableAsPrimaryPhoto`.
- #### [MODIFY] [PhotoAnalysisResult.kt](file:///C:/Users/HP-PC/AndroidStudioProjects/DatePe/app/src/main/java/com/datepe/photoanalyzer/domain/model/PhotoAnalysisResult.kt)
  - Remove `isSuitableAsPrimaryPhoto`.
  - Add `verdict: PhotoSuitabilityVerdict` (`SUITABLE`, `NOT_SUITABLE`, `UNABLE_TO_DETERMINE`) and `verdictExplanation: String`.
- #### [MODIFY] [PhotoRankingResult.kt](file:///C:/Users/HP-PC/AndroidStudioProjects/DatePe/app/src/main/java/com/datepe/photoanalyzer/domain/model/PhotoRankingResult.kt)
  - Remove `isPrimaryRecommendation` from `AnalyzedPhotoItem`.
  - Update `PhotoRankingResult` summary labels to "Highest Scoring", "Second Highest", "Third Highest".

### Mappers & Use Cases
- #### [MODIFY] [PhotoAnalysisMapper.kt](file:///C:/Users/HP-PC/AndroidStudioProjects/DatePe/app/src/main/java/com/datepe/photoanalyzer/data/mapper/PhotoAnalysisMapper.kt)
  - Implement deterministic verdict calculation:
    - `SUITABLE`: overallScore >= 6.5 and face visibility score >= 6.0.
    - `NOT_SUITABLE`: overallScore < 5.0 or face visibility score < 4.0.
    - `UNABLE_TO_DETERMINE`: 5.0 <= overallScore < 6.5 or significant uncertainties.
- #### [MODIFY] [AnalyzeProfilePhotoUseCase.kt](file:///C:/Users/HP-PC/AndroidStudioProjects/DatePe/app/src/main/java/com/datepe/photoanalyzer/domain/usecase/AnalyzeProfilePhotoUseCase.kt)
  - Sort multiple photos purely by `overallScore` descending ("Highest Scoring", "Second Highest", "Third Highest").

### Presentation & UI Components
- #### [MODIFY] [PhotoAnalysisReportView.kt](file:///C:/Users/HP-PC/AndroidStudioProjects/DatePe/app/src/main/java/com/datepe/photoanalyzer/presentation/analyzer/components/PhotoAnalysisReportView.kt)
  - Replace Primary/Secondary badge with Suitability Verdict badge (`Suitable`, `Not Suitable`, `Unable to Determine`) and explanation.
- #### [MODIFY] [PhotoRankingView.kt](file:///C:/Users/HP-PC/AndroidStudioProjects/DatePe/app/src/main/java/com/datepe/photoanalyzer/presentation/analyzer/components/PhotoRankingView.kt)
  - Display ranking items labeled by rank and score without primary recommendation badges.
- #### [MODIFY] [PhotoAnalyzerUiState.kt](file:///C:/Users/HP-PC/AndroidStudioProjects/DatePe/app/src/main/java/com/datepe/photoanalyzer/presentation/analyzer/PhotoAnalyzerUiState.kt)
  - Simplify `AnalyzedPhotoItem` by removing `isPrimaryRecommendation`.

## Verification Plan

### Automated Tests
- Run `app:testDebugUnitTest` to verify scoring, mapping, and verdict logic.

### Manual Verification
- Build and run debug application (`app:assembleDebug`).
