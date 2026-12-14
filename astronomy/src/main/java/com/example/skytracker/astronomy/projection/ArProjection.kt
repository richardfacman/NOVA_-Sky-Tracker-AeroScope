package com.example.skytracker.astronomy.projection

import kotlin.math.*

data class ScreenPoint(
    val x: Float,
    val y: Float,
    val isOffScreen: Boolean
)

data class CameraFov(
    val horizontalDeg: Float = 60f,
    val verticalDeg: Float = 45f,
    val isApproximate: Boolean = true
)

object ArProjection {

    /**
     * Projects horizontal coordinates (Alt/Az) to screen pixel coordinates.
     * Returns null if object is behind the camera plane (>90° angular separation).
     */
    fun projectToScreen(
        targetAltDeg: Double,
        targetAzDeg: Double,
        trueHeadingDeg: Float,
        pitchDeg: Float,
        fov: CameraFov,
        screenWidthPx: Float,
        screenHeightPx: Float
    ): ScreenPoint? {
        // 1. Angular delta calculation with 0/360° wrap
        val deltaAzDeg = ((targetAzDeg - trueHeadingDeg + 540.0) % 360.0) - 180.0
        val deltaAltDeg = targetAltDeg - pitchDeg

        // 2. Reject objects behind camera plane (> 90° angular distance)
        val pRad = Math.toRadians(pitchDeg.toDouble())
        val tAltRad = Math.toRadians(targetAltDeg)
        val dAzRad = Math.toRadians(deltaAzDeg)

        val cosSep = sin(pRad) * sin(tAltRad) + cos(pRad) * cos(tAltRad) * cos(dAzRad)
        if (cosSep <= 0.0) {
            return null // Behind camera plane
        }

        // 3. Tangent perspective projection
        val halfFovHRad = Math.toRadians((fov.horizontalDeg / 2f).toDouble())
        val halfFovVRad = Math.toRadians((fov.verticalDeg / 2f).toDouble())

        val xNorm = tan(dAzRad) / tan(halfFovHRad)
        val yNorm = tan(Math.toRadians(deltaAltDeg)) / tan(halfFovVRad)

        val screenX = (screenWidthPx / 2f) * (1f + xNorm.toFloat())
        val screenY = (screenHeightPx / 2f) * (1f - yNorm.toFloat())

        val isOffScreen = screenX < 0 || screenX > screenWidthPx || screenY < 0 || screenY > screenHeightPx

        return ScreenPoint(screenX, screenY, isOffScreen)
    }

    /**
     * Computes candidate ray-match score (0.0 to 1.0) and probability.
     */
    fun calculateCandidateScore(
        angularSeparationDeg: Double,
        magnitude: Float,
        headingUncertaintyDeg: Float
    ): Double {
        val toleranceDeg = max(3.0, headingUncertaintyDeg.toDouble() + 3.0)
        if (angularSeparationDeg > toleranceDeg) return 0.0

        // Score decreases with angular separation and increases with brightness (lower magnitude)
        val distanceFactor = (1.0 - (angularSeparationDeg / toleranceDeg)).coerceIn(0.0, 1.0)
        val magFactor = (1.0 - (magnitude + 2.0) / 8.0).coerceIn(0.1, 1.0)

        return (distanceFactor * 0.7 + magFactor * 0.3).coerceIn(0.0, 1.0)
    }
}
