package com.example.skytracker.astronomy.integrity

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class LocationFix(
    val lat: Double,
    val lon: Double,
    val timestampMillis: Long
)

data class IntegrityEvaluation(
    val isValid: Boolean,
    val isGpsJump: Boolean,
    val isStale: Boolean,
    val isClockSanityValid: Boolean,
    val isTrajectoryPossible: Boolean,
    val locationAgeSec: Long,
    val impliedSpeedMetersPerSec: Double,
    val reasons: List<String>
)

object DataIntegrityEngine {

    const val EARTH_RADIUS_METERS = 6371000.0
    const val MAX_POSSIBLE_SPEED_MPS = 300.0 // ~1080 km/h (Supersonic airliner limit)
    const val MIN_VALID_TIMESTAMP_MS = 1577836800000L // Jan 1, 2020 UTC
    const val MAX_VALID_TIMESTAMP_MS = 2051222400000L // Jan 1, 2035 UTC
    const val STALE_THRESHOLD_MS = 60000L // 60 seconds

    /**
     * Calculates Haversine distance in meters between two lat/lon points.
     */
    fun calculateHaversineDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)

        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
                sin(dLon / 2.0) * sin(dLon / 2.0) * cos(rLat1) * cos(rLat2)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))

        return EARTH_RADIUS_METERS * c
    }

    /**
     * Evaluates data integrity for location fixes and system clock timestamps.
     */
    fun evaluateIntegrity(
        currentFix: LocationFix,
        previousFix: LocationFix?,
        nowMillis: Long = System.currentTimeMillis()
    ): IntegrityEvaluation {
        val reasons = mutableListOf<String>()

        // 1. Device Clock Sanity Check
        val isClockValid = nowMillis in MIN_VALID_TIMESTAMP_MS..MAX_VALID_TIMESTAMP_MS
        if (!isClockValid) {
            reasons.add("Device clock timestamp out of valid bounds (2020-2035)")
        }

        // 2. Location Fix Age
        val locationAgeMs = nowMillis - currentFix.timestampMillis
        val locationAgeSec = Math.max(0L, locationAgeMs / 1000L)
        val isStale = locationAgeMs > STALE_THRESHOLD_MS
        if (isStale) {
            reasons.add("Location fix stale (Age: ${locationAgeSec}s > 60s threshold)")
        }

        // 3. GPS Jump & Implied Speed Check
        var isGpsJump = false
        var isTrajectoryPossible = true
        var impliedSpeedMps = 0.0

        if (previousFix != null && currentFix.timestampMillis > previousFix.timestampMillis) {
            val distMeters = calculateHaversineDistanceMeters(
                previousFix.lat, previousFix.lon,
                currentFix.lat, currentFix.lon
            )
            val dtSec = (currentFix.timestampMillis - previousFix.timestampMillis) / 1000.0
            if (dtSec > 0.001) {
                impliedSpeedMps = distMeters / dtSec
                if (impliedSpeedMps > MAX_POSSIBLE_SPEED_MPS && distMeters > 500.0) {
                    isGpsJump = true
                    isTrajectoryPossible = false
                    reasons.add("GPS jump anomaly detected (Implied speed: ${impliedSpeedMps.toInt()} m/s > 300 m/s)")
                }
            }
        }

        val isValid = isClockValid && !isGpsJump && !isStale

        return IntegrityEvaluation(
            isValid = isValid,
            isGpsJump = isGpsJump,
            isStale = isStale,
            isClockSanityValid = isClockValid,
            isTrajectoryPossible = isTrajectoryPossible,
            locationAgeSec = locationAgeSec,
            impliedSpeedMetersPerSec = impliedSpeedMps,
            reasons = reasons
        )
    }
}
