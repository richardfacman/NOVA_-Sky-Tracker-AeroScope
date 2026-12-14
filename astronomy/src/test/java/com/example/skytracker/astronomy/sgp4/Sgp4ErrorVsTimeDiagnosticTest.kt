package com.example.skytracker.astronomy.sgp4

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale
import kotlin.math.sqrt

class Sgp4ErrorVsTimeDiagnosticTest {

    @Test
    fun printErrorVsTimeTableForSelectedSatellites() {
        val tleFile = File("../docs/nova/refs/SGP4-VER.TLE")
        val outFile = File("../docs/nova/refs/tcppver.out")

        assertTrue(tleFile.exists())
        assertTrue(outFile.exists())

        val verfMap = parseTcppverOut(outFile)
        val tleLines = tleFile.readLines().filter { it.trim().isNotEmpty() && !it.trim().startsWith("#") }

        val targetSatellites = listOf("00005", "06251", "88888", "28872")

        var idx = 0
        while (idx < tleLines.size - 1) {
            val l1 = tleLines[idx].trim()
            val l2 = tleLines[idx + 1].trim()
            if (l1.startsWith("1 ") && l2.startsWith("2 ")) {
                val satNumStr = l1.substring(2, 7).trim()
                if (targetSatellites.contains(satNumStr) || targetSatellites.contains(satNumStr.padStart(5, '0'))) {
                    val verfTle = Sgp4Propagator.parseVerificationTle(l1, l2, GravconstType.WGS72)
                    val satrec = verfTle.satrec
                    val satKey = satNumStr.padStart(5, '0')
                    val refMap = verfMap[satKey] ?: verfMap[satNumStr]

                    println("\n========================================================================================================================")
                    println("SATELLITE $satNumStr ERROR VERSUS TIME TABLE")
                    println("========================================================================================================================")
                    println(String.format(Locale.US, "%-12s | %-32s | %-32s | %-15s", "TSINCE (MIN)", "REFERENCE POS (X,Y,Z) [KM]", "ENGINE POS (X,Y,Z) [KM]", "POS ERROR (KM)"))
                    println("------------------------------------------------------------------------------------------------------------------------")

                    if (refMap != null) {
                        for ((tsinceMin, refVec) in refMap) {
                            val r = DoubleArray(3)
                            val v = DoubleArray(3)

                            Sgp4Unit.sgp4(GravconstType.WGS72, satrec, tsinceMin, r, v)

                            val posErr = sqrt((r[0] - refVec[0]) * (r[0] - refVec[0]) + (r[1] - refVec[1]) * (r[1] - refVec[1]) + (r[2] - refVec[2]) * (r[2] - refVec[2]))

                            println(String.format(
                                Locale.US,
                                "%-12.2f | [%9.2f, %9.2f, %9.2f] | [%9.2f, %9.2f, %9.2f] | %15.6f",
                                tsinceMin,
                                refVec[0], refVec[1], refVec[2],
                                r[0], r[1], r[2],
                                posErr
                            ))
                        }
                    }
                }
                idx += 2
            } else {
                idx++
            }
        }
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
