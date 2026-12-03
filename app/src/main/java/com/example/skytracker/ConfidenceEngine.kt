package com.example.skytracker

/**
 * NOVA Unified Sensor Confidence & System Integrity Engine.
 * Calculates measurement uncertainty and system confidence scores based on GPS,
 * magnetometer calibration state, signal freshness, and gyroscopic motion stability.
 */
object ConfidenceEngine {

    fun calculateSystemConfidence(
        gpsAccuracy: Float,
        gpsStatus: GpsStatus,
        magAccuracy: Int,
        locationAgeMs: Long,
        isMotionStable: Boolean = true
    ): Pair<Int, Pair<ConfidenceLevel, String>> {
        var score = 100
        val reasons = mutableListOf<String>()

        // 1. GPS Component Evaluation
        if (gpsStatus == GpsStatus.SEARCHING || gpsStatus == GpsStatus.LOST) {
            score -= 40
            reasons.add("GPS signal lost or searching")
        } else if (gpsAccuracy > 50) {
            score -= 20
            reasons.add("GPS accuracy degraded (>50m)")
        }

        // 2. Data Freshness Component Evaluation
        if (locationAgeMs > 60000) {
            score -= 15
            reasons.add("Location telemetry stale (>1 min)")
        }

        // 3. Magnetometer Calibration Evaluation
        when (magAccuracy) {
            0 -> {
                score -= 50
                reasons.add("Magnetometer uncalibrated (move device in figure-8)")
            }
            1 -> {
                score -= 30
                reasons.add("Compass confidence low")
            }
            2 -> {
                score -= 10
                reasons.add("Compass confidence medium")
            }
        }

        // 4. Motion Jitter Evaluation
        if (!isMotionStable) {
            score -= 15
            reasons.add("Excessive device motion jitter detected")
        }

        val finalScore = score.coerceIn(0, 100)
        val level = when {
            finalScore >= 75 -> ConfidenceLevel.HIGH
            finalScore >= 45 -> ConfidenceLevel.MEDIUM
            else -> ConfidenceLevel.LOW
        }

        val reasonSummary = if (reasons.isEmpty()) {
            "Sensors fully calibrated and stable"
        } else {
            reasons.joinToString("; ")
        }

        return Pair(finalScore, Pair(level, reasonSummary))
    }

    fun getHeadingUncertainty(magAccuracy: Int): Float = when (magAccuracy) {
        3 -> 1.5f
        2 -> 5.0f
        1 -> 15.0f
        else -> 45.0f
    }
}
