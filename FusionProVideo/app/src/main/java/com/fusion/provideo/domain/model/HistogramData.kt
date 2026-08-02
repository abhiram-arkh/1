package com.fusion.provideo.domain.model

/**
 * Histogram data for exposure analysis
 */
data class HistogramData(
    val red: IntArray = IntArray(256),
    val green: IntArray = IntArray(256),
    val blue: IntArray = IntArray(256),
    val luma: IntArray = IntArray(256),
    val totalPixels: Int = 0
) {
    companion object {
        fun empty(): HistogramData = HistogramData()
    }
    
    fun getMaxValue(): Int {
        return maxOf(
            red.maxOrNull() ?: 0,
            green.maxOrNull() ?: 0,
            blue.maxOrNull() ?: 0,
            luma.maxOrNull() ?: 0
        )
    }
}
