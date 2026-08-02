package com.fusion.provideo.util

import android.content.Context
import android.os.BatteryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Monitors device temperature and battery status for thermal throttling detection
 */
@Singleton
class ThermalMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    var onThermalWarning: ((Float) -> Unit)? = null
    
    private var lastTemperature: Float = 0f
    
    fun getCurrentTemperature(): Float {
        return try {
            val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val temp = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_TEMPERATURE)
            // Temperature is in tenths of a degree Celsius
            lastTemperature = temp / 10f
            lastTemperature
        } catch (e: Exception) {
            lastTemperature
        }
    }
    
    fun checkThermalStatus(): ThermalStatus {
        val temp = getCurrentTemperature()
        
        return when {
            temp >= THERMAL_CRITICAL -> ThermalStatus.CRITICAL
            temp >= THERMAL_WARNING -> {
                onThermalWarning?.invoke(temp)
                ThermalStatus.WARNING
            }
            temp >= THERMAL_NORMAL -> ThermalStatus.NORMAL
            else -> ThermalStatus.COOL
        }
    }
    
    fun getBatteryLevel(): Int {
        return try {
            val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (e: Exception) {
            -1
        }
    }
    
    fun isCharging(): Boolean {
        return try {
            val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            batteryManager.isCharging
        } catch (e: Exception) {
            false
        }
    }
    
    enum class ThermalStatus {
        COOL,
        NORMAL,
        WARNING,
        CRITICAL
    }
    
    companion object {
        private const val THERMAL_CRITICAL = 45f
        private const val THERMAL_WARNING = 40f
        private const val THERMAL_NORMAL = 35f
    }
}
