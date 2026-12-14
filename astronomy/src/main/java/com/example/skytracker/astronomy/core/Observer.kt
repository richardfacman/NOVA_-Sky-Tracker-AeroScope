package com.example.skytracker.astronomy.core

/**
 * Geographical observer position.
 * @param latitudeDeg Latitude in degrees (-90.0 to +90.0, positive North)
 * @param longitudeDeg Longitude in degrees (-180.0 to +180.0, positive East)
 * @param elevationMeters Elevation above sea level in meters
 */
data class Observer(
    val latitudeDeg: Double,
    val longitudeDeg: Double,
    val elevationMeters: Double = 0.0
)
