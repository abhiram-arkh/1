package com.fusion.provideo.domain.model

/**
 * Camera lens selection for multi-camera devices
 */
enum class CameraLens(val id: Int, val displayName: String) {
    WIDE(0, "Wide"),
    ULTRA_WIDE(1, "Ultra Wide"),
    TELEPHOTO(2, "Telephoto");
    
    companion object {
        fun fromId(id: Int): CameraLens {
            return entries.find { it.id == id } ?: WIDE
        }
    }
}
