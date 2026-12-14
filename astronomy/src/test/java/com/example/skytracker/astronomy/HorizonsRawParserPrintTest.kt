package com.example.skytracker.astronomy

import com.example.skytracker.astronomy.ephemeris.JplHorizonsRawParser
import org.junit.Test
import java.io.File
import java.util.Locale

class HorizonsRawParserPrintTest {

    @Test
    fun printParsedHorizonsReferenceFiles() {
        val horizonsDir = File("../docs/nova/refs/horizons")
        val files = horizonsDir.listFiles { f -> f.extension == "txt" }?.sortedBy { it.name } ?: emptyList()

        println("========================================================================================================================")
        println("PARSED RAW NASA JPL HORIZONS API TEXT RESPONSES (${files.size} FILES)")
        println("Observer Dhaka: Longitude 90.4125° E, Latitude 23.8103° N, Height 0m | APPARENT=AIRLESS")
        println("========================================================================================================================")

        for (file in files) {
            val records = JplHorizonsRawParser.parseHorizonsTextFile(file)
            println("\nFILE: ${file.name}")
            println(String.format(Locale.US, "%-20s | %-20s | %-20s | %-22s", "Date/Time (UT)", "ICRF (J2000) RA/Dec", "Apparent Of-Date RA/Dec", "Airless Alt/Az"))
            println("--------------------------------------------------------------------------------------------------------")
            for (rec in records.take(1)) {
                val j2000Str = String.format(Locale.US, "%.5f°, %.5f°", rec.icrfJ2000.raDeg, rec.icrfJ2000.decDeg)
                val ofDateStr = String.format(Locale.US, "%.5f°, %.5f°", rec.apparentOfDate.raDeg, rec.apparentOfDate.decDeg)
                val altAzStr = String.format(Locale.US, "Alt %6.2f°, Az %6.2f°", rec.airlessHorizontal.altitudeDeg, rec.airlessHorizontal.azimuthDeg)
                println(String.format(Locale.US, "%-20s | %-20s | %-20s | %-22s", rec.dateTimeUt, j2000Str, ofDateStr, altAzStr))
            }
        }
        println("========================================================================================================================")
    }
}
