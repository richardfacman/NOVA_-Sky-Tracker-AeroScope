package com.example.skytracker.astronomy.ephemeris

import java.io.File

data class UsnoPhenData(
    val phenomenon: String, // e.g. "Rise", "Set", "Upper Transit", "Begin Civil Twilight", "End Civil Twilight"
    val timeHHMM: String    // e.g. "06:27"
)

data class UsnoDayData(
    val year: Int,
    val month: Int,
    val day: Int,
    val tzOffsetHours: Double,
    val sunData: List<UsnoPhenData>,
    val moonData: List<UsnoPhenData>
)

object UsnoRawParser {

    fun parseUsnoJsonFile(file: File): UsnoDayData? {
        if (!file.exists()) return null
        try {
            val content = file.readText()
            val sunList = mutableListOf<UsnoPhenData>()
            val moonList = mutableListOf<UsnoPhenData>()

            val sunMatch = Regex("\"sundata\"\\s*:\\s*\\[(.*?)\\]", RegexOption.DOT_MATCHES_ALL).find(content)
            if (sunMatch != null) {
                val block = sunMatch.groupValues[1]
                val itemMatches = Regex("\\{\\s*\"phen\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"time\"\\s*:\\s*\"([^\"]+)\"\\s*\\}").findAll(block)
                for (m in itemMatches) {
                    sunList.add(UsnoPhenData(m.groupValues[1], m.groupValues[2]))
                }
            }

            val moonMatch = Regex("\"moondata\"\\s*:\\s*\\[(.*?)\\]", RegexOption.DOT_MATCHES_ALL).find(content)
            if (moonMatch != null) {
                val block = moonMatch.groupValues[1]
                val itemMatches = Regex("\\{\\s*\"phen\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"time\"\\s*:\\s*\"([^\"]+)\"\\s*\\}").findAll(block)
                for (m in itemMatches) {
                    moonList.add(UsnoPhenData(m.groupValues[1], m.groupValues[2]))
                }
            }

            // Extract date from filename (e.g. dhaka_2026-12-05.json) or content
            val filenameDateMatch = Regex("(\\d{4})-(\\d{2})-(\\d{2})").find(file.name)
            val year = filenameDateMatch?.groupValues?.get(1)?.toIntOrNull() ?: 2026
            val month = filenameDateMatch?.groupValues?.get(2)?.toIntOrNull() ?: 12
            val day = filenameDateMatch?.groupValues?.get(3)?.toIntOrNull() ?: 5
            val tz = Regex("\"tz\"\\s*:\\s*([0-9.]+)").find(content)?.groupValues?.get(1)?.toDoubleOrNull() ?: 6.0

            return UsnoDayData(year, month, day, tz, sunList, moonList)
        } catch (_: Exception) {
            return null
        }
    }
}
