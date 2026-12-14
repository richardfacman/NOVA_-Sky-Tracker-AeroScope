package com.example.skytracker.astronomy.sgp4

import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.Horizontal
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.demo.SatelliteFeatureFlag
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.provider.SatelliteData
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Official Vallado SGP4 / SDP4 Satellite Propagator (Pure Kotlin Port).
 *
 * CITATION:
 * Vallado, Crawford, Hujsak, Kelso, "Revisiting Spacetrack Report #3", AIAA 2006-6753.
 * Source Package: CelesTrak AIAA 2006-6753 Package (https://celestrak.org/publications/AIAA/2006-6753/)
 * Reference Source Files: docs/nova/refs/sgp4-src/sgp4/cs/TestSGP4/TestSGP4/sgp4io.cpp, sgp4unit.cpp
 */

data class SatellitePosition(
    val noradCatId: String,
    val name: String,
    val xKm: Double,
    val yKm: Double,
    val zKm: Double,
    val vxKmSec: Double = 0.0,
    val vyKmSec: Double = 0.0,
    val vzKmSec: Double = 0.0,
    val slantRangeKm: Double,
    val horizontal: Horizontal,
    val estimatedMagnitude: Float,
    val isSunlit: Boolean,
    val tleAgeDays: Double,
    val isTleStale: Boolean,
    val errorCode: Int = 0
)

data class VerificationModeTle(
    val satrec: ElsetRec,
    val startmfe: Double,
    val stopmfe: Double,
    val deltamin: Double
)

object Sgp4Propagator {

    const val EARTH_RADIUS_KM = 6378.135 // WGS-72 radius

    /**
     * Validates TLE line checksum (modulo 10 sum of digits and hyphens).
     */
    fun validateTleChecksum(line: String): Boolean {
        val trimmed = line.trimEnd()
        if (trimmed.length < 68) return false
        val checksumChar = trimmed.last()
        if (!checksumChar.isDigit()) return false
        val expectedChecksum = checksumChar.toString().toInt()

        var sum = 0
        for (i in 0 until trimmed.length - 1) {
            val c = trimmed[i]
            if (c.isDigit()) sum += c.toString().toInt()
            else if (c == '-') sum += 1
        }
        return (sum % 10) == expectedChecksum
    }

    /**
     * Parses two-digit TLE epoch year (57..99 -> 1957..1999, 00..56 -> 2000..2056).
     */
    fun parseTleEpochYear(yearTwoDigits: Int): Int {
        return if (yearTwoDigits >= 57) 1900 + yearTwoDigits else 2000 + yearTwoDigits
    }

    /**
     * Parses a verification-mode TLE line pair with optional start, stop, step columns.
     */
    fun parseVerificationTle(line1: String, line2: String, whichconst: GravconstType = GravconstType.WGS72): VerificationModeTle {
        val satrec = ElsetRec()
        val satNum = line1.substring(2, 7).trim().toIntOrNull() ?: 0
        val epochYr = line1.substring(18, 20).trim().toIntOrNull() ?: 0
        val epochDays = line1.substring(20, 32).trim().toDoubleOrNull() ?: 0.0

        val ndot = line1.substring(33, 43).trim().toDoubleOrNull() ?: 0.0
        val bstar = parseBstar(line1.substring(53, 61))

        val incDeg = line2.substring(8, 16).trim().toDoubleOrNull() ?: 0.0
        val raanDeg = line2.substring(17, 25).trim().toDoubleOrNull() ?: 0.0
        val ecc = ("0." + line2.substring(26, 33).trim()).toDoubleOrNull() ?: 0.0
        val argPerigeeDeg = line2.substring(34, 42).trim().toDoubleOrNull() ?: 0.0
        val meanAnomalyDeg = line2.substring(43, 51).trim().toDoubleOrNull() ?: 0.0
        val meanMotionRevsPerDay = line2.substring(52, 63).trim().toDoubleOrNull() ?: 0.0

        val tokens = line2.trim().split("\\s+".toRegex())
        var startm = 0.0
        var stopm = 1440.0
        var stepm = 120.0

        if (tokens.size >= 11) {
            startm = tokens[tokens.size - 3].toDoubleOrNull() ?: 0.0
            stopm = tokens[tokens.size - 2].toDoubleOrNull() ?: 1440.0
            stepm = tokens[tokens.size - 1].toDoubleOrNull() ?: 120.0
        }

        val fullEpochYear = parseTleEpochYear(epochYr)
        val epochJd = JulianDate.fromUtc(fullEpochYear, 1, 1, 0, 0, 0.0).jd + epochDays - 1.0
        satrec.jdsatepoch = epochJd

        Sgp4Unit.sgp4init(
            whichconst,
            'i',
            satNum,
            epochJd - 2433281.5,
            bstar,
            ndot,
            0.0,
            ecc,
            Math.toRadians(argPerigeeDeg),
            Math.toRadians(incDeg),
            Math.toRadians(meanAnomalyDeg),
            meanMotionRevsPerDay / Sgp4Unit.XPDOTP,
            Math.toRadians(raanDeg),
            satrec
        )

        return VerificationModeTle(
            satrec = satrec,
            startmfe = startm,
            stopmfe = stopm,
            deltamin = stepm
        )
    }

    /**
     * Propagates satellite TLE to topocentric Horizon coordinates at JulianDate for observer.
     */
    fun propagate(
        tle: SatelliteData,
        julianDate: JulianDate,
        observer: Observer
    ): SatellitePosition {
        // Step 1: Validate TLE checksums
        require(validateTleChecksum(tle.line1)) { "Malformed TLE Line 1 checksum failure" }
        require(validateTleChecksum(tle.line2)) { "Malformed TLE Line 2 checksum failure" }

        val nowMs = julianDate.toEpochMillis()
        val tleAgeDays = (nowMs - tle.epochTimestampMillis) / (1000.0 * 86400.0)
        val isStale = tleAgeDays > 14.0

        val verfTle = parseVerificationTle(tle.line1, tle.line2, GravconstType.WGS72)
        val satrec = verfTle.satrec

        val epochJd = satrec.jdsatepoch
        val tsinceMin = (julianDate.jd - epochJd) * 1440.0

        val r = DoubleArray(3)
        val v = DoubleArray(3)

        val success = Sgp4Unit.sgp4(GravconstType.WGS72, satrec, tsinceMin, r, v)

        if (!success || satrec.error != 0) {
            return SatellitePosition(
                noradCatId = tle.noradCatId,
                name = tle.name,
                xKm = 0.0, yKm = 0.0, zKm = 0.0,
                vxKmSec = 0.0, vyKmSec = 0.0, vzKmSec = 0.0,
                slantRangeKm = 0.0,
                horizontal = Horizontal(altitudeDeg = -90.0, azimuthDeg = 0.0),
                estimatedMagnitude = 99.0f,
                isSunlit = false,
                tleAgeDays = tleAgeDays,
                isTleStale = isStale,
                errorCode = satrec.error
            )
        }

        val xEci = r[0]
        val yEci = r[1]
        val zEci = r[2]

        val raRad = atan2(yEci, xEci)
        val decRad = atan2(zEci, sqrt(xEci * xEci + yEci * yEci))

        val eq = Equatorial(
            raDeg = (Math.toDegrees(raRad) + 360.0) % 360.0,
            decDeg = Math.toDegrees(decRad)
        )

        val horiz = AstroEngine.equatorialToHorizontal(eq, observer, julianDate, withRefraction = true)
        val slantRangeKm = max(100.0, sqrt(xEci * xEci + yEci * yEci + zEci * zEci) - EARTH_RADIUS_KM)

        val sunEq = AstroEngine.calculateSunPosition(julianDate, ofDate = false)
        val isSunlit = calculateIsSunlitCylindrical(xEci, yEci, zEci, sunEq)

        val intrinsicMag = if (tle.name.contains("ISS", ignoreCase = true)) -1.8f else 0.5f
        val estMag = (intrinsicMag + 5.0 * log10(slantRangeKm / 1000.0)).toFloat()

        return SatellitePosition(
            noradCatId = tle.noradCatId,
            name = tle.name,
            xKm = xEci,
            yKm = yEci,
            zKm = zEci,
            vxKmSec = v[0],
            vyKmSec = v[1],
            vzKmSec = v[2],
            slantRangeKm = slantRangeKm,
            horizontal = horiz,
            estimatedMagnitude = estMag,
            isSunlit = isSunlit,
            tleAgeDays = tleAgeDays,
            isTleStale = isStale,
            errorCode = 0
        )
    }

    /**
     * Calculates if a satellite position (ECI) is illuminated by the Sun (Cylindrical Earth shadow model).
     */
    fun calculateIsSunlitCylindrical(
        xKm: Double,
        yKm: Double,
        zKm: Double,
        sunEq: Equatorial
    ): Boolean {
        val sunRaRad = Math.toRadians(sunEq.raDeg)
        val sunDecRad = Math.toRadians(sunEq.decDeg)

        val sunX = cos(sunDecRad) * cos(sunRaRad)
        val sunY = cos(sunDecRad) * sin(sunRaRad)
        val sunZ = sin(sunDecRad)

        val dotSun = xKm * sunX + yKm * sunY + zKm * sunZ
        if (dotSun > 0.0) return true

        val perpDistSq = (xKm * xKm + yKm * yKm + zKm * zKm) - (dotSun * dotSun)
        return sqrt(max(0.0, perpDistSq)) > EARTH_RADIUS_KM
    }

    fun parseBstar(bstarStr: String): Double {
        return try {
            val clean = bstarStr.trim()
            if (clean.length < 6) return 0.0001
            val isNegative = clean.startsWith("-")
            val sanitized = clean.replace("-", "").replace("+", "").trim()
            val expChar = sanitized.takeLast(1).toIntOrNull() ?: 4
            val mantissaDigits = sanitized.dropLast(1)
            val mantissa = ("0." + mantissaDigits).toDoubleOrNull() ?: 0.0001
            val factor = Math.pow(10.0, -expChar.toDouble())
            val valResult = mantissa * factor
            if (isNegative) -valResult else valResult
        } catch (_: Exception) {
            0.0001
        }
    }
}
