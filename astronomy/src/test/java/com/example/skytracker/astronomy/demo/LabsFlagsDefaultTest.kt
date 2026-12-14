package com.example.skytracker.astronomy.demo

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LabsFlagsDefaultTest {

    @Test
    fun testAllLabsFlagsDefaultToFalse() {
        assertFalse("LAB_HILAL must default to false", LabsFeatureFlags.LAB_HILAL)
        assertFalse("LAB_PHOTO_SOLVER must default to false", LabsFeatureFlags.LAB_PHOTO_SOLVER)
        assertFalse("LAB_REAL_TERRAIN must default to false", LabsFeatureFlags.LAB_REAL_TERRAIN)
        assertFalse("LAB_POINT_TOGETHER must default to false", LabsFeatureFlags.LAB_POINT_TOGETHER)
        assertFalse("LAB_SKY_METER must default to false", LabsFeatureFlags.LAB_SKY_METER)
        assertFalse("LAB_MAGNETIC_MAP must default to false", LabsFeatureFlags.LAB_MAGNETIC_MAP)
        assertFalse("LAB_GLOBAL_EXPLORER must default to false", LabsFeatureFlags.LAB_GLOBAL_EXPLORER)

        assertTrue("All Labs flags MUST default to false", LabsFeatureFlags.allFlagsDefaultFalse())
    }
}
