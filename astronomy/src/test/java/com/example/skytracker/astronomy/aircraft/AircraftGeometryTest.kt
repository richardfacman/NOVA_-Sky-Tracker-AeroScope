package com.example.skytracker.astronomy.aircraft

import com.example.skytracker.astronomy.core.Observer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AircraftGeometryTest {

    private val dhaka = Observer(23.8103, 90.4125, 10.0)

    @Test
    fun testAircraftDirectlyOverheadYields90DegreeElevation() {
        val (az, el) = AircraftGeometryEngine.calculateGeometry(
            observer = dhaka,
            aircraftLat = 23.8103, // Same location
            aircraftLon = 90.4125,
            altitudeFt = 35000
        )

        assertEquals(90.0, el, 0.001)
    }

    @Test
    fun testAircraftAtHorizonYieldsLowElevation() {
        val (az, el) = AircraftGeometryEngine.calculateGeometry(
            observer = dhaka,
            aircraftLat = 26.5, // ~300km North
            aircraftLon = 90.4125,
            altitudeFt = 35000
        )

        assertTrue("Elevation at ~300km distance must be < 5°", el < 5.0)
    }

    @Test
    fun testStalenessRuleDiscardsDataOlderThan5Minutes() {
        val now = System.currentTimeMillis()
        val staleTimestamp = now - (310 * 1000L) // 310 seconds old (> 300s)

        val result = AircraftGeometryEngine.processAircraft(
            observer = dhaka,
            id = "f-101",
            callsign = "UAE202",
            lat = 23.85,
            lon = 90.45,
            altitudeFt = 38000,
            speedKt = 480,
            headingDeg = 270f,
            sourceTimestampMs = staleTimestamp,
            nowMs = now,
            isSimulated = false
        )

        assertNull("Aircraft data older than 300 seconds must be discarded", result)
    }

    @Test
    fun testDeadReckoningMarksDataAsEstimated() {
        val now = System.currentTimeMillis()
        val recentTimestamp = now - (30 * 1000L) // 30 seconds old

        val result = AircraftGeometryEngine.processAircraft(
            observer = dhaka,
            id = "f-102",
            callsign = "BAW117",
            lat = 23.85,
            lon = 90.45,
            altitudeFt = 35000,
            speedKt = 450,
            headingDeg = 180f,
            sourceTimestampMs = recentTimestamp,
            nowMs = now,
            isSimulated = true
        )

        assertNotNull("Recent aircraft data must be processed", result)
        assertTrue("30s old data must be flagged as estimated", result!!.isEstimated)
        assertEquals("SIMULATED", result.sourceLabel)
    }
}
