package com.example.skytracker.astronomy.ephemeris

import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.Horizontal
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.core.Refraction
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class Planet {
    MERCURY, VENUS, MARS, JUPITER, SATURN, URANUS, NEPTUNE
}

data class MoonPhaseDetails(
    val phaseAngleDeg: Double,        // Phase angle in degrees (0 = Full, 180 = New)
    val illuminatedFraction: Double,  // Illuminated fraction k (0.0 to 1.0)
    val illuminatedPercent: Int,      // Illuminated percentage (0% to 100%)
    val synodicPhaseFraction: Double, // Synodic cycle position (0.0 to 1.0)
    val phaseName: String
)

object AstroEngine {

    /**
     * Calculates Greenwich Mean Sidereal Time (GMST) in degrees.
     */
    fun calculateGmst(jd: JulianDate): Double {
        val d = jd.d // Days from J2000.0 (2451545.0)
        return (280.46061837 + 360.98564736629 * d) % 360.0
    }

    /**
     * Calculates Local Sidereal Time (LST) in degrees.
     */
    fun calculateLst(jd: JulianDate, longitudeDeg: Double): Double {
        return (calculateGmst(jd) + longitudeDeg + 360.0) % 360.0
    }

    /**
     * Calculates mean obliquity of the ecliptic epsilon in degrees (IAU 1980).
     */
    fun calculateObliquityDeg(jd: JulianDate): Double {
        val t = jd.d / 36525.0
        return 23.43929111 - 0.013004167 * t - 0.000000164 * t * t + 0.0000005036 * t * t * t
    }

    /**
     * Computes angular separation in degrees between two equatorial points.
     */
    fun calculateAngularSeparationDeg(eq1: Equatorial, eq2: Equatorial): Double {
        val ra1Rad = Math.toRadians(eq1.raDeg)
        val dec1Rad = Math.toRadians(eq1.decDeg)
        val ra2Rad = Math.toRadians(eq2.raDeg)
        val dec2Rad = Math.toRadians(eq2.decDeg)

        val cosSep = sin(dec1Rad) * sin(dec2Rad) + cos(dec1Rad) * cos(dec2Rad) * cos(ra1Rad - ra2Rad)
        return Math.toDegrees(acos(cosSep.coerceIn(-1.0, 1.0)))
    }

    /**
     * Precesses Equatorial coordinates from J2000.0 to Of-Date epoch (Meeus Chapter 21).
     */
    fun precessJ2000ToOfDate(eq: Equatorial, jd: JulianDate): Equatorial {
        val t = jd.d / 36525.0
        if (abs(t) < 1e-6) return eq

        val zetaDeg = (2306.2181 * t + 0.30188 * t * t + 0.017998 * t * t * t) / 3600.0
        val zDeg = (2306.2181 * t + 1.09468 * t * t + 0.018203 * t * t * t) / 3600.0
        val thetaDeg = (2004.3109 * t - 0.42665 * t * t - 0.041833 * t * t * t) / 3600.0

        val ra0Rad = Math.toRadians(eq.raDeg)
        val dec0Rad = Math.toRadians(eq.decDeg)
        val zetaRad = Math.toRadians(zetaDeg)
        val zRad = Math.toRadians(zDeg)
        val thetaRad = Math.toRadians(thetaDeg)

        val a = cos(dec0Rad) * sin(ra0Rad + zetaRad)
        val b = cos(thetaRad) * cos(dec0Rad) * cos(ra0Rad + zetaRad) - sin(thetaRad) * sin(dec0Rad)
        val c = sin(thetaRad) * cos(dec0Rad) * cos(ra0Rad + zetaRad) + cos(thetaRad) * sin(dec0Rad)

        val raDateRad = atan2(a, b) + zRad
        val decDateRad = asin(c.coerceIn(-1.0, 1.0))

        val raDateDeg = (Math.toDegrees(raDateRad) + 360.0) % 360.0
        val decDateDeg = Math.toDegrees(decDateRad)

        return Equatorial(raDeg = raDateDeg, decDeg = decDateDeg, distanceAu = eq.distanceAu)
    }

    /**
     * Precesses Equatorial coordinates from Of-Date epoch to J2000.0 (Meeus Chapter 21).
     */
    fun precessOfDateToJ2000(eq: Equatorial, jd: JulianDate): Equatorial {
        val t = jd.d / 36525.0
        if (abs(t) < 1e-6) return eq

        val zetaDeg = (2306.2181 * t + 0.30188 * t * t + 0.017998 * t * t * t) / 3600.0
        val zDeg = (2306.2181 * t + 1.09468 * t * t + 0.018203 * t * t * t) / 3600.0
        val thetaDeg = (2004.3109 * t - 0.42665 * t * t - 0.041833 * t * t * t) / 3600.0

        val raRad = Math.toRadians(eq.raDeg)
        val decRad = Math.toRadians(eq.decDeg)
        val zetaRad = Math.toRadians(zetaDeg)
        val zRad = Math.toRadians(zDeg)
        val thetaRad = Math.toRadians(thetaDeg)

        val a = cos(decRad) * sin(raRad - zRad)
        val b = cos(thetaRad) * cos(decRad) * cos(raRad - zRad) + sin(thetaRad) * sin(decRad)
        val c = -sin(thetaRad) * cos(decRad) * cos(raRad - zRad) + cos(thetaRad) * sin(decRad)

        val raJ2000Rad = atan2(a, b) - zetaRad
        val decJ2000Rad = asin(c.coerceIn(-1.0, 1.0))

        val raJ2000Deg = (Math.toDegrees(raJ2000Rad) + 360.0) % 360.0
        val decJ2000Deg = Math.toDegrees(decJ2000Rad)

        return Equatorial(raDeg = raJ2000Deg, decDeg = decJ2000Deg, distanceAu = eq.distanceAu)
    }

