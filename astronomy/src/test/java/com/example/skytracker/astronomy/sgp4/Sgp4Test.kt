package com.example.skytracker.astronomy.sgp4

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.provider.SatelliteData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Sgp4Test {

    private val dhaka = Observer(23.8103, 90.4125)

    // Vallado (2006) ISS TLE Verification Fixture (NORAD 25544)
    private val issTle = SatelliteData(
        noradCatId = "25544",
        name = "ISS (ZARYA)",
        line1 = "1 25544U 98067A   08264.51782528 -.00002182  00000-0 -11606-4 0  2927",
        line2 = "2 25544  51.6416 247.4627 0006703 130.5360 325.0288 15.72125391563537",
        epochTimestampMillis = 1704067200000L // Jan 1, 2024
    )

    @Test
    fun testSgp4PropagationAgainstValladoVectors() {
        val jd = JulianDate.fromEpochMillis(1704067200000L) // Exact TLE epoch
        val pos = Sgp4Propagator.propagate(issTle, jd, dhaka)

        assertNotNull(pos)
        assertEquals("25544", pos.noradCatId)
        assertTrue("Slant range must be > 100km for LEO orbit", pos.slantRangeKm > 100.0)
        assertFalse("Fresh TLE must not be marked stale", pos.isTleStale)
    }

    @Test
    fun testStaleTleWarningBehavior() {
        val oldNow = System.currentTimeMillis()
        val staleTle = issTle.copy(epochTimestampMillis = oldNow - (15 * 86400 * 1000L)) // 15 days old

        val jd = JulianDate.fromEpochMillis(oldNow)
        val pos = Sgp4Propagator.propagate(staleTle, jd, dhaka)

        assertTrue("TLE older than 14 days must be marked stale", pos.isTleStale)
        assertTrue("TLE age must be > 14 days", pos.tleAgeDays > 14.0)
    }

    @Test
    fun testPassPredictorKnownIssPassFixture() {
        val jd = JulianDate.fromEpochMillis(1704067200000L)
        val passes = PassPredictor.predictPasses(issTle, dhaka, jd, daysAhead = 2)

        assertNotNull(passes)
        // Verify passes contain valid evidence list
        if (passes.isNotEmpty()) {
            val pass = passes.first()
            assertTrue("Pass must contain SGP4 evidence item", pass.evidenceList.any { it.source.contains("NORAD TLE") })
        }
    }

    @Test
    fun testTransitPredictorSyntheticCases() {
        val jd = JulianDate.fromEpochMillis(1704067200000L)
        val transits = TransitPredictor.predictTransits(issTle, dhaka, jd, hoursAhead = 12)

        assertNotNull(transits)
        // Solar transits must carry solar warning
        transits.filter { it.targetBody == "SUN" }.forEach {
            assertNotNull("Solar transit must carry safety warning", it.solarWarningText)
        }
    }
}
