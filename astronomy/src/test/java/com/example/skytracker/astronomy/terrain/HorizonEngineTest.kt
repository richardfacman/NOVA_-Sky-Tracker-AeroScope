package com.example.skytracker.astronomy.terrain

import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HorizonEngineTest {

    private val dhaka = Observer(23.8103, 90.4125)

    @Test
    fun testSyntheticTerrainApparentElevationAngle() {
        // Observer at 0m, mountain height 1000m at distance 10,000m
        // Delta h = 1000 - 0 - (1-0.14)*(10000^2)/(2*6371000) = 1000 - 6.749m = 993.25m
        // Angle = atan(993.25 / 10000) = 5.673°
        val angle = HorizonEngine.calculateApparentElevationAngle(
            observerElevationM = 0.0,
            distanceM = 10000.0,
            terrainHeightM = 1000.0
        )

        assertEquals(5.673, angle, 0.01)
    }

    @Test
    fun testFlatTerrainEqualsZeroDegreeHorizon() {
        val angle = HorizonEngine.calculateApparentElevationAngle(
            observerElevationM = 10.0,
            distanceM = 10000.0,
            terrainHeightM = 10.0
        )

        // Slight negative dip due to curvature over 10km
        assertTrue("Flat terrain across 10km must dip slightly due to Earth curvature", angle < 0.0)
    }

    @Test
    fun testUserTraceMergeTakesMaximumElevation() {
        val demAngles = FloatArray(360) { 2f } // 2° DEM baseline
        val dem = HorizonProfile(demAngles, "SRTM DEM")

        val userTraceAngles = FloatArray(360) { 0f }
        userTraceAngles[180] = 12f // User traced a 12° mountain due South
        val userTrace = HorizonProfile(userTraceAngles, "User Trace")

        val merged = HorizonEngine.mergeHorizonProfiles(dem, userTrace)

        assertEquals(2f, merged.getElevationAngleAtAzimuth(0.0), 0.01f)
        assertEquals(12f, merged.getElevationAngleAtAzimuth(180.0), 0.01f) // Max elevation 12°
    }

    @Test
    fun testEventSolverDelaysClearanceForHighRidge() {
        val startJd = JulianDate.fromEpochMillis(1704067200000L) // Midnight
        val targetEq = Equatorial(raDeg = 180.0, decDeg = 0.0) // Equatorial target

        // Flat horizon vs 10° Ridge horizon
        val flatProfile = HorizonProfile(FloatArray(360) { 0f }, "Flat")

        val ridgeAngles = FloatArray(360) { 10f } // 10° mountain ridge
        val ridgeProfile = HorizonProfile(ridgeAngles, "10° Ridge")

        val flatClearance = HorizonEngine.solveSkylineClearanceTime(dhaka, startJd, targetEq, flatProfile)
        val ridgeClearance = HorizonEngine.solveSkylineClearanceTime(dhaka, startJd, targetEq, ridgeProfile)

        assertNotNull("Target must clear flat horizon", flatClearance)
        assertNotNull("Target must clear 10° ridge horizon", ridgeClearance)
        assertTrue("High ridge must delay target clearance time", ridgeClearance!! >= flatClearance!!)
    }
}
