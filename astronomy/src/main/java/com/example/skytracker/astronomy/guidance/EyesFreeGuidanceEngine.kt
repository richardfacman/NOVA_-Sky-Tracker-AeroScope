package com.example.skytracker.astronomy.guidance

import java.util.Locale
import kotlin.math.abs

data class AngularGuidanceError(
    val azimuthErrorDeg: Double, // Positive = Turn Right, Negative = Turn Left
    val altitudeErrorDeg: Double, // Positive = Tilt Up, Negative = Tilt Down
    val totalAngularErrorDeg: Double,
    val isOnTarget: Boolean,
    val stereoPan: Float, // -1.0 (Full Left) to +1.0 (Full Right)
    val tonePitchHz: Float, // 440 Hz (far) to 880 Hz (close)
    val talkBackAnnouncement: String
)

object EyesFreeGuidanceEngine {

    const val ON_TARGET_THRESHOLD_DEG = 2.0

    /**
     * Calculates signed angular errors and audio/talkback guidance feedback.
     */
    fun calculateGuidance(
        targetAzimuthDeg: Double,
        targetAltitudeDeg: Double,
        phoneHeadingDeg: Float,
        phonePitchDeg: Float
    ): AngularGuidanceError {
        // Calculate signed azimuth error (-180 to +180)
        var azError = targetAzimuthDeg - phoneHeadingDeg.toDouble()
        while (azError > 180.0) azError -= 360.0
        while (azError < -180.0) azError += 360.0

        val altError = targetAltitudeDeg - phonePitchDeg.toDouble()
        val totalError = abs(azError) + abs(altError)
        val isOnTarget = totalError <= ON_TARGET_THRESHOLD_DEG

        // Stereo pan (-1.0 left to +1.0 right)
        val pan = (azError / 45.0).coerceIn(-1.0, 1.0).toFloat()

        // Pitch frequency (440 Hz far -> 880 Hz close)
        val pitch = (880.0 - (totalError.coerceIn(0.0, 90.0) / 90.0) * 440.0).toFloat()

        // TalkBack announcement string
        val announcement = if (isOnTarget) {
            "On Target!"
        } else {
            val azDir = if (azError > 0) "right" else "left"
            val altDir = if (altError > 0) "up" else "down"
            "Target ${abs(azError.toInt())} degrees $azDir, ${abs(altError.toInt())} $altDir"
        }

        return AngularGuidanceError(
            azimuthErrorDeg = azError,
            altitudeErrorDeg = altError,
            totalAngularErrorDeg = totalError,
            isOnTarget = isOnTarget,
            stereoPan = pan,
            tonePitchHz = pitch,
            talkBackAnnouncement = announcement
        )
    }
}
