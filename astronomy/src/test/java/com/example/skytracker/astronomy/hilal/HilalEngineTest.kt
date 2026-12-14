package com.example.skytracker.astronomy.hilal

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HilalEngineTest {

    private val dhaka = Observer(23.8103, 90.4125)

    @Test
    fun testYallopQTestCalculation() {
        // Worked example from Yallop (1998) Tech Note 69:
        // ARCV = 10.5°, W = 0.25' -> q = (10.5 - (11.8371 - 1.58065 + 0.04574 - 0.00159)) / 10 = (10.5 - 10.3006) / 10 = 0.020
        val q = HilalEngine.calculateYallopQ(arcvDeg = 10.5, crescentWidthArcmin = 0.25)
        assertEquals(0.020, q, 0.01)

        val cat = HilalEngine.getYallopCategory(q)
        assertTrue("Category must be B for q = 0.020", cat.contains("Category B"))
    }

    @Test
    fun testOdehVTestCalculation() {
        // Worked example from Odeh (2004):
        // ARCV = 8.0°, DAZ = 5.0° -> V = 8.0 - (-0.1018*25 + 0.017*5 + 5.597) = 8.0 - 3.137 = 4.863
        val v = HilalEngine.calculateOdehV(arcvDeg = 8.0, dazDeg = 5.0)
        assertEquals(4.863, v, 0.01)

        val cat = HilalEngine.getOdehCategory(v)
        assertTrue("Category must be B for V = 4.863", cat.contains("Category B"))
    }

    @Test
    fun testHilalVisibilityResultIncludesEvidenceAndDisclaimer() {
        val sunsetJd = JulianDate.fromEpochMillis(1704067200000L)
        val conjunctionJd = JulianDate.fromEpochMillis(1704000000000L)

        val result = HilalEngine.calculateHilalVisibility(dhaka, sunsetJd, conjunctionJd)

        assertNotNull(result)
        assertTrue("Evidence list must not be empty", result.evidenceList.isNotEmpty())
        assertTrue("Disclaimer text must be present", result.disclaimerText.contains("NOT A RELIGIOUS RULING"))
    }
}
