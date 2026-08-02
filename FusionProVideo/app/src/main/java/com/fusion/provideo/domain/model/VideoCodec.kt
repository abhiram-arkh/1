package com.fusion.provideo.domain.model

/**
 * Video codec options using MediaCodec hardware encoder
 */
enum class VideoCodec(val mimeType: String, val displayName: String) {
    H264("video/avc", "H.264"),
    HEVC("video/hevc", "HEVC");
    
    companion object {
        fun fromDisplayName(name: String): VideoCodec {
            return entries.find { it.displayName == name } ?: H264
        }
    }
}
