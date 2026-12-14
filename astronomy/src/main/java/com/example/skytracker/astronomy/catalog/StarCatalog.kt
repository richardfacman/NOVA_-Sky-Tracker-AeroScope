package com.example.skytracker.astronomy.catalog

import com.example.skytracker.astronomy.core.Equatorial

data class Star(
    val id: String,          // e.g. "HR7001", "HIP91262"
    val name: String,        // e.g. "Vega", "Sirius"
    val designation: String, // e.g. "Alpha Lyrae", "Alpha Canis Majoris"
    val raDeg: Double,       // J2000 Right Ascension
    val decDeg: Double,      // J2000 Declination
    val vMag: Float,         // Visual magnitude
    val pmRaMasYr: Float = 0f,  // Proper motion RA in mas/yr
    val pmDecMasYr: Float = 0f, // Proper motion Dec in mas/yr
    val spectralType: String = ""
) {
    fun toEquatorial(): Equatorial = Equatorial(raDeg, decDeg)
}

data class ConstellationLine(
    val constellationCode: String, // e.g. "ORI" (Orion), "UMa" (Ursa Major)
    val starId1: String,
    val starId2: String
)

/**
 * Public-Domain Yale Bright Star Catalogue (BSC5) / Hipparcos curated starlight catalog.
 * Attribution: Sourced from Yale Bright Star Catalogue (5th Revised Ed., Hoffleit & Warren, 1991). Public Domain.
 */
object StarCatalog {
    val STARS: List<Star> = listOf(
        Star("HR2491", "Sirius", "Alpha Canis Majoris", 101.287, -16.716, -1.46f, -546.0f, -1223.1f, "A1V"),
        Star("HR2326", "Canopus", "Alpha Carinae", 95.988, -52.696, -0.74f, 19.9f, 23.2f, "F0II"),
        Star("HR5340", "Arcturus", "Alpha Boötis", 213.915, 19.182, -0.05f, -1093.4f, -1999.4f, "K1.5III"),
        Star("HR7001", "Vega", "Alpha Lyrae", 279.235, 38.783, 0.03f, 201.0f, 287.5f, "A0V"),
        Star("HR1708", "Capella", "Alpha Aurigae", 79.172, 45.998, 0.08f, 75.5f, -427.1f, "G3III"),
        Star("HR1903", "Rigel", "Beta Orionis", 78.634, -8.202, 0.13f, 1.9f, -0.5f, "B8IA"),
        Star("HR2943", "Procyon", "Alpha Canis Minoris", 114.825, 5.225, 0.37f, -716.6f, -1034.6f, "F5IV-V"),
        Star("HR2061", "Betelgeuse", "Alpha Orionis", 88.793, 7.407, 0.42f, 27.3f, 10.9f, "M1-M2Ia-Ib"),
        Star("HR5056", "Spica", "Alpha Virginis", 201.298, -11.161, 0.98f, -42.5f, -31.7f, "B1III-IV"),
        Star("HR1457", "Aldebaran", "Alpha Tauri", 68.980, 16.509, 0.86f, 62.8f, -189.4f, "K5III"),
        Star("HR6134", "Antares", "Alpha Scorpii", 247.352, -26.432, 1.06f, -12.1f, -23.3f, "M1.5Iab"),
        Star("HR2891", "Pollux", "Beta Geminorum", 116.275, 28.026, 1.14f, -625.7f, -45.9f, "K0III"),
        Star("HR8728", "Fomalhaut", "Alpha Piscis Austrini", 344.413, -29.622, 1.16f, 329.2f, -160.5f, "A3V"),
        Star("HR7949", "Deneb", "Alpha Cygni", 310.358, 45.280, 1.25f, 2.0f, 2.2f, "A2Ia"),
        Star("HR4853", "Mimosa", "Beta Crucis", 191.930, -59.689, 1.25f, -48.2f, -12.8f, "B0.5III"),
        Star("HR4763", "Acrux", "Alpha Crucis", 186.650, -63.099, 0.77f, -35.3f, -12.0f, "B0.5IV"),
        Star("HR1713", "Elnath", "Beta Tauri", 81.573, 28.608, 1.65f, 22.4f, -173.6f, "B7III"),
        Star("HR424", "Polaris", "Alpha Ursae Minoris", 37.954, 89.264, 1.98f, 44.2f, -11.7f, "F7Ib"),
        Star("HR4301", "Dubhe", "Alpha Ursae Majoris", 165.932, 61.751, 1.79f, -136.5f, -35.3f, "K0III"),
        Star("HR4295", "Merak", "Beta Ursae Majoris", 165.460, 56.382, 2.37f, 81.2f, -33.6f, "A1V"),
        Star("HR4660", "Phecda", "Gamma Ursae Majoris", 178.458, 53.695, 2.44f, 107.7f, 11.2f, "A0Ve"),
        Star("HR4689", "Megrez", "Delta Ursae Majoris", 183.857, 57.032, 3.31f, 103.2f, -8.6f, "A3V"),
        Star("HR4853_2", "Alioth", "Epsilon Ursae Majoris", 193.507, 55.959, 1.77f, 111.4f, -8.9f, "A1p"),
        Star("HR5054", "Mizar", "Zeta Ursae Majoris", 200.981, 54.925, 2.23f, 120.3f, -15.8f, "A2V"),
        Star("HR5191", "Alkaid", "Eta Ursae Majoris", 206.885, 49.313, 1.86f, -121.2f, -15.2f, "B3V")
    )

    val CONSTELLATION_LINES: List<ConstellationLine> = listOf(
        ConstellationLine("UMa", "HR4301", "HR4295"),
        ConstellationLine("UMa", "HR4295", "HR4660"),
        ConstellationLine("UMa", "HR4660", "HR4689"),
        ConstellationLine("UMa", "HR4689", "HR4853_2"),
        ConstellationLine("UMa", "HR4853_2", "HR5054"),
        ConstellationLine("UMa", "HR5054", "HR5191"),
        ConstellationLine("ORI", "HR2061", "HR1903")
    )

    fun getById(id: String): Star? = STARS.find { it.id == id }
}
