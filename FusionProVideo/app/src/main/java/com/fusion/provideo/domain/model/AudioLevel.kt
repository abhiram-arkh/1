package com.fusion.provideo.domain.model

/**
 * Audio level data for meter display
 */
data class AudioLevel(
    val leftChannel: Float = 0f,
    val rightChannel: Float = 0f,
    val peakLeft: Float = 0f,
    val peakRight: Float = 0f
) {
    companion object {
        const val SILENCE_THRESHOLD = 0.01f
        const val CLIP_THRESHOLD = 0.95f
    }
}
