package com.example.skytracker.astronomy.sensor

import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object OrientationMath {

    const val ALPHA_ORIENTATION = 0.15f
    const val ALPHA_MAGNETIC = 0.10f
    const val ALPHA_ACCEL = 0.10f

    /**
     * Circular exponential smoothing for 0/360 degree wrap-around angles.
     */
    fun smoothAngleDeg(newAngleDeg: Float, oldAngleDeg: Float, alpha: Float = ALPHA_ORIENTATION): Float {
        var diff = (newAngleDeg - oldAngleDeg + 540f) % 360f - 180f
        return (oldAngleDeg + alpha * diff + 360f) % 360f
    }

    /**
     * Exponential low-pass filter for 3D vector components.
     */
    fun applyLowPassFilter(current: FloatArray, previous: FloatArray, alpha: Float = ALPHA_ORIENTATION): FloatArray {
        val result = FloatArray(current.size)
        for (i in current.indices) {
            result[i] = previous[i] + alpha * (current[i] - previous[i])
        }
        return result
    }

    /**
     * Computes 3D angular rate in degrees per second from gyroscope readings (rad/s).
     */
    fun computeGyroRateDegPerSec(gyroRadPerSec: FloatArray): Float {
        val gx = gyroRadPerSec.getOrElse(0) { 0f }
        val gy = gyroRadPerSec.getOrElse(1) { 0f }
        val gz = gyroRadPerSec.getOrElse(2) { 0f }
        val magRadPerSec = sqrt((gx * gx + gy * gy + gz * gz).toDouble()).toFloat()
        return Math.toDegrees(magRadPerSec.toDouble()).toFloat()
    }

    /**
     * Computes magnetic field magnitude in microteslas (uT) from raw magnetometer readings (uT).
     */
    fun computeMagneticFieldMagnitudeuT(magFieldMicroTesla: FloatArray): Float {
        val mx = magFieldMicroTesla.getOrElse(0) { 0f }
        val my = magFieldMicroTesla.getOrElse(1) { 0f }
        val mz = magFieldMicroTesla.getOrElse(2) { 0f }
        return sqrt((mx * mx + my * my + mz * mz).toDouble()).toFloat()
    }

    /**
     * Calculates geomagnetic anomaly delta |measured - expected| in uT.
     */
    fun calculateMagneticAnomalyuT(measuredMagnitudeuT: Float, expectedMagnitudeuT: Float): Float {
        return Math.abs(measuredMagnitudeuT - expectedMagnitudeuT)
    }

    /**
     * Converts a 3x3 rotation matrix (row-major 9 elements) into orientation Euler angles (Heading, Pitch, Roll in degrees).
     */
    fun rotationMatrixToEulerAnglesDeg(r: FloatArray): Triple<Float, Float, Float> {
        if (r.size < 9) return Triple(0f, 0f, 0f)

        // R = [ r0 r1 r2 ; r3 r4 r5 ; r6 r7 r8 ]
        val r0 = r[0].toDouble()
        val r1 = r[1].toDouble()
        val r2 = r[2].toDouble()
        val r4 = r[4].toDouble()
        val r7 = r[7].toDouble()
        val r8 = r[8].toDouble()

        val azimuthRad = atan2(r1, r4)
        val pitchRad = asin((-r7).coerceIn(-1.0, 1.0))
        val rollRad = atan2(r6ToDouble(r, 6), r8)

        val headingDeg = (Math.toDegrees(azimuthRad) + 360.0) % 360.0
        val pitchDeg = Math.toDegrees(pitchRad)
        val rollDeg = Math.toDegrees(rollRad)

        return Triple(headingDeg.toFloat(), pitchDeg.toFloat(), rollDeg.toFloat())
    }

    private fun r6ToDouble(r: FloatArray, idx: Int): Double = r.getOrElse(idx) { 0f }.toDouble()

    /**
     * Pure Kotlin 3x3 rotation matrix remapping for phone orientation modes (upright AR, lying flat, landscape).
     */
    fun remapCoordinateSystemMatrix(
        inR: FloatArray,
        X: Int, // e.g. AXIS_X = 1
        Y: Int  // e.g. AXIS_Z = 3 or AXIS_Y = 2
    ): FloatArray {
        if (inR.size < 9) return inR
        val outR = FloatArray(9)

        // Standard Android SensorManager remap matrix coordinate transformation math
        val length = 3
        for (i in 0 until length) {
            val offset = i * length
            for (j in 0 until length) {
                if (X == 1 && Y == 3) {
                    // Upright Portrait Camera AR Mode: X -> X, Z -> Y, -Y -> Z
                    outR[offset + j] = when (j) {
                        0 -> inR[offset + 0]
                        1 -> inR[offset + 2]
                        else -> -inR[offset + 1]
                    }
                } else if (X == 2 && Y == 1) {
                    // Landscape Mode: Y -> X, -X -> Y, Z -> Z
                    outR[offset + j] = when (j) {
                        0 -> inR[offset + 1]
                        1 -> -inR[offset + 0]
                        else -> inR[offset + 2]
                    }
                } else {
                    // Default Flat Mode
                    outR[offset + j] = inR[offset + j]
                }
            }
        }
        return outR
    }
}
