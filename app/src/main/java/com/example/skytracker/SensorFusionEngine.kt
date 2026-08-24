package com.example.skytracker

import android.hardware.GeomagneticField
import android.hardware.SensorManager

/**
 * Handles sensor data fusion and True North calculations.
 */
class SensorFusionEngine {

    private var accelerometerReading = FloatArray(3)
    private var magnetometerReading = FloatArray(3)
    private var rotationMatrix = FloatArray(9)
    private var orientationAngles = FloatArray(3)

    fun updateAccelerometer(values: FloatArray) {
        System.arraycopy(values, 0, accelerometerReading, 0, accelerometerReading.size)
    }

    fun updateMagnetometer(values: FloatArray) {
        System.arraycopy(values, 0, magnetometerReading, 0, magnetometerReading.size)
    }

    fun calculateState(lat: Double, lon: Double, alt: Double): OrientationState {
        SensorManager.getRotationMatrix(rotationMatrix, null, accelerometerReading, magnetometerReading)
        SensorManager.getOrientation(rotationMatrix, orientationAngles)

        val magneticHeading = Math.toDegrees(orientationAngles[0].toDouble()).toFloat().let {
            if (it < 0) it + 360f else it
        }

        // Calculate Declination for True North
        val geoField = GeomagneticField(lat.toFloat(), lon.toFloat(), alt.toFloat(), System.currentTimeMillis())
        val declination = geoField.declination
        val trueHeading = (magneticHeading + declination + 360f) % 360f

        return OrientationState(
            magneticHeading = magneticHeading,
            trueHeading = trueHeading,
            pitch = Math.toDegrees(orientationAngles[1].toDouble()).toFloat(),
            roll = Math.toDegrees(orientationAngles[2].toDouble()).toFloat(),
            declination = declination
        )
    }
}

data class OrientationState(
    val magneticHeading: Float,
    val trueHeading: Float,
    val pitch: Float,
    val roll: Float,
    val declination: Float
)
