package com.fusion.provideo.viewmodel

import android.app.Application
import androidx.camera.core.CameraSelector
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fusion.provideo.data.repository.SettingsRepositoryImpl
import com.fusion.provideo.domain.model.AppSettings
import com.fusion.provideo.domain.model.EISMode
import com.fusion.provideo.domain.model.VideoCodec
import com.fusion.provideo.domain.model.VideoResolution
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main ViewModel for the camera screen
 */
@HiltViewModel
class CameraViewModel @Inject constructor(
    application: Application,
    private val settingsRepository: SettingsRepositoryImpl
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val savedSettings = settingsRepository.getOrCreateDefaultSettings()
            _settings.value = savedSettings
            updateUiStateFromSettings(savedSettings)
        }
    }

    private fun updateUiStateFromSettings(settings: AppSettings) {
        _uiState.update { currentState ->
            currentState.copy(
                resolution = settings.defaultResolution,
                fps = settings.defaultFps,
                codec = settings.defaultCodec,
                bitrateMbps = settings.defaultBitrate,
                eisMode = settings.eisMode,
                showGrid = settings.showGrid,
                showHistogram = settings.showHistogram,
                showFocusPeaking = settings.showFocusPeaking,
                showZebra = settings.showZebra,
                showLevelIndicator = settings.showLevelIndicator
            )
        }
    }

    fun setResolution(resolution: VideoResolution) {
        _uiState.update { it.copy(resolution = resolution) }
        saveSetting { it.copy(defaultResolution = resolution) }
    }

    fun setFps(fps: Int) {
        _uiState.update { it.copy(fps = fps) }
        saveSetting { it.copy(defaultFps = fps) }
    }

    fun setCodec(codec: VideoCodec) {
        _uiState.update { it.copy(codec = codec) }
        saveSetting { it.copy(defaultCodec = codec) }
    }

    fun setBitrate(bitrate: Int) {
        _uiState.update { it.copy(bitrateMbps = bitrate) }
        saveSetting { it.copy(defaultBitrate = bitrate) }
    }

    fun setEisMode(mode: EISMode) {
        _uiState.update { it.copy(eisMode = mode) }
        saveSetting { it.copy(eisMode = mode) }
    }

    fun toggleGrid() {
        _uiState.update { it.copy(showGrid = !it.showGrid) }
        saveSetting { it.copy(showGrid = !_uiState.value.showGrid) }
    }

    fun toggleHistogram() {
        _uiState.update { it.copy(showHistogram = !it.showHistogram) }
        saveSetting { it.copy(showHistogram = !_uiState.value.showHistogram) }
    }

    fun toggleFocusPeaking() {
        _uiState.update { it.copy(showFocusPeaking = !it.showFocusPeaking) }
        saveSetting { it.copy(showFocusPeaking = !_uiState.value.showFocusPeaking) }
    }

    fun toggleZebra() {
        _uiState.update { it.copy(showZebra = !it.showZebra) }
        saveSetting { it.copy(showZebra = !_uiState.value.showZebra) }
    }

    fun toggleLevelIndicator() {
        _uiState.update { it.copy(showLevelIndicator = !it.showLevelIndicator) }
        saveSetting { it.copy(showLevelIndicator = !_uiState.value.showLevelIndicator) }
    }

    fun setManualISO(iso: Int?) {
        _uiState.update { it.copy(manualISO = iso) }
    }

    fun setManualShutterSpeed(shutterSpeed: Long?) {
        _uiState.update { it.copy(manualShutterSpeed = shutterSpeed) }
    }

    fun setManualWB(wb: Int?) {
        _uiState.update { it.copy(manualWB = wb) }
    }

    fun setManualFocusDistance(distance: Float?) {
        _uiState.update { it.copy(manualFocusDistance = distance) }
    }

    fun setExposureCompensation(ev: Float) {
        _uiState.update { it.copy(exposureCompensation = ev) }
    }

    fun toggleAELock() {
        _uiState.update { it.copy(isAELocked = !it.isAELocked) }
    }

    fun toggleAFLock() {
        _uiState.update { it.copy(isAFLocked = !it.isAFLocked) }
    }

    fun toggleAWBLock() {
        _uiState.update { it.copy(isAWBLocked = !it.isAWBLocked) }
    }

    fun setAudioGain(gain: Float) {
        _uiState.update { it.copy(audioGain = gain) }
    }

    fun toggleNoiseReduction() {
        _uiState.update { it.copy(noiseReductionEnabled = !it.noiseReductionEnabled) }
    }

    fun toggleWindFilter() {
        _uiState.update { it.copy(windFilterEnabled = !it.windFilterEnabled) }
    }

    fun startRecording() {
        _uiState.update { it.copy(isRecording = true, recordingTimeMs = 0) }
    }

    fun stopRecording() {
        _uiState.update { it.copy(isRecording = false) }
    }

    fun updateRecordingTime(timeMs: Long) {
        _uiState.update { it.copy(recordingTimeMs = timeMs) }
    }

    fun setCameraSelector(selector: CameraSelector) {
        _uiState.update { it.copy(cameraSelector = selector) }
    }

    fun onZoomRatioChanged(ratio: Float) {
        _uiState.update { it.copy(zoomRatio = ratio.coerceIn(1f, 10f)) }
    }

    fun triggerAutoFocus() {
        _uiState.update { it.copy(autoFocusTriggered = true) }
    }

    fun resetAutoFocusTrigger() {
        _uiState.update { it.copy(autoFocusTriggered = false) }
    }

    private fun saveSetting(modifier: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            val currentSettings = _settings.value
            val updatedSettings = modifier(currentSettings)
            _settings.value = updatedSettings
            settingsRepository.saveSettings(updatedSettings)
        }
    }
}

data class CameraUiState(
    val resolution: VideoResolution = VideoResolution.RES_1080P,
    val fps: Int = 30,
    val codec: VideoCodec = VideoCodec.H264,
    val bitrateMbps: Int = 50,
    val eisMode: EISMode = EISMode.STANDARD,
    val showGrid: Boolean = false,
    val showHistogram: Boolean = false,
    val showFocusPeaking: Boolean = false,
    val showZebra: Boolean = false,
    val showLevelIndicator: Boolean = false,
    val manualISO: Int? = null,
    val manualShutterSpeed: Long? = null,
    val manualWB: Int? = null,
    val manualFocusDistance: Float? = null,
    val exposureCompensation: Float = 0f,
    val isAELocked: Boolean = false,
    val isAFLocked: Boolean = false,
    val isAWBLocked: Boolean = false,
    val audioGain: Float = 1.0f,
    val noiseReductionEnabled: Boolean = false,
    val windFilterEnabled: Boolean = false,
    val isRecording: Boolean = false,
    val recordingTimeMs: Long = 0,
    val cameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA,
    val zoomRatio: Float = 1f,
    val autoFocusTriggered: Boolean = false,
    val remainingStorageBytes: Long = 0L,
    val batteryLevel: Int = 100,
    val droppedFrameCount: Long = 0,
    val currentBitrate: Int = 0,
    val frameTimeMs: Long = 0,
    val temperatureCelsius: Float = 0f
)
