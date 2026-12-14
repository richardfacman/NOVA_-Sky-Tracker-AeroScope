package com.example.skytracker.astronomy.skymeter

import java.util.Locale

data class SkyDarknessMeasurement(
    val meanLuminanceRgb: Double, // 0..255
    val relativeDarknessIndex: Double, // 0.0 (bright city) to 10.0 (pristine dark sky)
    val estimatedBortleRange: String, // e.g. "Bortle 3-5 (Uncertainty ±1.5)"
    val uncertaintyNote: String = "Relative darkness index derived from camera ROI luminance. Phone auto-exposure and sensor gain vary. Not an absolute SQM calibration.",
    val timestampMs: Long = System.currentTimeMillis()
)

object SkyMeterEngine {

    /**
     * Computes relative Sky Darkness Index (0..10) from Region-Of-Interest (ROI) luminance pixel array.
     */
    fun analyzeSkyLuminance(pixelLuminanceValues: IntArray): SkyDarknessMeasurement {
        if (pixelLuminanceValues.isEmpty()) {
            return SkyDarknessMeasurement(0.0, 0.0, "Bortle 8-9 (Uncertainty ±1.5)")
        }

        val sum = pixelLuminanceValues.sumOf { it.toDouble() }
        val meanLum = sum / pixelLuminanceValues.size // 0..255

        // Relative darkness index: lum=255 -> 0.0, lum=0 -> 10.0
        val darknessIndex = ((255.0 - meanLum) / 255.0 * 10.0).coerceIn(0.0, 10.0)

        // Estimated Bortle Range with stated uncertainty (+/- 1.5)
        val estimatedBortle = when {
            darknessIndex >= 8.5 -> "Bortle 1-2 (Pristine Dark Sky, ±1.5)"
            darknessIndex >= 6.5 -> "Bortle 3-4 (Rural/Suburban Transition, ±1.5)"
            darknessIndex >= 4.0 -> "Bortle 5-6 (Suburban Sky, ±1.5)"
            else -> "Bortle 7-9 (Urban / City Center, ±1.5)"
        }

        return SkyDarknessMeasurement(
            meanLuminanceRgb = meanLum,
            relativeDarknessIndex = darknessIndex,
            estimatedBortleRange = estimatedBortle
        )
    }
}
