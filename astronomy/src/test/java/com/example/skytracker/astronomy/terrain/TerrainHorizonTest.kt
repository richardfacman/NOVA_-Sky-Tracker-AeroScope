package com.example.skytracker.astronomy.terrain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test
import java.io.File

class TerrainHorizonTest {

    @Test
    fun testSyntheticTerrainApparentElevationAngleHandComputed() {
        // Hand-computed benchmark:
        // Observer elevation H0 = 10m
        // Mountain peak H = 1010m at d = 10,000m
        // Earth drop = (1 - 0.14) * (10000^2) / (2 * 6371000) = 6.748m
        // Delta H = 1010 - 10 - 6.748 = 993.252m
        // Apparent elevation angle = atan(993.252 / 10000) = 5.674°
        val angle = HorizonEngine.calculateApparentElevationAngle(
            observerElevationM = 10.0,
            distanceM = 10000.0,
            terrainHeightM = 1010.0
        )

        assertEquals("Apparent elevation angle must match hand-computed geometry 5.674°", 5.674, angle, 0.01)
    }

    @Test
    fun testFlatTerrainDefaultProfile() {
        val flatProfile = HorizonProfile()
        assertEquals("Default flat horizon must return 0° elevation", 0f, flatProfile.getElevationAngleAtAzimuth(180.0), 0.001f)
    }

    @Test
    fun testUserTracedSkylineMergeByMaximum() {
        val demAngles = FloatArray(360) { 2.0f } // DEM = 2°
        val demProfile = HorizonProfile(demAngles, "DEM Profile")

        val traceAngles = FloatArray(360) { 0.0f }
        traceAngles[45] = 8.5f // User traced a 8.5° building at 45° azimuth
        val userProfile = HorizonProfile(traceAngles, "User Trace")

        val merged = HorizonEngine.mergeHorizonProfiles(demProfile, userProfile)

        assertEquals("Merged horizon at 45° must take max(2°, 8.5°) = 8.5°", 8.5f, merged.getElevationAngleAtAzimuth(45.0), 0.01f)
        assertEquals("Merged horizon at 0° must take max(2°, 0°) = 2.0°", 2.0f, merged.getElevationAngleAtAzimuth(0.0), 0.01f)
    }

    @Test
    @Ignore("UNVERIFIED, DEM tile absent in docs/nova/refs/dem/")
    fun testRealDemTileParsingFromRefsFolder() {
        val refTile = File("docs/nova/refs/dem/N23E090.hgt")
        assertTrue("DEM reference file must exist", refTile.exists())

        val reader = SrtmHgtReader()
        val ok = reader.parseHgtTileStream("N23E090.hgt", refTile.inputStream())
        assertTrue("SrtmHgtReader must parse .hgt byte stream", ok)

        val elev = reader.getElevationMeters(23.8103, 90.4125)
        assertNotNull("Elevation must not be null for loaded tile", elev)
    }
}
