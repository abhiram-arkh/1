package com.fusion.provideo.util

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton
import com.fusion.provideo.domain.model.AudioLevel

/**
 * Real-time audio capture and level meter
 */
@Singleton
class AudioMeter @Inject constructor() {
    
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private val _audioLevel = MutableStateFlow(AudioLevel())
    val audioLevel: StateFlow<AudioLevel> = _audioLevel
    
    private val _isAvailable = MutableStateFlow(false)
    val isAvailable: StateFlow<Boolean> = _isAvailable
    
    init {
        checkAvailability()
    }
    
    private fun checkAvailability() {
        _isAvailable.value = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT
        ) != AudioRecord.ERROR_BAD_VALUE
    }
    
    fun start() {
        if (isRecording) return
        
        try {
            val bufferSize = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT
            ) * 2
            
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.CAMCORDER,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )
            
            audioRecord?.startRecording()
            isRecording = true
            
            scope.launch {
                analyzeAudioLevels()
            }
        } catch (e: SecurityException) {
            _isAvailable.value = false
        } catch (e: Exception) {
            _isAvailable.value = false
        }
    }
    
    fun stop() {
        isRecording = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        _audioLevel.value = AudioLevel()
    }
    
    private suspend fun analyzeAudioLevels() {
        val samples = ShortArray(1024)
        var peakLeft = 0f
        var peakRight = 0f
        
        while (isRecording && audioRecord?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
            val read = audioRecord?.read(samples, 0, samples.size) ?: 0
            
            if (read > 0) {
                var leftSum = 0f
                var rightSum = 0f
                var leftPeak = 0f
                var rightPeak = 0f
                
                for (i in 0 until read step 2) {
                    val left = samples[i] / 32768f
                    val right = if (i + 1 < read) samples[i + 1] / 32768f else left
                    
                    leftSum += left * left
                    rightSum += right * right
                    leftPeak = maxOf(leftPeak, kotlin.math.abs(left))
                    rightPeak = maxOf(rightPeak, kotlin.math.abs(right))
                }
                
                val channelCount = read / 2
                if (channelCount > 0) {
                    val rmsLeft = kotlin.math.sqrt(leftSum / channelCount)
                    val rmsRight = kotlin.math.sqrt(rightSum / channelCount)
                    
                    peakLeft = maxOf(peakLeft * 0.9f, leftPeak)
                    peakRight = maxOf(peakRight * 0.9f, rightPeak)
                    
                    _audioLevel.emit(
                        AudioLevel(
                            leftChannel = rmsLeft,
                            rightChannel = rmsRight,
                            peakLeft = peakLeft,
                            peakRight = peakRight
                        )
                    )
                }
            }
            
            delay(50)
        }
    }
    
    companion object {
        private const val SAMPLE_RATE = 48000
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_STEREO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }
}
