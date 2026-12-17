package com.datepe.photoanalyzer.presentation.analyzer

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.datepe.photoanalyzer.presentation.analyzer.components.PhotoAnalysisReportView
import com.datepe.photoanalyzer.presentation.analyzer.components.PhotoRankingView
import com.datepe.photoanalyzer.presentation.analyzer.components.PhotoSelectionView
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoAnalyzerScreen(
    modifier: Modifier = Modifier,
    viewModel: PhotoAnalyzerViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    // Handle system back navigation according to state
    BackHandler(enabled = uiState !is PhotoAnalyzerUiState.Idle) {
        viewModel.onEvent(PhotoAnalyzerUiEvent.BackButtonPressed)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "💖", style = MaterialTheme.typography.titleMedium)
                        }

                        Column {
                            Text(
                                text = "DatePe",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Profile Photo Analyzer",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val state = uiState) {
                is PhotoAnalyzerUiState.Idle -> {
                    PhotoSelectionView(
                        selectedUris = emptyList(),
                        onPhotosSelected = { uris -> viewModel.onEvent(PhotoAnalyzerUiEvent.PhotosSelected(uris)) },
                        onPhotoRemoved = { idx -> viewModel.onEvent(PhotoAnalyzerUiEvent.PhotoRemoved(idx)) },
                        onPhotoReplaced = { idx, uri -> viewModel.onEvent(PhotoAnalyzerUiEvent.PhotoReplaced(idx, uri)) },
                        onAnalyzeClicked = { viewModel.onEvent(PhotoAnalyzerUiEvent.AnalyzeClicked) }
                    )
                }

                is PhotoAnalyzerUiState.Selected -> {
                    PhotoSelectionView(
                        selectedUris = state.uris,
                        onPhotosSelected = { uris -> viewModel.onEvent(PhotoAnalyzerUiEvent.PhotosSelected(uris)) },
                        onPhotoRemoved = { idx -> viewModel.onEvent(PhotoAnalyzerUiEvent.PhotoRemoved(idx)) },
                        onPhotoReplaced = { idx, uri -> viewModel.onEvent(PhotoAnalyzerUiEvent.PhotoReplaced(idx, uri)) },
                        onAnalyzeClicked = { viewModel.onEvent(PhotoAnalyzerUiEvent.AnalyzeClicked) }
                    )
                }

                is PhotoAnalyzerUiState.Analyzing -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(56.dp),
                                strokeWidth = 4.dp
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "Analyzing Profile Photo",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = state.progressMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Evaluating face clarity, lighting, framing, expression & background...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is PhotoAnalyzerUiState.Success -> {
                    val activeIndex = state.activeIndex.coerceIn(state.items.indices)
                    val activeItem = state.items[activeIndex]

                    if (state.rankingResult != null && state.items.size > 1) {
                        PhotoRankingView(
                            items = state.items,
                            rankingResult = state.rankingResult,
                            selectedIndex = activeIndex,
                            onTabSelected = { idx -> viewModel.onEvent(PhotoAnalyzerUiEvent.ActiveTabSelected(idx)) }
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    PhotoAnalysisReportView(
                        item = activeItem,
                        onResetClicked = { viewModel.onEvent(PhotoAnalyzerUiEvent.ResetClicked) }
                    )
                }

                is PhotoAnalyzerUiState.Error -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "⚠️ Analysis Error",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (state.uris.isNotEmpty()) {
                                    Button(
                                        onClick = { viewModel.onEvent(PhotoAnalyzerUiEvent.RetryClicked) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(text = "Retry")
                                    }
                                }

                                OutlinedButton(
                                    onClick = { viewModel.onEvent(PhotoAnalyzerUiEvent.ResetClicked) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(text = "Select New Photo")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
