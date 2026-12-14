package com.example.skytracker.astronomy.visibility

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.provider.LightPollutionData
import com.example.skytracker.astronomy.provider.WeatherData
import kotlin.math.max
import kotlin.math.min

data class FactorBreakdown(
    val factorName: String,
    val valueDisplay: String,
    val sourceName: String,
    val scoreImpactPoints: Double
)

data class VisibilityScoreResult(
    val score: Int, // 0 to 100
    val qualifierLabel: String, // EXCELLENT, GOOD, FAIR, POOR, OBSCURED
    val isPartial: Boolean,
    val factorBreakdowns: List<FactorBreakdown>,
    val plainLanguageExplanation: String,
    val suggestedDarkerAreaNote: String?
)

data class StargazingWindow(
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val averageScore: Int,
    val summaryNote: String
)

object SkyVisibilityEngine {

    /**
     * Computes Sky Visibility Score (0-100) and factor breakdown based on FORMULAS.md Section 9.
     */
    fun calculateVisibilityScore(
        observer: Observer,
        julianDate: JulianDate,
        weather: WeatherData?,
        lightPollution: LightPollutionData?
    ): VisibilityScoreResult {
        var totalWeight = 0.0
        var totalWeightedScore = 0.0
        var missingFactorCount = 0
        val breakdowns = mutableListOf<FactorBreakdown>()

        // 1. Cloud Cover (Weight = 0.40)
        if (weather != null && weather.cloudCoverPercent != null) {
            val weight = 0.40
            val cloud = weather.cloudCoverPercent.coerceIn(0, 100)
            val score = max(0.0, 100.0 - cloud)
            totalWeight += weight
            totalWeightedScore += weight * score
            breakdowns.add(FactorBreakdown("Cloud Cover", "$cloud%", "Open-Meteo Weather API", score * weight))
        } else {
            missingFactorCount++
            breakdowns.add(FactorBreakdown("Cloud Cover", "UNAVAILABLE", "Offline/No Data", 0.0))
        }

        // 2. Moon Interference (Weight = 0.20)
        val moonEq = AstroEngine.calculateMoonPosition(julianDate, observer)
        val moonH = AstroEngine.equatorialToHorizontal(moonEq, observer, julianDate)
        val moonPhase = AstroEngine.calculateMoonPhaseDetails(julianDate)
        val weightMoon = 0.20
        val scoreMoon = if (moonH.altitudeDeg <= 0) {
            100.0
        } else {
            max(0.0, 100.0 - (moonPhase.illuminatedPercent * (moonH.altitudeDeg / 90.0)))
        }
        totalWeight += weightMoon
        totalWeightedScore += weightMoon * scoreMoon
        breakdowns.add(
            FactorBreakdown(
                "Moon Glow",
                if (moonH.altitudeDeg <= 0) "Moon Below Horizon" else "Moon Alt ${moonH.altitudeDeg.toInt()}° (${moonPhase.illuminatedPercent}% Illum)",
                "Meeus Lunar Ephemeris",
                scoreMoon * weightMoon
            )
        )

        // 3. Light Pollution / Bortle (Weight = 0.15)
        if (lightPollution != null) {
            val weightBortle = 0.15
            val bortle = lightPollution.bortleClass.coerceIn(1, 9)
            val scoreBortle = max(0.0, 100.0 - (bortle - 1) * 12.5)
            totalWeight += weightBortle
            totalWeightedScore += weightBortle * scoreBortle
            breakdowns.add(FactorBreakdown("Light Pollution", "Bortle Class $bortle", "Local Atlas Dataset", scoreBortle * weightBortle))
        } else {
            missingFactorCount++
            breakdowns.add(FactorBreakdown("Light Pollution", "UNKNOWN (User can specify)", "No Location Atlas", 0.0))
        }

        // 4. Visibility Distance (Weight = 0.10)
        if (weather != null && weather.visibilityMeters != null) {
            val weightVis = 0.10
            val visM = weather.visibilityMeters
            val scoreVis = min(100.0, (visM / 10000.0) * 100.0)
            totalWeight += weightVis
            totalWeightedScore += weightVis * scoreVis
            breakdowns.add(FactorBreakdown("Visibility Distance", "${visM / 1000} km", "Open-Meteo Weather API", scoreVis * weightVis))
        } else {
            missingFactorCount++
            breakdowns.add(FactorBreakdown("Visibility Distance", "UNAVAILABLE", "Offline/No Data", 0.0))
        }

        // 5. Relative Humidity (Weight = 0.10)
        if (weather != null && weather.relativeHumidityPercent != null) {
            val weightHum = 0.10
            val hum = weather.relativeHumidityPercent.coerceIn(0, 100)
            val scoreHum = max(0.0, 100.0 - hum)
            totalWeight += weightHum
            totalWeightedScore += weightHum * scoreHum
            breakdowns.add(FactorBreakdown("Humidity", "$hum%", "Open-Meteo Weather API", scoreHum * weightHum))
        } else {
            missingFactorCount++
            breakdowns.add(FactorBreakdown("Humidity", "UNAVAILABLE", "Offline/No Data", 0.0))
        }

        // 6. Astronomical Darkness (Weight = 0.05)
        val sunEq = AstroEngine.calculateSunPosition(julianDate)
        val sunH = AstroEngine.equatorialToHorizontal(sunEq, observer, julianDate)
        val weightDark = 0.05
        val scoreDark = when {
            sunH.altitudeDeg <= -18.0 -> 100.0
            sunH.altitudeDeg <= 0.0 -> max(0.0, (-sunH.altitudeDeg / 18.0) * 100.0)
            else -> 0.0
        }
        totalWeight += weightDark
        totalWeightedScore += weightDark * scoreDark
        breakdowns.add(
            FactorBreakdown(
                "Astronomical Darkness",
                if (sunH.altitudeDeg <= -18.0) "Full Astro Darkness" else "Sun Alt ${sunH.altitudeDeg.toInt()}°",
                "Meeus Solar Ephemeris",
                scoreDark * weightDark
            )
        )

        val finalScore = if (totalWeight > 0.0) (totalWeightedScore / totalWeight).toInt().coerceIn(0, 100) else 0
        val isPartial = missingFactorCount > 0

        val qualifier = when {
            finalScore >= 80 -> "EXCELLENT"
            finalScore >= 60 -> "GOOD"
            finalScore >= 40 -> "FAIR"
            finalScore >= 20 -> "POOR"
            else -> "OBSCURED"
        }

        val explanation = buildPlainLanguageExplanation(finalScore, weather, moonH.altitudeDeg > 0, lightPollution?.bortleClass)
        val darkerNote = if (lightPollution != null && lightPollution.bortleClass >= 5) {
            "Tip: Drive 25-40 km outside city centers to reach Bortle Class 3-4 dark sky zones."
        } else null

        return VisibilityScoreResult(
            score = finalScore,
            qualifierLabel = if (isPartial) "$qualifier (Partial Score)" else qualifier,
            isPartial = isPartial,
            factorBreakdowns = breakdowns,
            plainLanguageExplanation = explanation,
            suggestedDarkerAreaNote = darkerNote
        )
    }

