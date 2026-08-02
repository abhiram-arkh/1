package com.fusion.provideo.domain.model

/**
 * Frame rate options for video recording
 */
data class FrameRate(val fps: Int) {
    companion object {
        val FPS_24 = FrameRate(24)
        val FPS_25 = FrameRate(25)
        val FPS_30 = FrameRate(30)
        val FPS_50 = FrameRate(50)
        val FPS_60 = FrameRate(60)
        
        val ALL = listOf(FPS_24, FPS_25, FPS_30, FPS_50, FPS_60)
    }
    
    override fun toString(): String = "$fps fps"
}
