package com.fusion.provideo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import dagger.hilt.android.AndroidEntryPoint
import com.fusion.provideo.ui.screens.CameraScreen
import com.fusion.provideo.ui.theme.FusionProVideoTheme

/**
 * Main Activity for Fusion Pro Video application
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            FusionProVideoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CameraScreen(
                        onNavigateToGallery = {
                            // Navigate to gallery - open system gallery
                            openGallery()
                        },
                        onNavigateToSettings = {
                            // Navigate to settings screen
                            // In a full implementation, this would use navigation
                        }
                    )
                }
            }
        }
    }
    
    private fun openGallery() {
        // Open system gallery for captured videos
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(
                android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                "video/*"
            )
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            // Handle case where no gallery app is available
        }
    }
}
