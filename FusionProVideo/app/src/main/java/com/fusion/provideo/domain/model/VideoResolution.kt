package com.fusion.provideo.domain.model

/**
 * Video resolution presets optimized for POCO X5 Pro (Sony IMX766)
 */
enum class VideoResolution(
    val displayName: String,
    val width: Int,
    val height: Int
) {
    RES_720P("720p", 1280, 720),
    RES_1080P("1080p", 1920, 1080),
    RES_4K("4K", 3840, 2160);
    
    val aspectRatio: Float get() = width.toFloat() / height.toFloat()
    
    companion object {
        val ALL = listOf(RES_720P, RES_1080P, RES_4K)
        
        fun fromDisplayName(name: String): VideoResolution {
            return entries.find { it.displayName == name } ?: RES_1080P
        }
    }
}
