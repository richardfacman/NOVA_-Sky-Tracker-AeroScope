package com.example.skytracker.astronomy.terrain

import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import kotlin.math.atan
import kotlin.math.max

data class HorizonProfile(
    val elevationAnglesDeg: FloatArray = FloatArray(360) { 0f }, // Azimuth 0..359°
    val sourceNote: String = "Standard geometric flat horizon (0° dip)"
) {
    fun getElevationAngleAtAzimuth(azimuthDeg: Double): Float {
        val index = (((azimuthDeg % 360.0) + 360.0) % 360.0).toInt().coerceIn(0, 359)
        return elevationAnglesDeg[index]
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is HorizonProfile) return false
        return elevationAnglesDeg.contentEquals(other.elevationAnglesDeg) && sourceNote == other.sourceNote
    }

    override fun hashCode(): Int {
        var result = elevationAnglesDeg.contentHashCode()
        result = 31 * result + sourceNote.hashCode()
        return result
    }
}

object HorizonEngine {

    const val EARTH_RADIUS_M = 6371000.0
    const val REFRACTION_K = 0.14

    /**
     * Calculates apparent elevation angle for a terrain point at distance d (meters) and height H (meters).
     */
    fun calculateApparentElevationAngle(
        observerElevationM: Double,
        distanceM: Double,
        terrainHeightM: Double
    ): Double {
        if (distanceM <= 0.0) return 0.0
        val dropM = (1.0 - REFRACTION_K) * (distanceM * distanceM) / (2.0 * EARTH_RADIUS_M)
        val deltaH = terrainHeightM - observerElevationM - dropM
        return Math.toDegrees(atan(deltaH / distanceM))
    }

    /**
     * Merges a DEM terrain profile and a user-traced skyline profile by element-wise maximum.
     */
    fun mergeHorizonProfiles(dem: HorizonProfile, userTrace: HorizonProfile): HorizonProfile {
        val merged = FloatArray(360)
        for (i in 0 until 360) {
            merged[i] = max(dem.elevationAnglesDeg[i], userTrace.elevationAnglesDeg[i])
        }
        return HorizonProfile(
            elevationAnglesDeg = merged,
            sourceNote = "Merged SRTM DEM and User-Traced Skyline Profile"
        )
    }

    /**
     * Checks if a celestial object is occluded by the local horizon skyline.
     */
    fun isObjectOccluded(
        altitudeDeg: Double,
        azimuthDeg: Double,
        profile: HorizonProfile
    ): Boolean {
        val horizonAlt = profile.getElevationAngleAtAzimuth(azimuthDeg)
        return altitudeDeg < horizonAlt
    }

    /**
     * Solves the exact time when a celestial target clears the local horizon skyline profile.
     */
    fun solveSkylineClearanceTime(
        observer: Observer,
        startJd: JulianDate,
        targetEq: Equatorial,
        profile: HorizonProfile,
        maxHoursAhead: Int = 12
    ): Long? {
        val stepMs = 5 * 60 * 1000L // 5-minute sampling steps
        val startMillis = startJd.toEpochMillis()

        var currentMs = startMillis
        val endMs = startMillis + (maxHoursAhead * 3600 * 1000L)

        var previousWasOccluded = true

        while (currentMs <= endMs) {
            val jd = JulianDate.fromEpochMillis(currentMs)
            val horiz = AstroEngine.equatorialToHorizontal(targetEq, observer, jd, withRefraction = true)
            val isOccluded = isObjectOccluded(horiz.altitudeDeg, horiz.azimuthDeg, profile)

            if (previousWasOccluded && !isOccluded) {
                return currentMs // Clearance time found!
            }

            previousWasOccluded = isOccluded
            currentMs += stepMs
        }

        return null // Does not clear skyline in search window
    }
}
