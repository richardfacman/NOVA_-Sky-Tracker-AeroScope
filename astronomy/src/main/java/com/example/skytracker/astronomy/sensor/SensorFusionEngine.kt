package com.example.skytracker.astronomy.sensor

enum class ConfidenceLevel(val symbol: String, val label: String) {
    HIGH("✓", "CONFIDENCE: HIGH"),
    MEDIUM("⚠", "CONFIDENCE: MEDIUM"),
    LOW("✕", "CONFIDENCE: LOW")
}

data class OrientationData(
    val magneticHeadingDeg: Float,
    val trueHeadingDeg: Float,
    val pitchDeg: Float,
    val rollDeg: Float,
    val headingUncertaintyDeg: Float,
    val confidenceLevel: ConfidenceLevel,
    val magneticAccuracy: Int
)

data class CalibrationState(
    val accuracy: Int,
    val isCalibrated: Boolean,
    val instruction: String
)

object SensorFusionEngine {

    /**
     * Low-Pass Filter exponential smoothing: alpha * new + (1 - alpha) * old.
     */
    fun applyLowPassFilter(current: FloatArray, previous: FloatArray, alpha: Float = 0.15f): FloatArray {
        val result = FloatArray(current.size)
        for (i in current.indices) {
            result[i] = previous[i] + alpha * (current[i] - previous[i])
        }
        return result
    }

    /**
     * Evaluates magnetic heading uncertainty based on hardware magnetometer accuracy.
     */
    fun getHeadingUncertaintyDeg(accuracy: Int): Float = when (accuracy) {
        3 -> 1.5f
        2 -> 5.0f
        1 -> 15.0f
        else -> 45.0f
    }

    /**
     * Evaluates orientation confidence level.
     */
    fun evaluateConfidenceLevel(accuracy: Int, locationAgeMs: Long): ConfidenceLevel {
        return when {
            accuracy == 0 || locationAgeMs > 120000L -> ConfidenceLevel.LOW
            accuracy == 1 || locationAgeMs > 60000L -> ConfidenceLevel.MEDIUM
            else -> ConfidenceLevel.HIGH
        }
    }

    /**
     * Evaluates figure-8 calibration state.
     */
    fun evaluateCalibrationState(accuracy: Int): CalibrationState {
        return when (accuracy) {
            3 -> CalibrationState(3, true, "Magnetometer fully calibrated (Accuracy 3)")
            2 -> CalibrationState(2, true, "Magnetometer calibrated (Accuracy 2)")
            1 -> CalibrationState(1, false, "Compass confidence low — move phone in Figure-8 pattern")
            else -> CalibrationState(0, false, "Compass UNCALIBRATED — move phone in Figure-8 pattern to calibrate")
        }
    }
}
