package com.example.skytracker.astronomy.sgp4

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.evidence.EvidenceItem
import com.example.skytracker.astronomy.provider.SatelliteData
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class SatellitePass(
    val satelliteName: String,
    val noradCatId: String,
    val riseTimeMillis: Long,
    val riseAzimuthDeg: Double,
    val peakTimeMillis: Long,
    val peakAltitudeDeg: Double,
    val peakAzimuthDeg: Double,
    val setTimeMillis: Long,
    val setAzimuthDeg: Double,
    val durationSeconds: Int,
    val visibilityProbabilityPercent: Int,
    val estimatedMagnitude: Float,
    val isSunlit: Boolean,
    val isObserverDark: Boolean,
    val evidenceList: List<EvidenceItem>
)

object PassPredictor {

    /**
     * Calculates visibility probability percentage (0..100) based on FORMULAS.md Section 12.
     */
    fun calculateVisibilityProbability(
        peakAltitudeDeg: Double,
        sunAltitudeDeg: Double,
        estimatedMagnitude: Float,
        isSunlit: Boolean
    ): Int {
        if (!isSunlit || sunAltitudeDeg > -6.0) return 0 // Satellite unlit or daytime

        val altFactor = (peakAltitudeDeg / 90.0).coerceIn(0.0, 1.0) * 0.5
        val darkFactor = ((-sunAltitudeDeg - 6.0) / 12.0).coerceIn(0.0, 1.0) * 0.3
        val magFactor = ((6.0 - estimatedMagnitude) / 8.0).coerceIn(0.1, 1.0) * 0.2

        return ((altFactor + darkFactor + magFactor) * 100).toInt().coerceIn(0, 100)
    }

    /**
     * Predicts satellite passes for the next days.
     */
    fun predictPasses(
        tle: SatelliteData,
        observer: Observer,
        startJd: JulianDate,
        daysAhead: Int = 3
    ): List<SatellitePass> {
        val passes = mutableListOf<SatellitePass>()
        val startMs = startJd.toEpochMillis()
        val endMs = startMs + (daysAhead * 86400 * 1000L)
        val stepMs = 60 * 1000L // 1-minute steps

        var currentMs = startMs
        var inPass = false
        var passStartMs = 0L
        var passStartAz = 0.0
        var maxAlt = 0.0
        var maxAltMs = 0L
        var maxAltAz = 0.0

        while (currentMs <= endMs) {
            val jd = JulianDate.fromEpochMillis(currentMs)
            val pos = Sgp4Propagator.propagate(tle, jd, observer)
            val alt = pos.horizontal.altitudeDeg

            if (alt > 10.0) { // Horizon elevation threshold 10°
                if (!inPass) {
                    inPass = true
                    passStartMs = currentMs
                    passStartAz = pos.horizontal.azimuthDeg
                    maxAlt = alt
                    maxAltMs = currentMs
                    maxAltAz = pos.horizontal.azimuthDeg
                } else if (alt > maxAlt) {
                    maxAlt = alt
                    maxAltMs = currentMs
                    maxAltAz = pos.horizontal.azimuthDeg
                }
            } else if (inPass) {
                // Pass ended
                inPass = false
                val passEndMs = currentMs
                val durationSec = ((passEndMs - passStartMs) / 1000).toInt()

                val peakJd = JulianDate.fromEpochMillis(maxAltMs)
                val sunEq = AstroEngine.calculateSunPosition(peakJd)
                val sunH = AstroEngine.equatorialToHorizontal(sunEq, observer, peakJd)

                val prob = calculateVisibilityProbability(maxAlt, sunH.altitudeDeg, pos.estimatedMagnitude, pos.isSunlit)

                val evidence = listOf(
                    EvidenceItem("SGP4 Orbital Propagation", "CSpOC NORAD TLE ${tle.noradCatId}", "Propagated TLE for ${tle.name} (Age: ${String.format(Locale.US, "%.1f", pos.tleAgeDays)}d)", maxAltMs),
                    EvidenceItem("Pass Peak Altitude", "Meeus Ephemeris Horizon Transformation", "Peak Alt ${maxAlt.toInt()}° at Az ${maxAltAz.toInt()}°", maxAltMs),
                    EvidenceItem("Sunlit & Darkness Check", "Solar Ephemeris", "Sun Alt ${sunH.altitudeDeg.toInt()}° (Sunlit: ${pos.isSunlit})", maxAltMs)
                )

                passes.add(
                    SatellitePass(
                        satelliteName = tle.name,
                        noradCatId = tle.noradCatId,
                        riseTimeMillis = passStartMs,
                        riseAzimuthDeg = passStartAz,
                        peakTimeMillis = maxAltMs,
                        peakAltitudeDeg = maxAlt,
                        peakAzimuthDeg = maxAltAz,
                        setTimeMillis = passEndMs,
                        setAzimuthDeg = pos.horizontal.azimuthDeg,
                        durationSeconds = durationSec,
                        visibilityProbabilityPercent = prob,
                        estimatedMagnitude = pos.estimatedMagnitude,
                        isSunlit = pos.isSunlit,
                        isObserverDark = sunH.altitudeDeg < -6.0,
                        evidenceList = evidence
                    )
                )
            }

            currentMs += stepMs
        }

        return passes
    }
}
