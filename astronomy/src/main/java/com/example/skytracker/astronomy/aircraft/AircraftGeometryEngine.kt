package com.example.skytracker.astronomy.aircraft

import com.example.skytracker.astronomy.core.Observer
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class AircraftCalculatedGeometry(
    val aircraftId: String,
    val callsign: String,
    val latitudeDeg: Double,
    val longitudeDeg: Double,
    val altitudeFt: Int,
    val azimuthDeg: Double,
    val elevationDeg: Double,
    val slantDistanceKm: Double,
    val etaOverheadSeconds: Int,
    val isEstimated: Boolean,
    val isStale: Boolean,
    val sourceLabel: String
)

object AircraftGeometryEngine {

    const val EARTH_RADIUS_KM = 6371.0
    const val FT_TO_KM = 0.0003048
    const val KT_TO_KM_PER_SEC = 0.000514444
    const val STALE_THRESHOLD_SEC = 300L // 5 minutes
    const val MAX_DEAD_RECKON_SEC = 60L  // 60 seconds

    /**
     * Converts aircraft location and altitude to observer-relative Azimuth, Elevation, and Slant Distance.
     */
    fun calculateGeometry(
        observer: Observer,
        aircraftLat: Double,
        aircraftLon: Double,
        altitudeFt: Int
    ): Pair<Double, Double> { // Pair(Azimuth, Elevation)
        val lat1Rad = Math.toRadians(observer.latitudeDeg)
        val lat2Rad = Math.toRadians(aircraftLat)
        val dLatRad = Math.toRadians(aircraftLat - observer.latitudeDeg)
        val dLonRad = Math.toRadians(aircraftLon - observer.longitudeDeg)

        // Great circle distance d (radians)
        val a = sin(dLatRad / 2.0).pow(2) + cos(lat1Rad) * cos(lat2Rad) * sin(dLonRad / 2.0).pow(2)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        val groundDistanceKm = EARTH_RADIUS_KM * c

        // Azimuth
        val y = sin(dLonRad) * cos(lat2Rad)
        val x = cos(lat1Rad) * sin(lat2Rad) - sin(lat1Rad) * cos(lat2Rad) * cos(dLonRad)
        val azimuthDeg = (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0

        // Elevation angle taking Earth curvature into account
        val altKm = altitudeFt * FT_TO_KM
        val obsAltKm = observer.elevationMeters / 1000.0

        val deltaH = altKm - obsAltKm - (groundDistanceKm * groundDistanceKm) / (2.0 * EARTH_RADIUS_KM)
        val elevationDeg = if (groundDistanceKm <= 0.001) {
            90.0 // Directly overhead!
        } else {
            Math.toDegrees(atan(deltaH / groundDistanceKm))
        }

        return Pair(azimuthDeg, elevationDeg)
    }

    /**
     * Dead-reckons aircraft position forward for up to 60 seconds.
     */
    fun deadReckonPosition(
        lat: Double,
        lon: Double,
        headingDeg: Float,
        speedKt: Int,
        elapsedSeconds: Long
    ): Pair<Double, Double> {
        val clampSec = elapsedSeconds.coerceIn(0L, MAX_DEAD_RECKON_SEC)
        if (clampSec == 0L || speedKt <= 0) return Pair(lat, lon)

        val distanceKm = (speedKt * KT_TO_KM_PER_SEC) * clampSec
        val headingRad = Math.toRadians(headingDeg.toDouble())

        val dLat = (distanceKm * cos(headingRad)) / 111.0
        val dLon = (distanceKm * sin(headingRad)) / (111.0 * cos(Math.toRadians(lat)))

        return Pair(lat + dLat, lon + dLon)
    }

    /**
     * Calculates full aircraft geometry with dead-reckoning and staleness checks.
     */
    fun processAircraft(
        observer: Observer,
        id: String,
        callsign: String,
        lat: Double,
        lon: Double,
        altitudeFt: Int,
        speedKt: Int,
        headingDeg: Float,
        sourceTimestampMs: Long,
        nowMs: Long,
        isSimulated: Boolean
    ): AircraftCalculatedGeometry? {
        val ageSec = (nowMs - sourceTimestampMs) / 1000L
        if (ageSec > STALE_THRESHOLD_SEC) {
            return null // Discard stale data older than 5 minutes
        }

        val isEstimated = ageSec in 1L..MAX_DEAD_RECKON_SEC
        val (reckonLat, reckonLon) = deadReckonPosition(lat, lon, headingDeg, speedKt, ageSec)

        val (az, el) = calculateGeometry(observer, reckonLat, reckonLon, altitudeFt)

        val dLat = Math.toRadians(reckonLat - observer.latitudeDeg)
        val dLon = Math.toRadians(reckonLon - observer.longitudeDeg)
        val groundDistKm = EARTH_RADIUS_KM * (2.0 * atan2(sqrt(sin(dLat / 2.0).pow(2) + cos(Math.toRadians(observer.latitudeDeg)) * cos(Math.toRadians(reckonLat)) * sin(dLon / 2.0).pow(2)), sqrt(1.0 - (sin(dLat / 2.0).pow(2) + cos(Math.toRadians(observer.latitudeDeg)) * cos(Math.toRadians(reckonLat)) * sin(dLon / 2.0).pow(2)))))
        val altKm = altitudeFt * FT_TO_KM
        val slantDistanceKm = sqrt(groundDistKm * groundDistKm + altKm * altKm)

        val speedKmSec = max(1, speedKt) * KT_TO_KM_PER_SEC
        val etaSec = (slantDistanceKm / speedKmSec).toInt()

        return AircraftCalculatedGeometry(
            aircraftId = id,
            callsign = callsign,
            latitudeDeg = reckonLat,
            longitudeDeg = reckonLon,
            altitudeFt = altitudeFt,
            azimuthDeg = az,
            elevationDeg = el,
            slantDistanceKm = slantDistanceKm,
            etaOverheadSeconds = etaSec,
            isEstimated = isEstimated,
            isStale = false,
            sourceLabel = if (isSimulated) "SIMULATED" else "LIVE"
        )
    }
}
