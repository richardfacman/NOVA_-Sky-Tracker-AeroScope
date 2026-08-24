package com.example.skytracker

/**
 * Calculates measurement uncertainty and system confidence scores.
 */
object ConfidenceEngine {

    fun calculateSystemConfidence(
        gpsAccuracy: Float,
        gpsStatus: GpsStatus,
        magAccuracy: Int,
        locationAgeMs: Long
    ): Int {
        var score = 100

        // GPS Component
        if (gpsStatus == GpsStatus.SEARCHING || gpsStatus == GpsStatus.LOST) {
            score -= 40
        } else if (gpsAccuracy > 50) {
            score -= 20
        }

        // Freshness Component
        if (locationAgeMs > 60000) score -= 15 // 1 minute stale

        // Sensor Component
        when (magAccuracy) {
            0 -> score -= 50 // Unreliable
            1 -> score -= 30 // Low
            2 -> score -= 10 // Medium
        }

        return score.coerceIn(0, 100)
    }

    fun getHeadingUncertainty(magAccuracy: Int): Float = when (magAccuracy) {
        3 -> 1.5f
        2 -> 5.0f
        1 -> 15.0f
        else -> 45.0f
    }
}
