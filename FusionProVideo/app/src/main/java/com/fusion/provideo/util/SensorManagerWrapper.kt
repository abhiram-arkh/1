package com.fusion.provideo.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Provides device orientation and level indicator data using gyroscope and accelerometer
 */
@Singleton
class SensorManagerWrapper @Inject constructor(
    @ApplicationContext private val context: Context
) : SensorEventListener {
    
    private val sensorManager: SensorManager = 
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    
    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null
    private var magnetometer: Sensor? = null
    
    private val accelValues = FloatArray(3)
    private val gyroValues = FloatArray(3)
    private val magnetValues = FloatArray(3)
    
    var pitch: Float = 0f
        private set
    var roll: Float = 0f
        private set
    var yaw: Float = 0f
        private set
    
    var rotationMatrix: FloatArray = FloatArray(9)
        private set
    
    var onOrientationChanged: ((Float, Float, Float) -> Unit)? = null
    
    init {
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }
    
    fun start() {
        sensorManager.registerListener(
            this,
            accelerometer,
            SensorManager.SENSOR_DELAY_UI
        )
        sensorManager.registerListener(
            this,
            gyroscope,
            SensorManager.SENSOR_DELAY_GAME
        )
        sensorManager.registerListener(
            this,
            magnetometer,
            SensorManager.SENSOR_DELAY_UI
        )
    }
    
    fun stop() {
        sensorManager.unregisterListener(this)
    }
    
    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, accelValues, 0, 3)
                updateOrientation()
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, magnetValues, 0, 3)
                updateOrientation()
            }
            Sensor.TYPE_GYROSCOPE -> {
                System.arraycopy(event.values, 0, gyroValues, 0, 3)
            }
        }
    }
    
    private fun updateOrientation() {
        val R = FloatArray(9)
        val I = FloatArray(9)
        
        if (SensorManager.getRotationMatrix(R, I, accelValues, magnetValues)) {
            rotationMatrix = R.clone()
            
            val orientation = FloatArray(3)
            SensorManager.getOrientation(R, orientation)
            
            yaw = Math.toDegrees(orientation[0].toDouble()).toFloat()
            pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
            roll = Math.toDegrees(orientation[2].toDouble()).toFloat()
            
            onOrientationChanged?.invoke(pitch, roll, yaw)
        } else {
            // Fallback to accelerometer-only for pitch and roll
            val x = accelValues[0]
            val y = accelValues[1]
            val z = accelValues[2]
            
            pitch = (Math.toDegrees(atan2(-x, sqrt(y * y + z * z))) ).toFloat()
            roll = (Math.toDegrees(atan2(y, z))).toFloat().coerceIn(-180f, 180f)
            
            onOrientationChanged?.invoke(pitch, roll, yaw)
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    
    fun getGyroData(): FloatArray = gyroValues.clone()
}
