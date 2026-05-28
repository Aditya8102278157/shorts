package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ui.MainShortsScreen
import com.example.ui.ShortsViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ShortsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup true immersive edge-to-edge viewport
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme(
                darkTheme = true, // Immersive shorts experience defaults beautifully to dark mode
                dynamicColor = false // Consistent high-contrast color tones
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainShortsScreen(viewModel = viewModel)
                }
            }
        }
    }
}
