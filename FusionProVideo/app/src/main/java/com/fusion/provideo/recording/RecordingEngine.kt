package com.fusion.provideo.recording

import android.content.Context
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.os.Handler
import android.os.Looper
import androidx.camera.core.Camera
import androidx.camera.video.*
import com.fusion.provideo.domain.model.EISMode
import com.fusion.provideo.domain.model.VideoCodec
import com.fusion.provideo.domain.model.VideoResolution
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ExecutorService
import kotlin.math.roundToInt

/**
 * Professional video recording engine with hardware encoding
 */
class RecordingEngine(
    private val context: Context,
    private val executor: ExecutorService
) {
    private var videoCapture: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    
    private var recordingStartTime: Long = 0
    private var recordingStateCallback: ((RecordingState) -> Unit)? = null
    private var thermalListener: ((Float) -> Unit)? = null
    
    /**
     * Configure the recorder with specified settings
     */
    fun configureRecorder(
        resolution: VideoResolution,
        fps: Int,
        codec: VideoCodec,
        bitrateMbps: Int,
        eisMode: EISMode,
        audioEnabled: Boolean = true,
        audioBitrateKbps: Int = 192
    ): VideoCapture<Recorder> {
        val width = resolution.width
        val height = resolution.height
        
        // Build video format
        val videoFormat = MediaFormat.createVideoFormat(getCodecMimeType(codec), width, height).apply {
            setInteger(MediaFormat.KEY_BIT_RATE, bitrateMbps * 1_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            
            // Set profile and level for better compatibility
            when (codec) {
                VideoCodec.H264 -> {
                    setInteger(MediaFormat.KEY_PROFILE, MediaCodecInfo.CodecProfileLevel.AVCProfileHigh)
                    setInteger(MediaFormat.KEY_LEVEL, MediaCodecInfo.CodecProfileLevel.AVCLevel42)
                }
                VideoCodec.HEVC -> {
                    setInteger(MediaFormat.KEY_PROFILE, MediaCodecInfo.CodecProfileLevel.HEVCProfileMain)
                    setInteger(MediaFormat.KEY_LEVEL, MediaCodecInfo.CodecProfileLevel.HEVCMainTierLevel51)
                }
            }
        }
        
        // Build recorder with hardware encoder
        val recorder = Recorder.Builder()
            .setResolutionHint(resolution.width, resolution.height)
            .setVideoFormat(videoFormat)
            .setAudioEncoder(AudioEncoder.AAC)
            .setAudioBitrate(audioBitrateKbps * 1000)
            .setSampleRate(48000)
            .setChannelCount(2)
            .build()
        
        videoCapture = VideoCapture.withOutput(recorder)
        return videoCapture!!
    }
    
    /**
     * Start recording to DCIM/FusionProVideo directory
     */
    fun startRecording(
        camera: Camera,
        outputFile: File? = null
    ): File {
        val capture = videoCapture ?: throw IllegalStateException("Recorder not configured")
        
        // Create output file if not provided
        val output = outputFile ?: createOutputFile()
        
        val outputOptions = FileOutputOptions.Builder(output).build()
        
        recordingStartTime = System.currentTimeMillis()
        
        activeRecording = capture.output
            .prepareRecording(context, outputOptions)
            .withAudioEnabled()
            .start(executor) { event ->
                handleRecordingEvent(event)
            }
        
        return output
    }
    
    /**
     * Stop current recording
     */
    fun stopRecording(): File? {
        val recording = activeRecording ?: return null
        
        var resultFile: File? = null
        
        val latch = java.util.concurrent.CountDownLatch(1)
        
        recording.stop { result ->
            resultFile = result.outputResults.firstOrNull()?.outputFile
            latch.countDown()
        }
        
        // Wait for completion (with timeout)
        try {
            latch.await(5, java.util.concurrent.TimeUnit.SECONDS)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        
        activeRecording = null
        return resultFile
    }
    
    /**
     * Check if currently recording
     */
    fun isRecording(): Boolean = activeRecording != null
    
    /**
     * Get current recording duration in milliseconds
     */
    fun getRecordingDurationMs(): Long {
        return if (recordingStartTime > 0) {
            System.currentTimeMillis() - recordingStartTime
        } else 0
    }
    
    /**
     * Estimate remaining recording time based on bitrate and available storage
     */
    fun estimateRemainingTimeMs(bitrateMbps: Int, availableBytes: Long): Long {
        if (bitrateMbps <= 0 || availableBytes <= 0) return 0
        
        // Convert bitrate to bytes per millisecond
        val bytesPerMs = (bitrateMbps * 1_000_000L) / 8000L
        
        return availableBytes / bytesPerMs
    }
    
    /**
     * Set callback for recording state changes
     */
    fun setRecordingStateCallback(callback: (RecordingState) -> Unit) {
        recordingStateCallback = callback
    }
    
    /**
     * Set thermal throttling listener
     */
    fun setThermalListener(listener: (Float) -> Unit) {
        thermalListener = listener
    }
    
    private fun handleRecordingEvent(event: VideoRecordEvent) {
        when (event) {
            is VideoRecordEvent.Start -> {
                recordingStateCallback?.invoke(RecordingState.STARTED)
            }
            is VideoRecordEvent.Finalize -> {
                if (event.hasError()) {
                    recordingStateCallback?.invoke(RecordingState.ERROR(event.error))
                } else {
                    recordingStateCallback?.invoke(RecordingState.COMPLETED)
                }
                activeRecording = null
            }
            is VideoRecordEvent.Status -> {
                val durationMs = System.currentTimeMillis() - recordingStartTime
                recordingStateCallback?.invoke(
                    RecordingState.RECORDING(
                        durationMs = durationMs,
                        numBytesWritten = event.numBytesWritten
                    )
                )
            }
        }
    }
    
    private fun createOutputFile(): File {
        // Create DCIM/FusionProVideo directory
        val dcimDir = context.getExternalFilesDir(null)?.parentFile?.let {
            File(it, "DCIM")
        } ?: context.filesDir
        
        val fusionProVideoDir = File(dcimDir, "FusionProVideo")
        fusionProVideoDir.mkdirs()
        
        // Generate filename with timestamp
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(fusionProVideoDir, "FPV_$timestamp.mp4")
    }
    
    private fun getCodecMimeType(codec: VideoCodec): String {
        return when (codec) {
            VideoCodec.H264 -> MediaFormat.MIMETYPE_VIDEO_AVC
            VideoCodec.HEVC -> MediaFormat.MIMETYPE_VIDEO_HEVC
        }
    }
    
    /**
     * Release resources
     */
    fun release() {
        if (isRecording()) {
            stopRecording()
        }
        videoCapture = null
    }
}

/**
 * Recording state sealed class
 */
sealed class RecordingState {
    object STARTED : RecordingState()
    data class RECORDING(val durationMs: Long, val numBytesWritten: Long) : RecordingState()
    object COMPLETED : RecordingState()
    data class ERROR(val errorCode: Int) : RecordingState()
}
