package com.example.skytracker

import kotlin.math.*

/**
 * High-precision Astronomical Engine based on Meeus algorithms.
 */
object AstronomyEngine {

    /**
     * Calculates the Horizontal Coordinates (Alt/Az) for a celestial object.
     */
    fun calculateAltAz(
        ra: Double, 
        dec: Double, 
        lat: Double, 
        lon: Double, 
        timeMs: Long = System.currentTimeMillis()
    ): Pair<Double, Double> {
        
        // 1. Julian Date
        val jd = (timeMs / 86400000.0) + 2440587.5
        
        // 2. Local Sidereal Time
        val d = jd - 2451545.0
        val gmst = (280.46061837 + 360.98564736629 * d) % 360
        val lst = (gmst + lon + 360) % 360
        
        // 3. Hour Angle
        val ha = (lst - ra + 360) % 360
        
        // 4. Transform to Alt/Az
        val haRad = Math.toRadians(ha)
        val decRad = Math.toRadians(dec)
        val latRad = Math.toRadians(lat)
        
        val sinAlt = sin(decRad) * sin(latRad) + cos(decRad) * cos(latRad) * cos(haRad)
        val alt = asin(sinAlt.coerceIn(-1.0, 1.0))
        
        val y = sin(haRad)
        val x = cos(haRad) * sin(latRad) - tan(decRad) * cos(latRad)
        val az = (atan2(y, x) + Math.PI) % (Math.PI * 2)
        
        return Pair(Math.toDegrees(alt), Math.toDegrees(az))
    }

    /**
     * Calculates visibility based on altitude and refraction.
     */
    fun isVisible(altitude: Double): Boolean = altitude > -0.833

    /**
     * Calculates a Visibility Score (0-100) based on altitude and astronomical factors.
     */
    fun calculateVisibilityScore(altitude: Double, magnitude: Float, isMoonPresent: Boolean): Int {
        if (altitude < 0) return 0
        
        var score = 100
        
        // Lower altitude = more atmospheric extinction
        if (altitude < 20) score -= 30
        else if (altitude < 45) score -= 15
        
        // Fainter objects are harder to see
        if (magnitude > 3.0f) score -= 20
        
        // Moon interference (simplified)
        if (isMoonPresent && magnitude > 1.0f) score -= 25
        
        return score.coerceIn(0, 100)
    }

    fun getVisibilityDescriptor(score: Int): String = when {
        score > 80 -> "Excellent"
        score > 50 -> "Good"
        score > 20 -> "Poor"
        else -> "Below Horizon"
    }

    /**
     * Ranks objects in the catalog by observability.
     */
    fun rankObjects(
        lat: Double, 
        lon: Double, 
        isMoonVisible: Boolean, 
        timeMs: Long = System.currentTimeMillis()
    ): List<Pair<CelestialObject, Int>> {
        return CelestialCatalog.STARS.map { star ->
            val (alt, _) = calculateAltAz(star.ra, star.dec, lat, lon, timeMs)
            val score = calculateVisibilityScore(alt, star.magnitude, isMoonVisible)
            star to score
        }.sortedByDescending { it.second }
    }

    /**
     * Converts a heading in degrees to a cardinal direction string.
     */
    fun getCardinalDirection(heading: Float): String {
        val normalized = (heading % 360 + 360) % 360
        val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = ((normalized + 22.5) / 45).toInt() % 8
        return directions[index]
    }

    /**
     * Calculates angular distance between two points on a sphere.
     */
    fun calculateAngularDistance(alt1: Double, az1: Double, alt2: Double, az2: Double): Double {
        val rAlt1 = Math.toRadians(alt1)
        val rAz1 = Math.toRadians(az1)
        val rAlt2 = Math.toRadians(alt2)
        val rAz2 = Math.toRadians(az2)

        return Math.toDegrees(
            acos(
                sin(rAlt1) * sin(rAlt2) +
                cos(rAlt1) * cos(rAlt2) * cos(rAz1 - rAz2)
            ).coerceIn(-1.0, 1.0)
        )
    }
}

data class CelestialObject(
    val id: String,
    val name: String,
    val ra: Double,    // J2000 Degrees
    val dec: Double,   // J2000 Degrees
    val magnitude: Float = 0f,
    val type: ObjectType = ObjectType.STAR
)

enum class ObjectType {
    STAR, PLANET, SATELLITE, DEEP_SKY, MOON, SUN
}
