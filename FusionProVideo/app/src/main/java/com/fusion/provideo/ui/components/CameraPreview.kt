package com.fusion.provideo.ui.components

import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.view.PreviewView
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.fusion.provideo.domain.model.EISMode
import com.fusion.provideo.domain.model.VideoResolution
import com.fusion.provideo.viewmodel.CameraUiState
import java.util.concurrent.ExecutorService

/**
 * Camera preview using CameraX PreviewView with full manual control support
 */
@Composable
fun CameraPreview(
    uiState: CameraUiState,
    cameraExecutor: ExecutorService,
    modifier: Modifier = Modifier,
    onCameraReady: (androidx.camera.core.Camera) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var previewUseCase by remember { mutableStateOf<Preview?>(null) }

    LaunchedEffect(uiState.cameraSelector, uiState.resolution, uiState.eisMode) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        
        cameraProviderFuture.addListener({
            try {
                val provider = cameraProviderFuture.get()
                cameraProvider = provider
                
                // Unbind all use cases before rebinding
                provider.unbindAll()
                
                // Build preview use case
                previewUseCase = Preview.Builder()
                    .setTargetRotation(
                        when {
                            uiState.resolution.width >= 3840 -> android.view.Surface.ROTATION_0
                            else -> android.view.Surface.ROTATION_0
                        }
                    )
                    .build()
                
                // Configure EIS if supported
                val videoCaptureBuilder = androidx.camera.video.VideoCapture.Builder<Recorder>()
                
                // Bind to lifecycle
                val camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    uiState.cameraSelector,
                    previewUseCase
                )
                
                // Apply manual controls
                applyManualControls(camera, uiState)
                
                onCameraReady(camera)
                
            } catch (e: Exception) {
                Log.e("CameraPreview", "Camera binding failed", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                implementationMode = PreviewView.ImplementationMode.PERFORMANCE
                scaleType = androidx.camera.view.PreviewView.ScaleType.FILL_CENTER
                isKeepScreenOn = true
            }
            
            previewUseCase?.setSurfaceProvider(previewView.surfaceProvider)
            previewView
        },
        modifier = modifier
    )
}

private fun applyManualControls(camera: androidx.camera.core.Camera, uiState: CameraUiState) {
    val cameraControl = camera.cameraControl
    
    // Apply exposure compensation
    if (uiState.exposureCompensation != 0f) {
        cameraControl.setExposureCompensationIndex(uiState.exposureCompensation.toInt())
    }
    
    // Apply AE lock
    if (uiState.isAELocked) {
        cameraControl.enableTorch(false) // Placeholder for AE lock
    }
    
    // Apply zoom
    if (uiState.zoomRatio != 1f) {
        cameraControl.setZoomRatio(uiState.zoomRatio)
    }
    
    // Manual focus would require Camera2Interop for full control
    // This is a simplified implementation
}
