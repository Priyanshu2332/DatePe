package com.datepe.photoanalyzer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.datepe.photoanalyzer.presentation.analyzer.PhotoAnalyzerScreen
import com.datepe.photoanalyzer.ui.theme.DatePeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DatePeTheme {
                PhotoAnalyzerScreen()
            }
        }
    }
}