    /**
     * Transforms Equatorial (RA/Dec) coordinates to Horizontal (Alt/Az) coordinates.
     * Evaluates Local Sidereal Time of date; precesses J2000 coordinates to Of-Date if required.
     */
    fun equatorialToHorizontal(
        eq: Equatorial,
        observer: Observer,
        jd: JulianDate,
        withRefraction: Boolean = true,
        isJ2000Input: Boolean = false
    ): Horizontal {
        val eqOfDate = if (isJ2000Input) precessJ2000ToOfDate(eq, jd) else eq
        val lst = calculateLst(jd, observer.longitudeDeg)
        val ha = (lst - eqOfDate.raDeg + 360.0) % 360.0

        val haRad = Math.toRadians(ha)
        val decRad = Math.toRadians(eqOfDate.decDeg)
        val latRad = Math.toRadians(observer.latitudeDeg)

        val sinAlt = sin(decRad) * sin(latRad) + cos(decRad) * cos(latRad) * cos(haRad)
        val trueAltDeg = Math.toDegrees(asin(sinAlt.coerceIn(-1.0, 1.0)))

        val y = sin(haRad)
        val x = cos(haRad) * sin(latRad) - tan(decRad) * cos(latRad)
        val azDeg = (Math.toDegrees(atan2(y, x)) + 180.0) % 360.0

        val finalAltDeg = if (withRefraction) {
            Refraction.applyRefraction(trueAltDeg)
        } else {
            trueAltDeg
        }

        return Horizontal(altitudeDeg = finalAltDeg, azimuthDeg = azDeg)
    }

    /**
     * Calculates apparent Sun position. Returns J2000.0 if ofDate=false, Of-Date if ofDate=true.
     */
    fun calculateSunPosition(jd: JulianDate, ofDate: Boolean = false): Equatorial {
        val j2000 = AstronomyEngineCore.sunPositionJ2000(jd)
        return if (ofDate) precessJ2000ToOfDate(j2000, jd) else j2000
    }

    /**
     * Calculates high-precision Moon position. Returns J2000.0 if ofDate=false, Of-Date if ofDate=true.
     */
    fun calculateMoonPosition(jd: JulianDate, observer: Observer? = null, ofDate: Boolean = false): Equatorial {
        val j2000 = AstronomyEngineCore.moonPositionJ2000(jd, observer)
        return if (ofDate) precessJ2000ToOfDate(j2000, jd) else j2000
    }

    /**
     * Calculates Moon phase, illuminated fraction, and phase angle.
     */
    fun calculateMoonPhaseDetails(jd: JulianDate): MoonPhaseDetails {
        val sunEq = calculateSunPosition(jd)
        val moonEq = calculateMoonPosition(jd)

        val sunRaRad = Math.toRadians(sunEq.raDeg)
        val sunDecRad = Math.toRadians(sunEq.decDeg)
        val moonRaRad = Math.toRadians(moonEq.raDeg)
        val moonDecRad = Math.toRadians(moonEq.decDeg)

        val cosElongation = sin(sunDecRad) * sin(moonDecRad) +
                cos(sunDecRad) * cos(moonDecRad) * cos(moonRaRad - sunRaRad)
        val elongationRad = acos(cosElongation.coerceIn(-1.0, 1.0))

        val phaseAngleRad = Math.PI - elongationRad
        val phaseAngleDeg = Math.toDegrees(phaseAngleRad)

        val illuminatedFraction = (1.0 + cos(phaseAngleRad)) / 2.0
        val illuminatedPercent = (illuminatedFraction * 100.0).roundToInt()

        val d = jd.jd - 2451550.1 // Reference New Moon
        val synodicPhaseFraction = ((d / 29.530588853) % 1.0).let { if (it < 0) it + 1.0 else it }

        val phaseName = when {
            illuminatedPercent <= 2 -> "New Moon"
            synodicPhaseFraction < 0.22 -> "Waxing Crescent"
            synodicPhaseFraction < 0.28 -> "First Quarter"
            synodicPhaseFraction < 0.47 -> "Waxing Gibbous"
            illuminatedPercent >= 98 || (synodicPhaseFraction in 0.47..0.53) -> "Full Moon"
            synodicPhaseFraction < 0.72 -> "Waning Gibbous"
            synodicPhaseFraction < 0.78 -> "Third Quarter"
            else -> "Waning Crescent"
        }

        return MoonPhaseDetails(
            phaseAngleDeg = phaseAngleDeg,
            illuminatedFraction = illuminatedFraction,
            illuminatedPercent = illuminatedPercent,
            synodicPhaseFraction = synodicPhaseFraction,
            phaseName = phaseName
        )
    }

    /**
     * Calculates geocentric planetary positions (Mercury through Neptune). Returns J2000.0 if ofDate=false, Of-Date if ofDate=true.
     */
    fun calculatePlanetPosition(planet: Planet, jd: JulianDate, ofDate: Boolean = false): Equatorial {
        val j2000 = AstronomyEngineCore.planetPositionJ2000(planet, jd)
        return if (ofDate) precessJ2000ToOfDate(j2000, jd) else j2000
    }
}
