package com.fusion.provideo.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persistent settings stored in Room database
 */
@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Int = 0,
    
    // Video Settings - using enum string values for persistence
    val defaultResolution: VideoResolution = VideoResolution.RES_1080P,
    val defaultFps: Int = 30,
    val defaultCodec: VideoCodec = VideoCodec.H264,
    val defaultBitrate: Int = 50,
    val eisMode: EISMode = EISMode.STANDARD,
    
    // Audio Settings
    val audioEnabled: Boolean = true,
    val audioBitrateKbps: Int = 192,
    val audioGain: Float = 1.0f,
    val noiseReduction: Boolean = true,
    val windFilter: Boolean = false,
    
    // Manual Controls
    val iso: Int? = null,
    val shutterSpeed: Long? = null,
    val whiteBalance: Int? = null,
    val focusDistance: Float? = null,
    val exposureCompensation: Float = 0f,
    
    // UI Settings
    val showGrid: Boolean = false,
    val showHistogram: Boolean = false,
    val showZebras: Boolean = false,
    val showFalseColor: Boolean = false,
    val showFocusPeaking: Boolean = false,
    val showLevelIndicator: Boolean = true,
    val showAudioMeter: Boolean = true,
    val showBitrateMonitor: Boolean = true,
    val showFrameTimeMonitor: Boolean = false,
    
    // Theme
    val darkTheme: Boolean = true,
    
    // Advanced
    val lockExposure: Boolean = false,
    val lockFocus: Boolean = false,
    val lockWhiteBalance: Boolean = false
)
