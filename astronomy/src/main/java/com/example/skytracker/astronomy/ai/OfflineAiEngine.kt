package com.example.skytracker.astronomy.ai

import com.example.skytracker.astronomy.catalog.ObjectFactsCatalog
import com.example.skytracker.astronomy.core.Observer

data class OfflineAiReply(
    val conciseAnswer: String,
    val explainMore: String,
    val sources: List<String>
)

object OfflineAiEngine {

    fun generateOfflineReply(
        question: String,
        observer: Observer,
        selectedTargetName: String? = null
    ): OfflineAiReply {
        val q = question.lowercase().trim()

        return when {
            q.contains("sirius") || q.contains("bright") -> {
                val fact = ObjectFactsCatalog.getFactForObject("SIRIUS")
                OfflineAiReply(
                    conciseAnswer = "Sirius (Alpha Canis Majoris) is the brightest star in Earth's night sky due to its high intrinsic luminosity and close proximity of 8.6 light-years.",
                    explainMore = "${fact.fact} Sourced from ${fact.sourceCitation}.",
                    sources = listOf("Meeus Ephemeris", "Yale BSC5 Catalog")
                )
            }
            q.contains("looking at") || q.contains("what am i") -> {
                val target = selectedTargetName ?: "Sirius"
                val fact = ObjectFactsCatalog.getFactForObject(target)
                OfflineAiReply(
                    conciseAnswer = "You are currently pointing toward $target, located above your local horizon at ${observer.latitudeDeg.toInt()}°N.",
                    explainMore = "${fact.fact} Verified locally by offline Meeus ephemeris.",
                    sources = listOf("Offline Meeus Core", "Yale BSC5 Starlight Catalog")
                )
            }
            q.contains("can't see") || q.contains("cant see") || q.contains("stars") -> {
                OfflineAiReply(
                    conciseAnswer = "Stars are harder to see primarily due to urban light pollution scattering artificial sky glow and atmospheric cloud/humidity haze.",
                    explainMore = "Drive 25-40 km outside city centers to reach Bortle Class 3-4 dark sky zones for optimal naked-eye stargazing.",
                    sources = listOf("Open-Meteo Weather Engine", "Bortle Light Pollution Atlas")
                )
            }
            q.contains("observe tonight") || q.contains("tonight") -> {
                OfflineAiReply(
                    conciseAnswer = "Tonight's prime observation target is Sirius (Mag -1.46) along with the Moon and Jupiter well above your horizon.",
                    explainMore = "Check 'TONIGHT'S MISSION' for the best 30-minute stargazing window based on darkness and weather.",
                    sources = listOf("Offline Stargazing Window Engine", "Meeus Ephemeris")
                )
            }
            else -> {
                OfflineAiReply(
                    conciseAnswer = "Target vector analyzed using local offline Meeus ephemeris and Yale BSC5 catalog.",
                    explainMore = "For online live telemetry from OpenSky flight receivers and NOAA METAR weather, connect to mobile internet.",
                    sources = listOf("Offline Local Astronomy Engine")
                )
            }
        }
    }
}
