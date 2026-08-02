package com.fusion.provideo.domain.model

/**
 * Recording state and statistics
 */
data class RecordingState(
    val isRecording: Boolean = false,
    val recordingTimeMs: Long = 0L,
    val remainingTimeMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val droppedFrames: Int = 0,
    val currentBitrateMbps: Float = 0f,
    val frameTimeMs: Float = 0f,
    val temperatureCelsius: Float = 0f,
    val encoderError: String? = null
) {
    val formattedRecordingTime: String
        get() = formatTime(recordingTimeMs)
    
    val formattedRemainingTime: String
        get() = formatTime(remainingTimeMs)
    
    private fun formatTime(ms: Long): String {
        val seconds = ms / 1000
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format("%02d:%02d", minutes, secs)
        }
    }
}
