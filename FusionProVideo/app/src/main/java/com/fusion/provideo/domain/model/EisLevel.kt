package com.fusion.provideo.domain.model

/**
 * Electronic Image Stabilization levels
 */
enum class EisLevel(val displayName: String, val strength: Float) {
    OFF("OFF", 0f),
    STANDARD("Standard", 0.5f),
    STRONG("Strong", 0.75f),
    ULTRA("Ultra", 1.0f);
    
    companion object {
        fun fromDisplayName(name: String): EisLevel {
            return entries.find { it.displayName == name } ?: STANDARD
        }
    }
}
