package com.example.skytracker.astronomy.sgp4

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.provider.SatelliteData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Sgp4PropagatorTest {

    private val observer = Observer(23.8103, 90.4125, 0.0)

    private val issTle = SatelliteData(
        noradCatId = "25544",
        name = "ISS (ZARYA)",
        line1 = "1 25544U 98067A   08264.51782528 -.00002182  00000-0 -11606-4 0  2927",
        line2 = "2 25544  51.6416 247.4627 0006703 130.5360 325.0288 15.72125391563537",
        epochTimestampMillis = 1704067200000L
    )

    @Test
    fun testTleParsingEpochJulianDateAndTwoDigitYearRule() {
        val verfTle = Sgp4Propagator.parseVerificationTle(issTle.line1, issTle.line2)
        assertTrue("satrec.jdsatepoch MUST be non-zero", verfTle.satrec.jdsatepoch > 2400000.0)
        assertEquals("Two-digit year '08' MUST map to 2008", 2008, Sgp4Propagator.parseTleEpochYear(8))
        assertEquals("Two-digit year '98' MUST map to 1998", 1998, Sgp4Propagator.parseTleEpochYear(98))
    }

    @Test
    fun testDeepSpaceSatelliteRejectionInAppMode() {
        // Satellite 04632 has mean motion 1.2023 revs/day -> period 1197.68 minutes >= 225 minutes
        val deepSpaceLine1 = "1 04632U 70093B   04031.91070959 -.00000084  00000-0  10000-3 0  9955"
        val deepSpaceLine2 = "2 04632  11.4628 273.1101 1450506 207.6000 143.9350  1.20231981 44145"

        val verfTle = Sgp4Propagator.parseVerificationTle(deepSpaceLine1, deepSpaceLine2)
        assertEquals("Deep-space satellite period >= 225 minutes MUST set method = 'd'", 'd', verfTle.satrec.method)
    }
}
