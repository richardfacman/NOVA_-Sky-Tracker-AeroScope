package com.example.skytracker.astronomy.ephemeris

import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.Horizontal
import java.io.File

data class HorizonsParsedRecord(
    val dateTimeUt: String,
    val icrfJ2000: Equatorial,
    val apparentOfDate: Equatorial,
    val airlessHorizontal: Horizontal
)

object JplHorizonsRawParser {

    fun parseHorizonsTextFile(file: File): List<HorizonsParsedRecord> {
        if (!file.exists()) return emptyList()

        val lines = file.readLines()
        val records = mutableListOf<HorizonsParsedRecord>()

        var inSoe = false
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed == "\$\$SOE") {
                inSoe = true
                continue
            }
            if (trimmed == "\$\$EOE") {
                inSoe = false
                break
            }

            if (inSoe && trimmed.isNotEmpty()) {
                val tokens = trimmed.split("\\s+".toRegex())
                if (tokens.size >= 7) {
                    val dateStr = "${tokens[0]} ${tokens[1]}"
                    val icrfRa = tokens[2].toDoubleOrNull() ?: continue
                    val icrfDec = tokens[3].toDoubleOrNull() ?: continue
                    val appRa = tokens[4].toDoubleOrNull() ?: continue
                    val appDec = tokens[5].toDoubleOrNull() ?: continue
                    val azi = tokens[6].toDoubleOrNull() ?: continue
                    val elev = tokens[7].toDoubleOrNull() ?: continue

                    records.add(
                        HorizonsParsedRecord(
                            dateTimeUt = dateStr,
                            icrfJ2000 = Equatorial(icrfRa, icrfDec),
                            apparentOfDate = Equatorial(appRa, appDec),
                            airlessHorizontal = Horizontal(elev, azi)
                        )
                    )
                }
            }
        }
        return records
    }
}
