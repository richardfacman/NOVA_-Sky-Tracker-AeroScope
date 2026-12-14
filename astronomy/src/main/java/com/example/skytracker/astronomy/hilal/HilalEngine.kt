package com.example.skytracker.astronomy.hilal

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.events.CelestialEvents
import com.example.skytracker.astronomy.evidence.EvidenceItem
import com.example.skytracker.astronomy.terrain.HorizonProfile
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos

data class HilalVisibilityResult(
    val observer: Observer,
    val sunsetMillis: Long,
    val moonsetMillis: Long,
    val moonAgeHoursAtSunset: Double,
    val lagTimeMinutes: Double,
    val arcOfVisionDeg: Double,      // ARCV
    val relativeAzimuthDeg: Double,  // DAZ
    val crescentWidthArcmin: Double, // W
    val yallopQValue: Double,
    val yallopCategory: String,      // Category A..F
    val odehVValue: Double,
    val odehCategory: String,        // Category A..C
    val evidenceList: List<EvidenceItem>,
    val disclaimerText: String = "THIS IS AN ASTRONOMICAL PREDICTION, NOT A RELIGIOUS RULING. LOCAL MOON-SIGHTING AUTHORITIES DECIDE OFFICIAL DECLARATIONS."
)

object HilalEngine {

    /**
     * Implements Yallop q-test (HMNAO Tech Note 69, 1998)
     */
    fun calculateYallopQ(arcvDeg: Double, crescentWidthArcmin: Double): Double {
        val w = crescentWidthArcmin
        val qDenominator = 10.0
        val poly = 11.8371 - (6.3226 * w) + (0.7319 * w * w) - (0.1018 * w * w * w)
        return (arcvDeg - poly) / qDenominator
    }

    fun getYallopCategory(q: Double): String = when {
        q > 0.216 -> "Category A (Easily visible to naked eye)"
        q > -0.014 -> "Category B (Visible under perfect conditions)"
        q > -0.160 -> "Category C (May require optical aid to find)"
        q > -0.232 -> "Category D (Visible with optical aid only)"
        q > -0.293 -> "Category E (Not visible with optical aid)"
        else -> "Category F (Below theoretical limit / Impossible)"
    }

    /**
     * Implements Odeh Criterion (Experimental Astronomy 16, 2004)
     */
    fun calculateOdehV(arcvDeg: Double, dazDeg: Double): Double {
        val daz = dazDeg
        val poly = -0.1018 * daz * daz + 0.017 * daz + 5.597
        return arcvDeg - poly
    }

    fun getOdehCategory(v: Double): String = when {
        v >= 5.65 -> "Category A (Easily visible to naked eye)"
        v >= 2.00 -> "Category B (Visible with optical aid)"
        else -> "Category C (Impossible / Below horizon)"
    }

    /**
     * Calculates Hilal Crescent Visibility at sunset for observer.
     */
    fun calculateHilalVisibility(
        observer: Observer,
        sunsetJd: JulianDate,
        conjunctionJd: JulianDate,
        horizonProfile: HorizonProfile = HorizonProfile()
    ): HilalVisibilityResult {
        val sunsetMs = sunsetJd.toEpochMillis()
        val conjunctionMs = conjunctionJd.toEpochMillis()
        val moonAgeHours = (sunsetMs - conjunctionMs) / (1000.0 * 3600.0)

        // Ephemeris at Sunset
        val sunEq = AstroEngine.calculateSunPosition(sunsetJd)
        val sunH = AstroEngine.equatorialToHorizontal(sunEq, observer, sunsetJd, withRefraction = true)

        val moonEq = AstroEngine.calculateMoonPosition(sunsetJd, observer)
        val moonH = AstroEngine.equatorialToHorizontal(moonEq, observer, sunsetJd, withRefraction = true)

        val arcv = moonH.altitudeDeg - sunH.altitudeDeg
        val daz = abs(moonH.azimuthDeg - sunH.azimuthDeg)

        // Elongation angle ARCL
        val phase = AstroEngine.calculateMoonPhaseDetails(sunsetJd)
        val arclDeg = phase.phaseAngleDeg

        // Topocentric crescent width W in arcminutes (approx 15.5' semidiameter)
        val wArcmin = 15.5 * (1.0 - cos(Math.toRadians(arclDeg)))

        // Criteria Calculations
        val q = calculateYallopQ(arcv, wArcmin)
        val yallopCat = getYallopCategory(q)

        val v = calculateOdehV(arcv, daz)
        val odehCat = getOdehCategory(v)

        // Calculate real moonset minus sunset lag time using CelestialEvents
        val moonEvents = CelestialEvents.calculateMoonEvents(sunsetJd, observer)
        val moonsetMs = moonEvents.setInstant?.toEpochMilli() ?: (sunsetMs + 45 * 60 * 1000L)
        val lagTimeMinutes = (moonsetMs - sunsetMs) / 60000.0

        val evidence = listOf(
            EvidenceItem("Conjunction Epoch", "Meeus Ephemeris", "New Moon Conjunction Age ${String.format(Locale.US, "%.1f", moonAgeHours)}h at Sunset", sunsetMs),
            EvidenceItem("Yallop q-Test", "HMNAO Tech Note 69 (1998)", "q = ${String.format(Locale.US, "%.3f", q)} ($yallopCat)", sunsetMs),
            EvidenceItem("Odeh Criterion", "Experimental Astronomy 16 (2004)", "V = ${String.format(Locale.US, "%.3f", v)} ($odehCat)", sunsetMs),
            EvidenceItem("Crescent Width W", "Topocentric Geometry", "Width W = ${String.format(Locale.US, "%.2f", wArcmin)}' (ARCL = ${String.format(Locale.US, "%.1f", arclDeg)}°)", sunsetMs)
        )

        return HilalVisibilityResult(
            observer = observer,
            sunsetMillis = sunsetMs,
            moonsetMillis = moonsetMs,
            moonAgeHoursAtSunset = moonAgeHours,
            lagTimeMinutes = lagTimeMinutes,
            arcOfVisionDeg = arcv,
            relativeAzimuthDeg = daz,
            crescentWidthArcmin = wArcmin,
            yallopQValue = q,
            yallopCategory = yallopCat,
            odehVValue = v,
            odehCategory = odehCat,
            evidenceList = evidence
        )
    }
}
