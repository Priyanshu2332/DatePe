package com.datepe.photoanalyzer.presentation.analyzer.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.datepe.photoanalyzer.domain.model.PhotoSuitabilityVerdict
import com.datepe.photoanalyzer.presentation.analyzer.AnalyzedPhotoItem
import java.util.Locale

@Composable
fun PhotoAnalysisReportView(
    item: AnalyzedPhotoItem,
    onResetClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val result = item.result
    val overallScore = result.overallScore
    val scoreColor = when {
        overallScore >= 8.0 -> Color(0xFF2E7D32)
        overallScore >= 6.0 -> Color(0xFFE65100)
        else -> Color(0xFFC62828)
    }

    val verdictColor = when (result.verdict) {
        PhotoSuitabilityVerdict.SUITABLE -> Color(0xFF2E7D32)
        PhotoSuitabilityVerdict.NOT_SUITABLE -> Color(0xFFC62828)
        PhotoSuitabilityVerdict.UNABLE_TO_DETERMINE -> Color(0xFFE65100)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Overall Score Card Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = scoreColor.copy(alpha = 0.1f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Photo preview + score ring side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        val bitmap = rememberBitmapFromUri(item.uri)
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = "Analyzed Profile Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "Photo", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Surface(
                            color = scoreColor,
                            shape = CircleShape
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = String.format(Locale.US, "%.1f", overallScore),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "/ 10",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Suitability Verdict Badge
                        Surface(
                            color = verdictColor,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "Verdict: ${result.verdict.label}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Verdict Explanation Card / Text
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(verdictColor.copy(alpha = 0.12f))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Suitability: ${result.verdict.label}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = verdictColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = result.verdictExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Summary
                Text(
                    text = result.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Strengths & Weaknesses Card
        if (result.strengths.isNotEmpty() || result.weaknesses.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (result.strengths.isNotEmpty()) {
                        Text(
                            text = "✨ Strengths",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        result.strengths.forEach { s ->
                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                Text(text = "• ", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                Text(text = s, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (result.strengths.isNotEmpty() && result.weaknesses.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (result.weaknesses.isNotEmpty()) {
                        Text(
                            text = "⚠️ Areas for Attention",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        result.weaknesses.forEach { w ->
                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                Text(text = "• ", fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                Text(text = w, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Retake suggestions
        if (result.retakeSuggestions.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "📸 Retake & Improvement Tips",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    result.retakeSuggestions.forEach { tip ->
                        Row(modifier = Modifier.padding(vertical = 3.dp)) {
                            Text(text = "💡 ", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Criteria Breakdown Header
        Text(
            text = "Detailed Quality Criteria Breakdown",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        // 6 Criteria Cards
        result.criteriaResults.forEach { cResult ->
            CriterionScoreCard(criterionResult = cResult)
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Safety Observations & Uncertainties if present
        if (result.safetyObservations.isNotEmpty() || result.uncertainties.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (result.safetyObservations.isNotEmpty()) {
                        Text(
                            text = "Note / Photo Context:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        result.safetyObservations.forEach { obs ->
                            Text(text = "• $obs", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (result.uncertainties.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Uncertainties:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        result.uncertainties.forEach { u ->
                            Text(text = "• $u", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Engineering explanation note
        Text(
            text = result.scoreExplanationNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Reset / Analyze Another Photo button
        OutlinedButton(
            onClick = onResetClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "Analyze Another Photo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
