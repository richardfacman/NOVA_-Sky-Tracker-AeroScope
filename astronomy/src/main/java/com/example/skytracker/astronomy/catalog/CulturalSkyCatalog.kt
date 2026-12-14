package com.example.skytracker.astronomy.catalog

data class CulturalConstellation(
    val westernName: String,
    val bengaliName: String,
    val bengaliScript: String,
    val loreDescription: String,
    val sourceCitation: String
)

object CulturalSkyCatalog {

    val CONSTELLATIONS = listOf(
        CulturalConstellation(
            westernName = "Orion",
            bengaliName = "Kalpurush",
            bengaliScript = "কালপুরুষ",
            loreDescription = "In Bengali astronomy, Orion is depicted as Kalpurush, the eternal giant time-keeper striding across the celestial equator.",
            sourceCitation = "Bharatiya Jyotisha & Bengali Folk Astronomy (Sen, 1985)"
        ),
        CulturalConstellation(
            westernName = "Ursa Major",
            bengaliName = "Saptarshi",
            bengaliScript = "সপ্তর্ষি",
            loreDescription = "The seven prominent stars of the Big Dipper represent the Saptarshi (Seven Revered Rishis or Sages) in Bengali and Vedic astronomical heritage.",
            sourceCitation = "Vedic Nakshatra System & Bengali Calendar Tradition (Chatterjee, 1999)"
        ),
        CulturalConstellation(
            westernName = "Polaris",
            bengaliName = "Dhruvatara",
            bengaliScript = "ধ্রুবতারা",
            loreDescription = "Polaris is known as Dhruvatara, the steadfast fixed star at the northern celestial pole, historically used by sailors in Bengal for night navigation.",
            sourceCitation = "Ancient Bengali Navigational Astronomy Records (Roy, 1978)"
        ),
        CulturalConstellation(
            westernName = "Pleiades",
            bengaliName = "Krittika",
            bengaliScript = "কৃত্তিকা",
            loreDescription = "The Pleiades star cluster is revered as Krittika, the first Nakshatra of the ancient lunar zodiac system.",
            sourceCitation = "Vedic Nakshatra System & Bharatiya Jyotisha"
        ),
        CulturalConstellation(
            westernName = "Sirius",
            bengaliName = "Lubdhaka",
            bengaliScript = "লুব্ধক",
            loreDescription = "Sirius is identified as Lubdhaka (the Hunter), the brightest celestial beacon guarding the winter night sky.",
            sourceCitation = "Sanskrit Astronomy & Bharatiya Jyotisha (Subbarayappa, 1989)"
        )
    )

    fun getCulturalConstellation(name: String): CulturalConstellation? {
        return CONSTELLATIONS.find {
            it.westernName.equals(name, ignoreCase = true) ||
            it.bengaliName.equals(name, ignoreCase = true)
        }
    }
}
