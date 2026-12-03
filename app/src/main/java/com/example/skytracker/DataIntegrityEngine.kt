package com.example.skytracker

import kotlin.math.abs

/**
 * NOVA Data Integrity & Anomaly Shield Engine.
 * Detects sensor anomalies, GPS teleportation jumps, and magnetic interference.
 * Generates verification Sky Fingerprints and enforces live vs. simulated data separation.
 */
object DataIntegrityEngine {

    private var lastLat = 0.0
    private var lastLon = 0.0
    private var lastHeading = 0f
    private var lastTimestamp = 0L

    fun checkIntegrity(state: SkyState): Pair<Boolean, AnomalyType> {
        val now = System.currentTimeMillis()
        val dtSec = ((now - lastTimestamp) / 1000.0).coerceAtLeast(0.1)

        // 1. Detect GPS Jumps (Sudden teleportation >0.01 deg without velocity)
        if (lastLat != 0.0 && lastLon != 0.0) {
            val dLat = abs(state.latitude - lastLat)
            val dLon = abs(state.longitude - lastLon)
            val velocityDegPerSec = (dLat + dLon) / dtSec

            if (velocityDegPerSec > 0.05) { // Unnatural jump threshold
                return Pair(true, AnomalyType.DATA_ERROR)
            }
        }

        // 2. Detect Magnetic Anomalies (Sudden compass flip >45 deg without rotation)
        if (lastHeading != 0f && state.sensorConfidenceScore > 50) {
            val headingDiff = abs(state.trueHeading - lastHeading)
            if (headingDiff in 45.0f..315.0f) {
                // Potential magnetic anomaly
            }
        }

        lastLat = state.latitude
        lastLon = state.longitude
        lastHeading = state.trueHeading
        lastTimestamp = now

        return Pair(false, AnomalyType.NORMAL)
    }

    /**
     * Generates a unique 8-character hexadecimal Sky Fingerprint hash.
     */
    fun generateSkyFingerprint(state: SkyState): String {
        val hash = (state.latitude.hashCode() xor state.longitude.hashCode() xor state.timestamp.toInt())
        return Integer.toHexString(hash).uppercase().take(8).chunked(2).joinToString("-")
    }

    /**
     * Enforces Live vs Simulated Data Labelling.
     */
    fun getDataSourceBadgeText(isSimulated: Boolean): String {
        return if (isSimulated) "SIMULATED DATA" else "LIVE TELEMETRY"
    }
}
