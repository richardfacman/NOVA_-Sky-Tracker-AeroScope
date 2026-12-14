package com.example.skytracker.astronomy.sgp4

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale
import kotlin.math.max
import kotlin.math.sqrt

class Sgp4NearEarthFullTableTest {

    @Test
    fun printFullNearEarthSatelliteVerificationTable() {
        val tleFile = File("../docs/nova/refs/SGP4-VER.TLE")
        val outFile = File("../docs/nova/refs/tcppver.out")

        assertTrue(tleFile.exists())
        assertTrue(outFile.exists())

        val verfMap = parseTcppverOut(outFile)
        val tleLines = tleFile.readLines().filter { it.trim().isNotEmpty() && !it.trim().startsWith("#") }

        val results = mutableListOf<String>()
        var nearEarthCount = 0

        var idx = 0
        while (idx < tleLines.size - 1) {
            val l1 = tleLines[idx].trim()
            val l2 = tleLines[idx + 1].trim()
            if (l1.startsWith("1 ") && l2.startsWith("2 ")) {
                val satNumStr = l1.substring(2, 7).trim()
                val satNum = satNumStr.toIntOrNull() ?: 0

                val verfTle = Sgp4Propagator.parseVerificationTle(l1, l2, GravconstType.WGS72)
                val satrec = verfTle.satrec

                if (satrec.method != 'd') {
                    nearEarthCount++
                    val satKey = satNumStr.padStart(5, '0')
                    val refMap = verfMap[satKey] ?: verfMap[satNumStr]

                    if (refMap != null) {
                        var maxPosErrKm = 0.0
                        var maxVelErrKmSec = 0.0
                        var pointsCompared = 0

                        for ((tsinceMin, refVec) in refMap) {
                            pointsCompared++
                            val r = DoubleArray(3)
                            val v = DoubleArray(3)

                            val success = Sgp4Unit.sgp4(GravconstType.WGS72, satrec, tsinceMin, r, v)
                            if (!success || satrec.error != 0) continue

                            val posErr = sqrt((r[0] - refVec[0]) * (r[0] - refVec[0]) + (r[1] - refVec[1]) * (r[1] - refVec[1]) + (r[2] - refVec[2]) * (r[2] - refVec[2]))
                            val velErr = sqrt((v[0] - refVec[3]) * (v[0] - refVec[3]) + (v[1] - refVec[4]) * (v[1] - refVec[4]) + (v[2] - refVec[5]) * (v[2] - refVec[5]))

                            maxPosErrKm = max(maxPosErrKm, posErr)
                            maxVelErrKmSec = max(maxVelErrKmSec, velErr)
                        }

                        val passed = maxPosErrKm <= 0.001 && maxVelErrKmSec <= 1.0e-6
                        results.add(String.format(
                            Locale.US,
                            "%-10s | %-12s | %-8d | %18.8f | %18.8f | %-10s",
                            satNumStr,
                            "NEAR-EARTH",
                            pointsCompared,
                            maxPosErrKm,
                            maxVelErrKmSec,
                            if (passed) "PASSED" else "FAIL"
                        ))
                    }
                }
                idx += 2
            } else {
                idx++
            }
        }

        println("========================================================================================================================")
        println("NOVA SGP4 NEAR-EARTH STRICT VERIFICATION TABLE (AIAA 2006-6753 BENCHMARK)")
        println("Strict Near-Earth Tolerances: Position <= 0.001 km (1m) & Velocity <= 1e-6 km/s")
        println("========================================================================================================================")
        println(String.format(Locale.US, "%-10s | %-12s | %-8s | %-18s | %-18s | %-10s", "NORAD ID", "ORBIT TYPE", "POINTS", "MAX POS ERR (KM)", "MAX VEL ERR (KM/S)", "STATUS"))
        println("------------------------------------------------------------------------------------------------------------------------")
        results.forEach { println(it) }
        println("========================================================================================================================")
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
