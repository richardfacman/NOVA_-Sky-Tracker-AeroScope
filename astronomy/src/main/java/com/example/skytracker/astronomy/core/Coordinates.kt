package com.example.skytracker.astronomy.core

data class Equatorial(
    val raDeg: Double,  // Right Ascension (0.0 to 360.0)
    val decDeg: Double, // Declination (-90.0 to +90.0)
    val distanceAu: Double = 1.0
)

data class Horizontal(
    val altitudeDeg: Double, // Altitude above horizon (-90.0 to +90.0)
    val azimuthDeg: Double   // Azimuth from North through East (0.0 to 360.0)
)
