package com.example.skytracker

/**
 * Static catalog of major celestial navigation stars.
 */
object CelestialCatalog {
    val STARS = listOf(
        CelestialObject("SIRIUS", "Sirius", 101.287, -16.716, -1.46f),
        CelestialObject("POLARIS", "Polaris", 37.95, 89.26, 1.97f),
        CelestialObject("BETELGEUSE", "Betelgeuse", 88.79, 7.41, 0.42f),
        CelestialObject("RIGEL", "Rigel", 78.63, -8.20, 0.12f),
        CelestialObject("VEGA", "Vega", 279.23, 38.78, 0.03f),
        CelestialObject("ARCTURUS", "Arcturus", 213.91, 19.18, -0.04f),
        CelestialObject("CAPELLA", "Capella", 79.17, 46.00, 0.08f),
        CelestialObject("PROCYON", "Procyon", 114.82, 5.22, 0.34f),
        CelestialObject("ALDEBARAN", "Aldebaran", 68.98, 16.51, 0.85f),
        CelestialObject("ANTARES", "Antares", 247.35, -26.43, 1.06f)
    )

    val SATELLITES = listOf(
        CelestialObject("ISS", "ISS (ZARYA)", 0.0, 0.0, -1.0f, ObjectType.SATELLITE)
    )
    
    fun getById(id: String): CelestialObject {
        return STARS.find { it.id == id } 
            ?: SATELLITES.find { it.id == id } 
            ?: STARS[0]
    }
}
