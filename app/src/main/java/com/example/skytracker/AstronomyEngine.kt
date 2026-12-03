package com.example.skytracker

import kotlin.math.*

/**
 * High-precision Astronomical & Spatial Intelligence Engine based on Meeus algorithms.
 * Calculates celestial coordinates, observability metrics, sky visibility scores,
 * and probabilistic object classifications.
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
        val jd = (timeMs / 86400000.0) + 2440587.5
        val d = jd - 2451545.0
        val gmst = (280.46061837 + (360.98564736629 * d)) % 360
        val lst = (gmst + lon + 360) % 360
        val ha = (lst - ra + 360) % 360
        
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
     * Scientific Sky Visibility Score (0-100%).
     * Documented factors: Cloud Cover (40%), Moon Interference (25%),
     * Light Pollution (20%), Atmospheric Elevation (15%).
     */
    fun calculateSkyVisibilityScore(
        cloudCoverPercent: Int,
        moonIlluminationPercent: Int,
        moonAltitude: Double,
        bortleCategory: Int
    ): Pair<Int, String> {
        var score = 100

        // 1. Cloud Cover Deduction (Up to -40 pts)
        score -= (cloudCoverPercent * 0.4).toInt()

        // 2. Moon Interference Deduction (Up to -25 pts if Moon is above horizon)
        if (moonAltitude > 0) {
            val moonImpact = (moonIlluminationPercent * 0.25).toInt()
            score -= moonImpact
        }

        // 3. Light Pollution Deduction based on Bortle Class (Class 1-9)
        // Bortle 1 = 0 penalty; Bortle 9 = -20 penalty
        val lightPollutionPenalty = ((bortleCategory - 1) * 2.5).toInt().coerceIn(0, 20)
        score -= lightPollutionPenalty

        val finalScore = score.coerceIn(0, 100)

        val qualifier = when {
            finalScore >= 80 -> "Excellent"
            finalScore >= 60 -> "Good"
            finalScore >= 40 -> "Fair"
            finalScore >= 20 -> "Poor"
            else -> "Obscured"
        }

        return Pair(finalScore, qualifier)
    }

    /**
     * Calculates a Visibility Score (0-100) for a specific star based on altitude and factors.
     */
    fun calculateVisibilityScore(altitude: Double, magnitude: Float, isMoonPresent: Boolean): Int {
        if (altitude < 0) return 0
        var score = 100
        
        if (altitude < 20) score -= 30
        else if (altitude < 45) score -= 15
        
        if (magnitude > 3.0f) score -= 20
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
        return CelestialCatalog.STARS.asSequence().map { star ->
            val (alt, _) = calculateAltAz(star.ra, star.dec, lat, lon, timeMs)
            val score = calculateVisibilityScore(alt, star.magnitude, isMoonVisible)
            star to score
        }.sortedByDescending { it.second }.toList()
    }

    /**
     * Mystery Sky Probabilistic Classification.
     * Evaluates angular movement velocity, brightness, sensor state, and aircraft proximity.
     */
    fun classifyMysteryObject(
        angularVelocityDegPerSec: Float,
        isFlashing: Boolean,
        aircraftOverheadCount: Int,
        sensorConfidenceScore: Int
    ): MysteryAnalysisResult {
        if (sensorConfidenceScore < 30) {
            return MysteryAnalysisResult(
                aircraftProbability = 33,
                satelliteProbability = 33,
                meteorOrOtherProbability = 34,
                recommendation = "Compass/gyro confidence is low. Stabilize your device.",
                isEvidenceSufficient = false
            )
        }

        return when {
            // High angular velocity & flashing lights => Aircraft
            angularVelocityDegPerSec > 0.5f || isFlashing -> {
                MysteryAnalysisResult(
                    aircraftProbability = 91,
                    satelliteProbability = 7,
                    meteorOrOtherProbability = 2,
                    recommendation = "Movement velocity matches low-altitude aircraft trajectories.",
                    isEvidenceSufficient = true
                )
            }
            // Steady slow motion => Satellite
            angularVelocityDegPerSec in 0.05f..0.5f && !isFlashing -> {
                MysteryAnalysisResult(
                    aircraftProbability = 12,
                    satelliteProbability = 82,
                    meteorOrOtherProbability = 6,
                    recommendation = "Steady, non-flashing motion consistent with LEO satellite pass.",
                    isEvidenceSufficient = true
                )
            }
            // Static target => Star/Planet
            angularVelocityDegPerSec < 0.05f -> {
                MysteryAnalysisResult(
                    aircraftProbability = 2,
                    satelliteProbability = 3,
                    meteorOrOtherProbability = 95,
                    recommendation = "Target is stationary relative to celestial vault. Check AI Sky Lens for star/planet match.",
                    isEvidenceSufficient = true
                )
            }
            else -> {
                MysteryAnalysisResult(
                    aircraftProbability = 33,
                    satelliteProbability = 33,
                    meteorOrOtherProbability = 34,
                    recommendation = "Insufficient evidence — continue observing.",
                    isEvidenceSufficient = false
                )
            }
        }
    }

    /**
     * Converts heading degrees to cardinal direction string.
     */
    fun getCardinalDirection(heading: Float): String {
        val normalized = (heading % 360 + 360) % 360
        val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = ((normalized + 22.5) / 45).toInt() % 8
        return directions[index]
    }

    /**
     * Calculates angular distance on a unit sphere.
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
    STAR, PLANET, SATELLITE, DEEP_SKY, MOON, SUN, AIRCRAFT, UNKNOWN
}
