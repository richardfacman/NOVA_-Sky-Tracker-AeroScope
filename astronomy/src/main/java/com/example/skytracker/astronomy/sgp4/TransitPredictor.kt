package com.example.skytracker.astronomy.sgp4

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.provider.SatelliteData
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin

data class TransitEvent(
    val satelliteName: String,
    val targetBody: String, // "SUN" or "MOON"
    val transitStartMillis: Long,
    val maxConjunctionMillis: Long,
    val transitEndMillis: Long,
    val angularSeparationArcmin: Double,
    val groundTrackOffsetKm: Double,
    val solarWarningText: String? = null
)

object TransitPredictor {

    /**
     * Predicts Solar / Lunar transits for satellite.
     */
    fun predictTransits(
        tle: SatelliteData,
        observer: Observer,
        startJd: JulianDate,
        hoursAhead: Int = 24
    ): List<TransitEvent> {
        val transits = mutableListOf<TransitEvent>()
        val startMs = startJd.toEpochMillis()
        val endMs = startMs + (hoursAhead * 3600 * 1000L)
        val stepMs = 5 * 1000L // 5-second fine sampling step

        var currentMs = startMs
        val sunRadiusArcmin = 16.0
        val moonRadiusArcmin = 15.5

        while (currentMs <= endMs) {
            val jd = JulianDate.fromEpochMillis(currentMs)
            val satPos = Sgp4Propagator.propagate(tle, jd, observer)

            if (satPos.horizontal.altitudeDeg > 5.0) {
                // Check Solar Transit
                val sunEq = AstroEngine.calculateSunPosition(jd)
                val sunH = AstroEngine.equatorialToHorizontal(sunEq, observer, jd)

                val sepSunDeg = calculateAngularSeparation(
                    satPos.horizontal.altitudeDeg, satPos.horizontal.azimuthDeg,
                    sunH.altitudeDeg, sunH.azimuthDeg
                )
                val sepSunArcmin = sepSunDeg * 60.0

                if (sepSunArcmin <= sunRadiusArcmin) {
                    transits.add(
                        TransitEvent(
                            satelliteName = tle.name,
                            targetBody = "SUN",
                            transitStartMillis = currentMs - 2000L,
                            maxConjunctionMillis = currentMs,
                            transitEndMillis = currentMs + 2000L,
                            angularSeparationArcmin = sepSunArcmin,
                            groundTrackOffsetKm = sepSunArcmin * 0.5,
                            solarWarningText = "⚠ SOLAR OBSERVATION SAFETY WARNING: Never view or point optical sensors at the Sun without certified solar filters."
                        )
                    )
                    currentMs += 60000L // Jump 1 minute after finding transit
                    continue
                }

                // Check Lunar Transit
                val moonEq = AstroEngine.calculateMoonPosition(jd, observer)
                val moonH = AstroEngine.equatorialToHorizontal(moonEq, observer, jd)

                val sepMoonDeg = calculateAngularSeparation(
                    satPos.horizontal.altitudeDeg, satPos.horizontal.azimuthDeg,
                    moonH.altitudeDeg, moonH.azimuthDeg
                )
                val sepMoonArcmin = sepMoonDeg * 60.0

                if (sepMoonArcmin <= moonRadiusArcmin) {
                    transits.add(
                        TransitEvent(
                            satelliteName = tle.name,
                            targetBody = "MOON",
                            transitStartMillis = currentMs - 2000L,
                            maxConjunctionMillis = currentMs,
                            transitEndMillis = currentMs + 2000L,
                            angularSeparationArcmin = sepMoonArcmin,
                            groundTrackOffsetKm = sepMoonArcmin * 0.5,
                            solarWarningText = null
                        )
                    )
                    currentMs += 60000L
                    continue
                }
            }

            currentMs += stepMs
        }

        return transits
    }

    private fun calculateAngularSeparation(alt1: Double, az1: Double, alt2: Double, az2: Double): Double {
        val alt1Rad = Math.toRadians(alt1)
        val alt2Rad = Math.toRadians(alt2)
        val dAzRad = Math.toRadians(az1 - az2)

        val cosSep = sin(alt1Rad) * sin(alt2Rad) + cos(alt1Rad) * cos(alt2Rad) * cos(dAzRad)
        return Math.toDegrees(acos(cosSep.coerceIn(-1.0, 1.0)))
    }
}
