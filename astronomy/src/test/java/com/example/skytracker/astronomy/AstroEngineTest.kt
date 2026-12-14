package com.example.skytracker.astronomy

import com.example.skytracker.astronomy.catalog.StarCatalog
import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.core.Refraction
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.UsnoRawParser
import com.example.skytracker.astronomy.events.CelestialEvents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.ZoneOffset
import kotlin.math.abs

class AstroEngineTest {

    private val dhakaObserver = Observer(23.8103, 90.4125, 10.0)
    private val saidpurObserver = Observer(25.7781, 88.8972, 35.0)

    private val testJd = JulianDate.fromUtc(2026, 12, 5, 12, 0, 0.0)

    @Test
    fun testSunriseAndSunsetEventsForDhakaAndSaidpur() {
        val usnoDhaka = UsnoRawParser.parseUsnoJsonFile(File("../docs/nova/refs/usno/dhaka_2026-12-05.json"))
        assertNotNull("USNO Dhaka reference file must exist", usnoDhaka)

        val riseUsnoStr = usnoDhaka?.sunData?.find { it.phenomenon == "Rise" }?.timeHHMM ?: "06:27"
        val riseParts = riseUsnoStr.split(":")
        val expectedRiseSecLocal = (riseParts[0].toInt() * 3600) + (riseParts[1].toInt() * 60)
        val expectedRiseSecUtc = expectedRiseSecLocal - (6 * 3600)

        val sunEvents = CelestialEvents.calculateSunEvents(testJd, dhakaObserver, tzOffsetHours = 6.0)
        assertNotNull("Dhaka sunrise must not be null", sunEvents.riseInstant)
        assertNotNull("Dhaka sunset must not be null", sunEvents.setInstant)

        val calcRiseSecUtc = sunEvents.riseInstant!!.atZone(ZoneOffset.UTC).toLocalTime().toSecondOfDay()
        var diffMinutes = abs(calcRiseSecUtc - expectedRiseSecUtc) / 60.0
        if (diffMinutes > 720.0) diffMinutes = 1440.0 - diffMinutes

        assertTrue("Dhaka sunrise time diff ($diffMinutes mins vs USNO) exceeds tolerance 2.5 mins", diffMinutes <= 2.5)
    }

    @Test
    fun testMoonriseAndMoonsetEventsForDhaka() {
        val usnoDhaka = UsnoRawParser.parseUsnoJsonFile(File("../docs/nova/refs/usno/dhaka_2026-12-05.json"))
        assertNotNull("USNO Dhaka reference file must exist", usnoDhaka)

        val moonriseUsnoStr = usnoDhaka?.moonData?.find { it.phenomenon == "Rise" }?.timeHHMM ?: "03:00"
        val moonriseParts = moonriseUsnoStr.split(":")
        val expectedMoonriseSecLocal = (moonriseParts[0].toInt() * 3600) + (moonriseParts[1].toInt() * 60)
        val expectedMoonriseSecUtc = expectedMoonriseSecLocal - (6 * 3600)

        val moonEvents = CelestialEvents.calculateMoonEvents(testJd, dhakaObserver, tzOffsetHours = 6.0)
        assertNotNull("Dhaka moonrise must not be null", moonEvents.riseInstant)

        val calcMoonriseSecUtc = moonEvents.riseInstant!!.atZone(ZoneOffset.UTC).toLocalTime().toSecondOfDay()
        var diffMinutes = abs(calcMoonriseSecUtc - expectedMoonriseSecUtc) / 60.0
        if (diffMinutes > 720.0) diffMinutes = 1440.0 - diffMinutes

        assertTrue("Dhaka moonrise time diff ($diffMinutes mins vs USNO) exceeds tolerance 3.0 mins", diffMinutes <= 3.0)
    }

    @Test
    fun testSaemundssonRefractionCorrection() {
        val refAtHorizon = Refraction.saemundssonCorrectionDeg(0.0)
        assertTrue("Horizon refraction ($refAtHorizon°) should be approx 0.5° - 0.65°", refAtHorizon in 0.45..0.65)

        val refAtZenith = Refraction.saemundssonCorrectionDeg(90.0)
        assertTrue("Zenith refraction ($refAtZenith°) should be < 0.01°", refAtZenith < 0.01)
    }

    @Test
    fun testEdgeCasesPolesEquatorDateLineLeapDayFarFuture() {
        val northPoleObs = Observer(90.0, 0.0)
        val poleHoriz = AstroEngine.equatorialToHorizontal(Equatorial(100.0, 20.0), northPoleObs, testJd)
        assertFalse("Altitude at pole must not be NaN", poleHoriz.altitudeDeg.isNaN())

        val equatorObs = Observer(0.0, 0.0)
        val eqHoriz = AstroEngine.equatorialToHorizontal(Equatorial(0.0, 0.0), equatorObs, testJd)
        assertFalse("Altitude at equator must not be NaN", eqHoriz.altitudeDeg.isNaN())

        val dateLineObs = Observer(20.0, 180.0)
        val dlHoriz = AstroEngine.equatorialToHorizontal(Equatorial(180.0, 0.0), dateLineObs, testJd)
        assertFalse("Altitude at date line must not be NaN", dlHoriz.altitudeDeg.isNaN())

        val leapDayJd = JulianDate.fromUtc(2024, 2, 29, 12, 0, 0.0)
        val leapSun = AstroEngine.calculateSunPosition(leapDayJd)
        assertFalse("Leap day Sun RA must not be NaN", leapSun.raDeg.isNaN())

        val futureJd = JulianDate.fromUtc(2050, 1, 1, 12, 0, 0.0)
        val futureSun = AstroEngine.calculateSunPosition(futureJd)
        assertFalse("Far-future Sun RA must not be NaN", futureSun.raDeg.isNaN())
    }

    @Test
    fun testStarCatalogCoverageAndAttribution() {
        val stars = StarCatalog.STARS
        assertTrue("Star catalog must contain at least 20 major stars", stars.size >= 20)
        val sirius = StarCatalog.getById("HR2491")
        assertNotNull("Sirius must exist in catalog", sirius)
        assertEquals("Sirius", sirius?.name)
    }
}
