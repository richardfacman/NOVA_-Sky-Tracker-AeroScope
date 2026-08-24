package com.example.skytracker

import kotlin.math.abs

/**
 * Detects sensor anomalies and inconsistent data states.
 */
object DataIntegrityEngine {

    private var lastLat = 0.0
    private var lastLon = 0.0
    private var lastHeading = 0f

    fun checkIntegrity(state: SkyState): Pair<Boolean, AnomalyType> {
        // Detect GPS Jumps (Sudden teleportation without speed)
        if (lastLat != 0.0 && (abs(state.latitude - lastLat) > 0.01 || abs(state.longitude - lastLon) > 0.01)) {
            return true to AnomalyType.DATA_ERROR
        }

        // Detect Magnetic Anomalies (Sudden compass flip without rotation)
        if (abs(state.trueHeading - lastHeading) > 45f && state.sensorConfidence > 50) {
            // This is a placeholder for more complex gyro-based verification
        }

        lastLat = state.latitude
        lastLon = state.longitude
        lastHeading = state.trueHeading

        return false to AnomalyType.NORMAL
    }

    fun generateSkyFingerprint(state: SkyState): String {
        val hash = (state.latitude.hashCode() xor state.longitude.hashCode() xor state.timestamp.toInt())
        return Integer.toHexString(hash).uppercase().take(8).chunked(2).joinToString("-")
    }
}
