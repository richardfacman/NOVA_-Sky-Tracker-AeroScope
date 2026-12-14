package com.example.skytracker.astronomy.ephemeris

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.events.CelestialEvents
import org.junit.Test
import java.io.File
import java.time.ZoneOffset
import java.util.Locale
import kotlin.math.abs

class UsnoRiseSetAccuracyPrintTest {

    private val dhakaObs = Observer(23.8103, 90.4125, 0.0)
    private val saidpurObs = Observer(25.78, 88.89, 0.0)

    @Test
    fun printUsnoRiseSetErrorTable() {
        val usnoDir = File("../docs/nova/refs/usno")
        val files = usnoDir.listFiles { f -> f.extension == "json" }?.sortedBy { it.name } ?: emptyList()

        println("========================================================================================================================")
        println("NOVA CELESTIAL EVENTS BENCHMARK ERROR TABLE AGAINST RAW USNO API RESPONSES")
        println("Target Tolerance: 2.0 minutes | USNO Time Zone: UTC+6 (No DST)")
        println("Definitions: Sun h0 = -0.833° (Upper limb + 34' refraction), Moon h0 = +0.125° (Upper limb + Parallax)")
        println("========================================================================================================================")
        println(String.format(Locale.US, "%-22s | %-12s | %-12s | %-12s | %-12s | %-10s", "FILE (LOCATION & DATE)", "EVENT", "CALC LOCAL", "USNO LOCAL", "DIFF (MINS)", "STATUS"))
        println("------------------------------------------------------------------------------------------------------------------------")

        for (file in files) {
            val day = UsnoRawParser.parseUsnoJsonFile(file) ?: continue
            val observer = if (file.name.startsWith("dhaka")) dhakaObs else saidpurObs
            val targetJd = JulianDate.fromUtc(day.year, day.month, day.day, 12, 0, 0.0)

            val sunEvents = CelestialEvents.calculateSunEvents(targetJd, observer)
            val moonEvents = CelestialEvents.calculateMoonEvents(targetJd, observer)

            val sunEventsMap = mapOf(
                "Sun Rise" to (sunEvents.riseInstant to day.sunData.find { it.phenomenon == "Rise" }?.timeHHMM),
                "Sun Set" to (sunEvents.setInstant to day.sunData.find { it.phenomenon == "Set" }?.timeHHMM),
                "Sun Transit" to (sunEvents.transitInstant to day.sunData.find { it.phenomenon == "Upper Transit" }?.timeHHMM)
            )

            for ((evtName, pair) in sunEventsMap) {
                val (calcInst, usnoTimeStr) = pair
                if (usnoTimeStr != null && calcInst != null) {
                    val calcLocalSec = calcInst.atZone(ZoneOffset.ofHours(6)).toLocalTime().toSecondOfDay()
                    val usnoParts = usnoTimeStr.split(":")
                    val usnoLocalSec = (usnoParts[0].toInt() * 3600) + (usnoParts[1].toInt() * 60)

                    var diffMins = abs(calcLocalSec - usnoLocalSec) / 60.0
                    if (diffMins > 720.0) diffMins = 1440.0 - diffMins

                    val status = if (diffMins <= 2.0) "PASSED" else "FAIL (>2m)"
                    val calcTimeStr = String.format("%02d:%02d", calcLocalSec / 3600, (calcLocalSec % 3600) / 60)

                    println(String.format(
                        Locale.US,
                        "%-22s | %-12s | %-12s | %-12s | %10.2f m | %-10s",
                        file.nameWithoutExtension,
                        evtName,
                        calcTimeStr,
                        usnoTimeStr,
                        diffMins,
                        status
                    ))
                }
            }

            val moonEventsMap = mapOf(
                "Moon Rise" to (moonEvents.riseInstant to day.moonData.find { it.phenomenon == "Rise" }?.timeHHMM),
                "Moon Set" to (moonEvents.setInstant to day.moonData.find { it.phenomenon == "Set" }?.timeHHMM),
                "Moon Transit" to (moonEvents.transitInstant to day.moonData.find { it.phenomenon == "Upper Transit" }?.timeHHMM)
            )

            for ((evtName, pair) in moonEventsMap) {
                val (calcInst, usnoTimeStr) = pair
                if (usnoTimeStr == null) {
                    println(String.format(
                        Locale.US,
                        "%-22s | %-12s | %-12s | %-12s | %10s   | %-10s",
                        file.nameWithoutExtension,
                        evtName,
                        "N/A",
                        "ABSENT",
                        "-",
                        "PASSED (ABSENT)"
                    ))
                } else if (calcInst != null) {
                    val calcLocalSec = calcInst.atZone(ZoneOffset.ofHours(6)).toLocalTime().toSecondOfDay()
                    val usnoParts = usnoTimeStr.split(":")
                    val usnoLocalSec = (usnoParts[0].toInt() * 3600) + (usnoParts[1].toInt() * 60)

                    var diffMins = abs(calcLocalSec - usnoLocalSec) / 60.0
                    if (diffMins > 720.0) diffMins = 1440.0 - diffMins

                    val status = if (diffMins <= 2.0) "PASSED" else "FAIL (>2m)"
                    val calcTimeStr = String.format("%02d:%02d", calcLocalSec / 3600, (calcLocalSec % 3600) / 60)

                    println(String.format(
                        Locale.US,
                        "%-22s | %-12s | %-12s | %-12s | %10.2f m | %-10s",
                        file.nameWithoutExtension,
                        evtName,
                        calcTimeStr,
                        usnoTimeStr,
                        diffMins,
                        status
                    ))
                }
            }
        }
        println("========================================================================================================================")
    }
}
