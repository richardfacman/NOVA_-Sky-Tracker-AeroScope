package com.example.skytracker.astronomy.core

import kotlin.math.tan

object Refraction {
    /**
     * Saemundsson (1986) atmospheric refraction formula.
     * Converts true altitude to apparent altitude in degrees.
     * @param trueAltitudeDeg True geometric altitude in degrees
     * @param pressureMbar Atmospheric pressure in mbar (default 1010.0)
     * @param tempC Temperature in Celsius (default 10.0)
     * @return Refraction correction in degrees
     */
    fun saemundssonCorrectionDeg(
        trueAltitudeDeg: Double,
        pressureMbar: Double = 1010.0,
        tempC: Double = 10.0
    ): Double {
        if (trueAltitudeDeg < -5.0) return 0.0
        val h = trueAltitudeDeg.coerceAtLeast(-1.0)
        val argumentDeg = h + (10.3 / (h + 5.11))
        val argumentRad = Math.toRadians(argumentDeg)
        val rArcmin = (1.02 / tan(argumentRad)) * (pressureMbar / 1010.0) * (283.0 / (273.0 + tempC))
        return (rArcmin / 60.0).coerceAtLeast(0.0)
    }

    fun applyRefraction(trueAltitudeDeg: Double): Double {
        return trueAltitudeDeg + saemundssonCorrectionDeg(trueAltitudeDeg)
    }
}
