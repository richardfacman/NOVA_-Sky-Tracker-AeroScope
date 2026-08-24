package com.example.skytracker

import kotlin.math.*

/**
 * Handles navigation waypoints and ground orientation math.
 */
data class Waypoint(
    val name: String,
    val lat: Double,
    val lon: Double,
    val timestamp: Long = System.currentTimeMillis()
)

object WaypointManager {
    private val waypoints = mutableListOf<Waypoint>()

    fun saveWaypoint(name: String, lat: Double, lon: Double) {
        waypoints.add(Waypoint(name, lat, lon))
    }

    fun getWaypoints(): List<Waypoint> = waypoints

    /**
     * Calculates distance and bearing to a waypoint.
     */
    fun calculateNavigation(currentLat: Double, currentLon: Double, target: Waypoint): Pair<Double, Double> {
        val rLat1 = Math.toRadians(currentLat)
        val rLon1 = Math.toRadians(currentLon)
        val rLat2 = Math.toRadians(target.lat)
        val rLon2 = Math.toRadians(target.lon)

        val dLon = rLon2 - rLon1

        // Great-circle distance (approx)
        val R = 6371000.0 // Earth radius in meters
        val dist = acos(sin(rLat1) * sin(rLat2) + cos(rLat1) * cos(rLat2) * cos(dLon)) * R

        // Bearing
        val y = sin(dLon) * cos(rLat2)
        val x = cos(rLat1) * sin(rLat2) - sin(rLat1) * cos(rLat2) * cos(dLon)
        val bearing = (Math.toDegrees(atan2(y, x)) + 360) % 360

        return Pair(dist, bearing)
    }
}
