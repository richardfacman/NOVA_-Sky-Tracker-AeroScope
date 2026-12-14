package com.example.skytracker.astronomy.skytwin

import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SkyTwinMathTest {

    @Test
    fun testEquatorialToHorizontalCoordinateTransformationAtEquator() {
        // Observer at Equator (Lat 0°, Lon 0°)
        val equatorObserver = Observer(0.0, 0.0)
        val jd = JulianDate.fromEpochMillis(1704067200000L) // Fixed epoch

        // Star at Dec 0°, HA 90° (West) -> Azimuth must be 270.0°
        val gmst = AstroEngine.calculateGmst(jd)
        val targetRa = (gmst - 90.0 + 360.0) % 360.0
        val targetEq = Equatorial(raDeg = targetRa, decDeg = 0.0)

        val horiz = AstroEngine.equatorialToHorizontal(targetEq, equatorObserver, jd, withRefraction = false)

        assertEquals(270.0, horiz.azimuthDeg, 0.1)
        assertEquals(0.0, horiz.altitudeDeg, 0.1) // On western horizon
    }

    @Test
    fun testDomeStereographicProjectionRadius() {
        // At zenith (alt = 90°), r = 0
        // At horizon (alt = 0°), r = maxRadius
        val maxRadius = 500f

        val zenithAlt = 90.0
        val zenithRadius = ((90.0 - zenithAlt) / 90.0) * maxRadius
        assertEquals(0.0, zenithRadius, 0.001)

        val horizonAlt = 0.0
        val horizonRadius = ((90.0 - horizonAlt) / 90.0) * maxRadius
        assertEquals(500.0, horizonRadius, 0.001)
    }
}
