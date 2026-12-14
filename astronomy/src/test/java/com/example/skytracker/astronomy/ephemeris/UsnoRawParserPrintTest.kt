package com.example.skytracker.astronomy.ephemeris

import org.junit.Test
import java.io.File
import java.util.Locale

class UsnoRawParserPrintTest {

    @Test
    fun printParsedUsnoReferenceFiles() {
        val usnoDir = File("../docs/nova/refs/usno")
        val files = usnoDir.listFiles { f -> f.extension == "json" }?.sortedBy { it.name } ?: emptyList()

        println("========================================================================================================================")
        println("PARSED RAW USNO ASTRONOMICAL APPLICATIONS DEPT JSON RESPONSES (${files.size} FILES)")
        println("Locations: Dhaka (23.8103 N, 90.4125 E) & Saidpur (25.78 N, 88.89 E) | Time Zone: +6 (No DST)")
        println("========================================================================================================================")

        for (file in files) {
            val dayData = UsnoRawParser.parseUsnoJsonFile(file)
            if (dayData == null) continue

            println("\nFILE: ${file.name} | Date: ${dayData.year}-${String.format("%02d", dayData.month)}-${String.format("%02d", dayData.day)} (TZ +${dayData.tzOffsetHours.toInt()})")

            println("  SUN EVENTS:")
            for (s in dayData.sunData) {
                println(String.format(Locale.US, "    %-25s : %s", s.phenomenon, s.timeHHMM))
            }

            println("  MOON EVENTS:")
            if (dayData.moonData.isEmpty()) {
                println("    (No Moon rise/set events on this date)")
            } else {
                for (m in dayData.moonData) {
                    println(String.format(Locale.US, "    %-25s : %s", m.phenomenon, m.timeHHMM))
                }
            }
        }
        println("========================================================================================================================")
    }
}
