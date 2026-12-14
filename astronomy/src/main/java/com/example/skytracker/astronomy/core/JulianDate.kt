package com.example.skytracker.astronomy.core

import java.time.Instant

class JulianDate(val jd: Double) {
    val d: Double get() = jd - 2451545.0 // Days since J2000.0 epoch

    companion object {
        fun fromEpochMillis(epochMillis: Long): JulianDate {
            return JulianDate((epochMillis / 86400000.0) + 2440587.5)
        }

        fun fromUtc(
            year: Int,
            month: Int,
            day: Int,
            hour: Int = 0,
            minute: Int = 0,
            second: Double = 0.0
        ): JulianDate {
            var y = year
            var m = month
            if (m <= 2) {
                y -= 1
                m += 12
            }
            val a = y / 100
            val b = 2 - a + (a / 4)
            val dayFraction = day + (hour + (minute + second / 60.0) / 60.0) / 24.0
            val jd = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + dayFraction + b - 1524.5
            return JulianDate(jd)
        }

        fun fromInstant(instant: Instant): JulianDate {
            return fromEpochMillis(instant.toEpochMilli())
        }
    }

    fun toEpochMillis(): Long {
        return Math.round((jd - 2440587.5) * 86400000.0)
    }

    fun toUtcInstant(): Instant {
        return Instant.ofEpochMilli(toEpochMillis())
    }
}
