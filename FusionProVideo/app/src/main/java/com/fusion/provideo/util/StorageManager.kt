package com.fusion.provideo.util

import android.content.Context
import android.os.Environment
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages video file storage in DCIM/FusionProVideo
 */
@Singleton
class StorageManager @Inject constructor(
    private val context: Context
) {
    private val baseDir: File by lazy {
        val dcimDir = context.getExternalFilesDir(Environment.DIRECTORY_DCIM)
        File(dcimDir, "FusionProVideo").apply { mkdirs() }
    }
    
    fun getOutputDirectory(): File = baseDir
    
    fun generateFileName(prefix: String = "VID"): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return "${prefix}_${timestamp}.mp4"
    }
    
    fun createOutputFile(): File {
        return File(baseDir, generateFileName())
    }
    
    fun getAvailableSpaceBytes(): Long {
        return try {
            val stat = android.os.StatFs(baseDir.path)
            stat.availableBytes
        } catch (e: Exception) {
            0L
        }
    }
    
    fun getAvailableRecordingTimeSeconds(bitrateMbps: Int): Long {
        if (bitrateMbps <= 0) return 0L
        val availableBytes = getAvailableSpaceBytes()
        // Reserve 10% for safety
        val usableBytes = (availableBytes * 0.9).toLong()
        // Bitrate is in Mbps, convert to bytes per second
        val bytesPerSecond = (bitrateMbps * 1_000_000) / 8
        return if (bytesPerSecond > 0) usableBytes / bytesPerSecond else 0L
    }
    
    fun getTotalSpaceBytes(): Long {
        return try {
            val stat = android.os.StatFs(baseDir.path)
            stat.totalBytes
        } catch (e: Exception) {
            0L
        }
    }
}
