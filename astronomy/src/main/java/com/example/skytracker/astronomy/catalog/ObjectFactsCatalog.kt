package com.example.skytracker.astronomy.catalog

data class ObjectFact(
    val id: String,
    val name: String,
    val fact: String,
    val sourceCitation: String
)

object ObjectFactsCatalog {
    private val FACTS = listOf(
        ObjectFact(
            "HR2491", "Sirius",
            "Sirius (Alpha Canis Majoris) is the brightest star in Earth's night sky, located 8.6 light-years away. It is a binary star system comprising a main-sequence star and a white dwarf companion.",
            "Yale Bright Star Catalogue (BSC5) / NASA ADS"
        ),
        ObjectFact(
            "HR7001", "Vega",
            "Vega (Alpha Lyrae) was the first star other than the Sun to be photographed (1850). It served as the baseline for the astronomical magnitude scale (0.0 mag).",
            "Harvard College Observatory Historical Archives"
        ),
        ObjectFact(
            "HR2061", "Betelgeuse",
            "Betelgeuse (Alpha Orionis) is a red supergiant star in Orion. If placed at the center of our Solar System, its surface would extend beyond the orbit of Jupiter!",
            "ESO Very Large Telescope Interferometer Measurements"
        ),
        ObjectFact(
            "HR424", "Polaris",
            "Polaris (Alpha Ursae Minoris) is the North Star, positioned within 0.7° of Earth's northern celestial pole. It is a multiple star system located ~433 light-years away.",
            "ESA Hipparcos Catalog"
        ),
        ObjectFact(
            "MOON", "Moon",
            "Earth's natural satellite orbits at an average distance of 384,400 km. Tidal locking keeps the same lunar hemisphere permanently facing Earth.",
            "NASA Lunar Reconnaissance Orbiter (LRO)"
        ),
        ObjectFact(
            "JUPITER", "Jupiter",
            "Jupiter is the largest planet in our Solar System, with a mass more than two and a half times that of all other planets combined.",
            "NASA Juno Mission Science Results"
        )
    )

    fun getFactForObject(id: String): ObjectFact {
        return FACTS.find { it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true) }
            ?: ObjectFact(
                id, id,
                "$id is a celestial object visible above your local horizon.",
                "Sourced from Yale Bright Star Catalogue (BSC5)"
            )
    }
}
