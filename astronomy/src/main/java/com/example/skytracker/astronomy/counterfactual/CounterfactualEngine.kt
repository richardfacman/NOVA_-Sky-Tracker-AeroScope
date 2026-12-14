package com.example.skytracker.astronomy.counterfactual

import java.util.Locale

data class CounterfactualComparison(
    val currentScore: Int,
    val futureScore: Int,
    val minutesDelay: Int,
    val deltaScore: Int,
    val recommendation: String,
    val forecastResolutionNote: String = "Open-Meteo hourly forecast resolution (Uncertainty ±5%). Minute-level fluctuations are interpolated.",
    val timestampMs: Long = System.currentTimeMillis()
)

object CounterfactualEngine {

    fun compareVisibility(
        currentScore: Int,
        futureCloudCoverPercent: Int,
        futureMoonAltDeg: Double,
        futureMoonIlluminationPercent: Int,
        minutesDelay: Int = 40
    ): CounterfactualComparison {
        // Calculate estimated future visibility score based on forecast
        val futureCloudFactor = (100 - futureCloudCoverPercent).coerceAtLeast(0) * 0.40
        val futureMoonPenalty = if (futureMoonAltDeg <= 0) 100.0 else (100.0 - futureMoonIlluminationPercent * (futureMoonAltDeg / 90.0)).coerceAtLeast(0.0)
        val futureMoonFactor = futureMoonPenalty * 0.20
        val fixedOtherFactors = 40.0 * 0.40 // Bortle, Humidity, Darkness baseline

        val futureScore = (futureCloudFactor + futureMoonFactor + fixedOtherFactors).toInt().coerceIn(0, 100)
        val delta = futureScore - currentScore

        val recommendation = when {
            delta >= 15 -> "WAIT: Conditions improve significantly in $minutesDelay minutes (+${delta} pts)."
            delta <= -15 -> "OBSERVE NOW: Conditions deteriorate in $minutesDelay minutes (${delta} pts)."
            else -> "STABLE: Conditions remain similar over the next $minutesDelay minutes."
        }

        return CounterfactualComparison(
            currentScore = currentScore,
            futureScore = futureScore,
            minutesDelay = minutesDelay,
            deltaScore = delta,
            recommendation = recommendation
        )
    }
}