    /**
     * Sliding-window algorithm over night hours finding the best 30-minute stargazing window.
     */
    fun findBest30MinWindow(
        observer: Observer,
        startNightMillis: Long,
        endNightMillis: Long,
        weather: WeatherData?,
        lightPollution: LightPollutionData?
    ): StargazingWindow {
        val windowDurationMs = 30 * 60 * 1000L
        val stepMs = 15 * 60 * 1000L

        var bestStart = startNightMillis
        var maxAvgScore = -1

        var currentStart = startNightMillis
        while (currentStart + windowDurationMs <= endNightMillis) {
            val midJd = JulianDate.fromEpochMillis(currentStart + windowDurationMs / 2)
            val scoreRes = calculateVisibilityScore(observer, midJd, weather, lightPollution)

            if (scoreRes.score > maxAvgScore) {
                maxAvgScore = scoreRes.score
                bestStart = currentStart
            }

            currentStart += stepMs
        }

        return StargazingWindow(
            startTimeMillis = bestStart,
            endTimeMillis = bestStart + windowDurationMs,
            averageScore = max(0, maxAvgScore),
            summaryNote = "Optimal 30-minute stargazing window based on darkness and weather factors."
        )
    }

    private fun buildPlainLanguageExplanation(
        score: Int,
        weather: WeatherData?,
        isMoonUp: Boolean,
        bortle: Int?
    ): String {
        val reasons = mutableListOf<String>()
        if (weather?.cloudCoverPercent != null && weather.cloudCoverPercent > 30) {
            reasons.add("cloud cover (${weather.cloudCoverPercent}%) obscures direct starlight")
        }
        if (isMoonUp) {
            reasons.add("lunar glare brightens sky background contrast")
        }
        if (bortle != null && bortle >= 5) {
            reasons.add("urban light pollution scatters artificial glow across lower atmosphere")
        }

        return if (reasons.isEmpty()) {
            "Optically clear atmosphere with minimal light pollution and low sky glow."
        } else {
            "Stars are harder to see tonight primarily because " + reasons.joinToString(", and ") + "."
        }
    }
}
