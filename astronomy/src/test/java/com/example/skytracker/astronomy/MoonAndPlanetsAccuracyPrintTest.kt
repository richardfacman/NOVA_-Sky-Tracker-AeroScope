package com.example.skytracker.astronomy

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.JplHorizonsRawParser
import com.example.skytracker.astronomy.ephemeris.Planet
import org.junit.Test
import java.io.File
import java.util.Locale
import kotlin.math.abs

class MoonAndPlanetsAccuracyPrintTest {

    private val dhakaObserver = Observer(23.8103, 90.4125, 0.0)

    private val benchmarkInstants = listOf(
        "2026-12-05T1500" to JulianDate.fromUtc(2026, 12, 5, 15, 0, 0.0),
        "2026-12-06T1830" to JulianDate.fromUtc(2026, 12, 6, 18, 30, 0.0),
        "2026-12-10T2000" to JulianDate.fromUtc(2026, 12, 10, 20, 0, 0.0)
    )

    @Test
    fun printFullErrorTableAgainstJplHorizons() {
        println("========================================================================================================================")
        println("ASTRO ENGINE BENCHMARK ERROR TABLE AGAINST RAW NASA JPL HORIZONS API RESPONSES")
        println("Observer Dhaka: Longitude 90.4125° E, Latitude 23.8103° N, Height 0m (APPARENT=AIRLESS)")
        println("========================================================================================================================")
        println(String.format(Locale.US, "%-8s | %-17s | %-16s | %-16s | %-16s | %-16s | %-10s", "BODY", "UTC INSTANT", "J2000 SEP (QTY 1)", "OF-DATE SEP (2)", "AZ ERROR (QTY 4)", "ALT ERROR (4)", "STATUS"))
        println("------------------------------------------------------------------------------------------------------------------------")

        val bodies = listOf("sun", "moon", "venus", "jupiter")

        for (body in bodies) {
            val targetTolDeg = when (body) {
                "sun", "moon" -> 0.02
                else -> 0.05
            }

            for ((instantLabel, jd) in benchmarkInstants) {
                val file = File("../docs/nova/refs/horizons/${body}_$instantLabel.txt")
                val records = JplHorizonsRawParser.parseHorizonsTextFile(file)
                if (records.isEmpty()) continue
                val jpl = records.first()

                val (j2000Pos, ofDatePos) = when (body) {
                    "sun" -> AstroEngine.calculateSunPosition(jd, ofDate = false) to AstroEngine.calculateSunPosition(jd, ofDate = true)
                    "moon" -> AstroEngine.calculateMoonPosition(jd, observer = dhakaObserver, ofDate = false) to AstroEngine.calculateMoonPosition(jd, observer = dhakaObserver, ofDate = true)
                    "venus" -> AstroEngine.calculatePlanetPosition(Planet.VENUS, jd, ofDate = false) to AstroEngine.calculatePlanetPosition(Planet.VENUS, jd, ofDate = true)
                    else -> AstroEngine.calculatePlanetPosition(Planet.JUPITER, jd, ofDate = false) to AstroEngine.calculatePlanetPosition(Planet.JUPITER, jd, ofDate = true)
                }

                val j2000Sep = AstroEngine.calculateAngularSeparationDeg(j2000Pos, jpl.icrfJ2000)
                val ofDateSep = AstroEngine.calculateAngularSeparationDeg(ofDatePos, jpl.apparentOfDate)

                val airlessHoriz = AstroEngine.equatorialToHorizontal(ofDatePos, dhakaObserver, jd, withRefraction = false, isJ2000Input = false)
                val azErr = abs(airlessHoriz.azimuthDeg - jpl.airlessHorizontal.azimuthDeg)
                val altErr = abs(airlessHoriz.altitudeDeg - jpl.airlessHorizontal.altitudeDeg)

                val statusStr = if (j2000Sep <= targetTolDeg) "PASSED" else "FAIL (>TOL)"

                println(String.format(
                    Locale.US,
                    "%-8s | %-17s | %8.5f°         | %8.5f°         | %8.5f°         | %8.5f°         | %-10s",
                    body.uppercase(),
                    instantLabel,
                    j2000Sep,
                    ofDateSep,
                    azErr,
                    altErr,
                    statusStr
                ))
            }
        }
        println("========================================================================================================================")
    }
}
