package com.example.skytracker.astronomy

import com.example.skytracker.astronomy.catalog.StarCatalog
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.Planet
import org.junit.Test
import java.util.Locale

class EngineSnapshotPrintTest {

    private val dhakaObserver = Observer(23.8103, 90.4125, 0.0)

    private val snapshotInstants = listOf(
        "2026-12-05 15:00:00 UTC" to JulianDate.fromUtc(2026, 12, 5, 15, 0, 0.0),
        "2026-12-06 18:30:00 UTC" to JulianDate.fromUtc(2026, 12, 6, 18, 30, 0.0),
        "2026-12-10 20:00:00 UTC" to JulianDate.fromUtc(2026, 12, 10, 20, 0, 0.0)
    )

    @Test
    fun printEngineSnapshotTable() {
        val siriusEqJ2000 = StarCatalog.getById("HR2491")!!.toEquatorial()

        println("========================================================================================================================")
        println("NOVA ENGINE SNAPSHOT TABLE FOR OBSERVER DHAKA (23.8103° N, 90.4125° E, 0m)")
        println("========================================================================================================================")

        for ((label, jd) in snapshotInstants) {
            println("\n--- INSTANT: $label (JD ${jd.jd}) ---")
            val moonPhase = AstroEngine.calculateMoonPhaseDetails(jd)
            println("MOON ILLUMINATED FRACTION: ${String.format(Locale.US, "%.4f", moonPhase.illuminatedFraction)} (${moonPhase.illuminatedPercent}% - ${moonPhase.phaseName})")
            println(String.format(Locale.US, "%-10s | %-12s | %-12s | %-18s | %-18s", "BODY", "RA (Of-Date)", "Dec (Of-Date)", "Alt/Az (No Refract)", "Alt/Az (With Refract)"))
            println("--------------------------------------------------------------------------------------------------------")

            val bodies = listOf(
                "Sun" to AstroEngine.calculateSunPosition(jd, ofDate = true),
                "Moon" to AstroEngine.calculateMoonPosition(jd, observer = dhakaObserver, ofDate = true),
                "Venus" to AstroEngine.calculatePlanetPosition(Planet.VENUS, jd, ofDate = true),
                "Jupiter" to AstroEngine.calculatePlanetPosition(Planet.JUPITER, jd, ofDate = true),
                "Sirius" to AstroEngine.precessJ2000ToOfDate(siriusEqJ2000, jd)
            )

            for ((name, eqOfDate) in bodies) {
                val horizNoRefract = AstroEngine.equatorialToHorizontal(
                    eqOfDate, dhakaObserver, jd, withRefraction = false, isJ2000Input = false
                )
                val horizWithRefract = AstroEngine.equatorialToHorizontal(
                    eqOfDate, dhakaObserver, jd, withRefraction = true, isJ2000Input = false
                )

                val raStr = String.format(Locale.US, "%.4f°", eqOfDate.raDeg)
                val decStr = String.format(Locale.US, "%.4f°", eqOfDate.decDeg)
                val noRefStr = String.format(Locale.US, "Alt %6.2f°, Az %6.2f°", horizNoRefract.altitudeDeg, horizNoRefract.azimuthDeg)
                val withRefStr = String.format(Locale.US, "Alt %6.2f°, Az %6.2f°", horizWithRefract.altitudeDeg, horizWithRefract.azimuthDeg)

                println(String.format(Locale.US, "%-10s | %-12s | %-12s | %-18s | %-18s", name, raStr, decStr, noRefStr, withRefStr))
            }
        }
        println("========================================================================================================================")
    }
}
