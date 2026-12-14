package com.example.skytracker.astronomy

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.JplHorizonsRawParser
import com.example.skytracker.astronomy.ephemeris.Planet
import org.junit.Test
import java.io.File
import java.util.Locale

class MoonAndPlanetsDiagnosticPrintTest {

    private val dhakaObserver = Observer(23.8103, 90.4125, 0.0)

    private val benchmarkInstants = listOf(
        "2026-12-05T1500" to JulianDate.fromUtc(2026, 12, 5, 15, 0, 0.0),
        "2026-12-06T1830" to JulianDate.fromUtc(2026, 12, 6, 18, 30, 0.0),
        "2026-12-10T2000" to JulianDate.fromUtc(2026, 12, 10, 20, 0, 0.0)
    )

    @Test
    fun printMoonAndJupiterDiagnostics() {
        println("========================================================================================================================")
        println("MOON & JUPITER EPHEMERIS FRAME DIAGNOSTICS")
        println("========================================================================================================================")

        for ((instantLabel, jd) in benchmarkInstants) {
            val file = File("../docs/nova/refs/horizons/moon_$instantLabel.txt")
            val records = JplHorizonsRawParser.parseHorizonsTextFile(file)
            if (records.isNotEmpty()) {
                val jpl = records.first()

                val moonGeoJ2000 = AstroEngine.calculateMoonPosition(jd, observer = null, ofDate = false)
                val moonTopoJ2000 = AstroEngine.calculateMoonPosition(jd, observer = dhakaObserver, ofDate = false)

                val geoSep = AstroEngine.calculateAngularSeparationDeg(moonGeoJ2000, jpl.icrfJ2000)
                val topoSep = AstroEngine.calculateAngularSeparationDeg(moonTopoJ2000, jpl.icrfJ2000)

                println(String.format(
                    Locale.US,
                    "MOON %s | GEOCENTRIC J2000 SEP: %.5f° | TOPOCENTRIC J2000 SEP: %.5f° | HORIZONS ICRF J2000: [%.5f, %.5f]",
                    instantLabel,
                    geoSep,
                    topoSep,
                    jpl.icrfJ2000.raDeg,
                    jpl.icrfJ2000.decDeg
                ))
            }
        }
        println("========================================================================================================================")
    }
}
