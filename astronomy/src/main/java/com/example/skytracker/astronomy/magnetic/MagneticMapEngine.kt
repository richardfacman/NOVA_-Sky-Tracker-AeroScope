package com.example.skytracker.astronomy.magnetic

import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import kotlin.math.abs
import kotlin.math.sqrt

data class MagneticAnomalyMeasurement(
    val measuredMagnitudeMicroTesla: Float,
    val expectedMagnitudeMicroTesla: Float = 45.0f, // WMM Earth reference
    val anomalyDeltaMicroTesla: Float,
    val isAnomalyDetected: Boolean,
    val sensorConfidence: ConfidenceLevel,
    val coarseGeohash: String
)

object MagneticMapEngine {

    const val ANOMALY_THRESHOLD_UT = 15.0f // Anomaly if delta > 15 uT

    fun analyzeMagneticAnomaly(
        bx: Float,
        by: Float,
        bz: Float,
        expectedFielduT: Float = 45.0f,
        sensorConfidence: ConfidenceLevel,
        coarseGeohash: String
    ): MagneticAnomalyMeasurement {
        val measured = sqrt((bx * bx + by * by + bz * bz).toDouble()).toFloat()
        val delta = abs(measured - expectedFielduT)
        val isAnomaly = delta > ANOMALY_THRESHOLD_UT

        return MagneticAnomalyMeasurement(
            measuredMagnitudeMicroTesla = measured,
            expectedMagnitudeMicroTesla = expectedFielduT,
            anomalyDeltaMicroTesla = delta,
            isAnomalyDetected = isAnomaly,
            sensorConfidence = sensorConfidence,
            coarseGeohash = coarseGeohash
        )
    }

    /**
     * Consent Gating Guard: Ensures telemetry uploads ONLY when user has granted explicit opt-in consent.
     */
    fun canUploadTelemetry(isUserOptInConsentGranted: Boolean): Boolean {
        return isUserOptInConsentGranted
    }
}
