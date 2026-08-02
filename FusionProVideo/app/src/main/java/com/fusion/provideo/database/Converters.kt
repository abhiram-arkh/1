package com.fusion.provideo.database

import androidx.room.TypeConverter
import com.fusion.provideo.domain.model.EISMode
import com.fusion.provideo.domain.model.VideoCodec
import com.fusion.provideo.domain.model.VideoResolution

/**
 * Type converters for Room database enum persistence
 */
class Converters {
    
    @TypeConverter
    fun fromVideoResolution(value: VideoResolution): String {
        return value.name
    }
    
    @TypeConverter
    fun toVideoResolution(value: String): VideoResolution {
        return VideoResolution.valueOf(value)
    }
    
    @TypeConverter
    fun fromVideoCodec(value: VideoCodec): String {
        return value.name
    }
    
    @TypeConverter
    fun toVideoCodec(value: String): VideoCodec {
        return VideoCodec.valueOf(value)
    }
    
    @TypeConverter
    fun fromEISMode(value: EISMode): String {
        return value.name
    }
    
    @TypeConverter
    fun toEISMode(value: String): EISMode {
        return EISMode.valueOf(value)
    }
}
