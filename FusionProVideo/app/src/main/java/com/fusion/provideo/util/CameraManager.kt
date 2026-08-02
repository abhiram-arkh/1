package com.fusion.provideo.util

import android.content.Context
import android.hardware.camera2.*
import android.util.Range
import android.util.Size
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import com.fusion.provideo.domain.model.VideoResolution
import com.fusion.provideo.domain.model.FrameRate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Singleton
class CameraManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val cameraManager: CameraManager2 = 
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager2
    
    private val _availableCameras = MutableStateFlow<List<String>>(emptyList())
    val availableCameras: StateFlow<List<String>> = _availableCameras
    
    private val _supportedResolutions = MutableStateFlow<List<VideoResolution>>(emptyList())
    val supportedResolutions: StateFlow<List<VideoResolution>> = _supportedResolutions
    
    private val _supportedFrameRates = MutableStateFlow<List<FrameRate>>(emptyList())
    val supportedFrameRates: StateFlow<List<FrameRate>> = _supportedFrameRates
    
    var currentCameraId: String? = null
        private set
    
    init {
        discoverCameras()
    }
    
    fun discoverCameras() {
        val ids = cameraManager.cameraIdList.toList()
        _availableCameras.value = ids
        
        if (ids.isNotEmpty()) {
            currentCameraId = ids.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            } ?: ids.first()
            
            loadCapabilities(currentCameraId!!)
        }
    }
    
    private fun loadCapabilities(cameraId: String) {
        try {
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            val streamConfigMap = characteristics.get(
                CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP
            ) ?: return
            
            // Get supported resolutions
            val sizes = streamConfigMap.getOutputSizes(MediaRecorder::class.java)
                ?.mapNotNull { s ->
                    VideoResolution.ALL.find { it.width == s.width && it.height == s.height }
                }?.distinct() ?: emptyList()
            _supportedResolutions.value = sizes.ifEmpty { VideoResolution.ALL }
            
            // Get supported frame rates
            val fpsRanges = characteristics.get(
                CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES
            ) ?: return
            
            val fpsSet = mutableSetOf<Int>()
            fpsRanges.forEach { range ->
                if (range.lower in 24..60) fpsSet.add(range.lower)
                if (range.upper in 24..60) fpsSet.add(range.upper)
            }
            
            _supportedFrameRates.value = fpsSet.mapNotNull { fps ->
                FrameRate.ALL.find { it.fps == fps }
            }.ifEmpty { listOf(FrameRate.FPS_30) }
            
        } catch (e: Exception) {
            _supportedResolutions.value = VideoResolution.ALL
            _supportedFrameRates.value = listOf(FrameRate.FPS_30)
        }
    }
    
    fun getCameraCharacteristics(cameraId: String): CameraCharacteristics {
        return cameraManager.getCameraCharacteristics(cameraId)
    }
    
    fun isEisSupported(cameraId: String): Boolean {
        return try {
            val characteristics = getCameraCharacteristics(cameraId)
            val availableEffects = characteristics.get(
                CameraCharacteristics.CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES
            )
            availableEffects?.contains(CameraMetadata.CONTROL_VIDEO_STABILIZATION_MODE_ON) == true
        } catch (e: Exception) {
            false
        }
    }
    
    fun getAvailableBitrateRange(resolution: VideoResolution, fps: Int): ClosedFloatingPointRange<Float> {
        // POCO X5 Pro with Snapdragon 778G supports up to ~100Mbps for 4K
        // Higher for lower resolutions
        return when {
            resolution.width >= 3840 -> 25f..100f
            resolution.width >= 1920 -> 25f..150f
            else -> 25f..200f
        }
    }
    
    companion object {
        const val DEFAULT_BITRATE_MBPS = 50
        const val MAX_BITRATE_MBPS = 250
    }
}
