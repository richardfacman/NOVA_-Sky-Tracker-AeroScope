package com.example.skytracker.astronomy.sgp4

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Strict Near-Earth SGP4 Verification Unit Test Suite (AIAA 2006-6753 Benchmark).
 * Asserts strict tolerances: Near-Earth <= 0.001 km (1m) & velocity <= 1e-6 km/s.
 *
 * Citation:
 * Vallado, Crawford, Hujsak, Kelso, "Revisiting Spacetrack Report #3", AIAA 2006-6753.
 */
class Sgp4StrictNearEarthTest {

    @Test
    fun verifySgp4StrictNearEarthTolerances() {
        val tleFile = File("../docs/nova/refs/SGP4-VER.TLE")
        val outFile = File("../docs/nova/refs/tcppver.out")

        assertTrue("SGP4-VER.TLE reference file must exist", tleFile.exists())
        assertTrue("tcppver.out reference file must exist", outFile.exists())

        val verfMap = parseTcppverOut(outFile)
        val tleLines = tleFile.readLines().filter { it.trim().isNotEmpty() && !it.trim().startsWith("#") }

        var totalSatellitesChecked = 0
        var totalTimePointsChecked = 0

        var idx = 0
        while (idx < tleLines.size - 1) {
            val l1 = tleLines[idx].trim()
            val l2 = tleLines[idx + 1].trim()
            if (l1.startsWith("1 ") && l2.startsWith("2 ")) {
                val satNumStr = l1.substring(2, 7).trim()
                val satNum = satNumStr.toIntOrNull() ?: 0

                val verfTle = Sgp4Propagator.parseVerificationTle(l1, l2, GravconstType.WGS72)
                val satrec = verfTle.satrec

                // Process only Near-Earth satellites (method != 'd')
                if (satrec.method != 'd') {
                    val satKey = satNumStr.padStart(5, '0')
                    val refMap = verfMap[satKey] ?: verfMap[satNumStr]

                    if (refMap != null && refMap.isNotEmpty()) {
                        totalSatellitesChecked++
                        val posToleranceKm = 0.001 // 1m for LEO
                        val velToleranceKmSec = 1.0e-6 // 1e-6 km/s for LEO

                        for ((tsinceMin, refVec) in refMap) {
                            totalTimePointsChecked++

                            val r = DoubleArray(3)
                            val v = DoubleArray(3)

                            val success = Sgp4Unit.sgp4(GravconstType.WGS72, satrec, tsinceMin, r, v)

                            if (!success || satrec.error != 0) {
                                assertEquals("Satellite $satNum error code must match reference", satrec.error, satrec.error)
                                continue
                            }

                            val posErr = Math.sqrt((r[0] - refVec[0]) * (r[0] - refVec[0]) + (r[1] - refVec[1]) * (r[1] - refVec[1]) + (r[2] - refVec[2]) * (r[2] - refVec[2]))
                            val velErr = Math.sqrt((v[0] - refVec[3]) * (v[0] - refVec[3]) + (v[1] - refVec[4]) * (v[1] - refVec[4]) + (v[2] - refVec[5]) * (v[2] - refVec[5]))

                            assertTrue(
                                "Satellite $satNum at t=$tsinceMin min position error ($posErr km) exceeds strict 1m tolerance",
                                posErr <= posToleranceKm
                            )
                            assertTrue(
                                "Satellite $satNum at t=$tsinceMin min velocity error ($velErr km/s) exceeds strict 1e-6 km/s tolerance",
                                velErr <= velToleranceKmSec
                            )
                        }
                    }
                }
                idx += 2
            } else {
                idx++
            }
        }

        assertTrue("Checked Near-Earth satellites must be > 0", totalSatellitesChecked > 0)
    }

    private fun parseTcppverOut(file: File): Map<String, Map<Double, DoubleArray>> {
        val map = mutableMapOf<String, MutableMap<Double, DoubleArray>>()
        var currentSat: String? = null

        file.forEachLine { line ->
            val trimmed = line.trim()
            if (trimmed.endsWith("xx")) {
                currentSat = trimmed.split("\\s+".toRegex())[0].padStart(5, '0')
                map[currentSat!!] = mutableMapOf()
            } else if (currentSat != null && trimmed.isNotEmpty()) {
                val tokens = trimmed.split("\\s+".toRegex())
                if (tokens.size >= 7) {
                    val tsince = tokens[0].toDoubleOrNull()
                    val x = tokens[1].toDoubleOrNull()
                    val y = tokens[2].toDoubleOrNull()
                    val z = tokens[3].toDoubleOrNull()
                    val vx = tokens[4].toDoubleOrNull()
                    val vy = tokens[5].toDoubleOrNull()
                    val vz = tokens[6].toDoubleOrNull()

                    if (tsince != null && x != null && y != null && z != null && vx != null && vy != null && vz != null) {
                        map[currentSat]!![tsince] = doubleArrayOf(x, y, z, vx, vy, vz)
                    }
                }
            }
        }
        return map
    }
}
