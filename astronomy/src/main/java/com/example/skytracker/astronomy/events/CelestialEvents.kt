package com.example.skytracker.astronomy.events

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.Planet
import java.time.Instant

data class EventTimes(
    val riseInstant: Instant?,
    val transitInstant: Instant?,
    val setInstant: Instant?
)

data class TwilightTimes(
    val civilDuskInstant: Instant?,
    val civilDawnInstant: Instant?,
    val nauticalDuskInstant: Instant?,
    val nauticalDawnInstant: Instant?,
    val astronomicalDuskInstant: Instant?,
    val astronomicalDawnInstant: Instant?
)

data class DarknessWindow(
    val darknessStartInstant: Instant?,
    val darknessEndInstant: Instant?
)

object CelestialEvents {

    /**
     * Calculates Rise, Transit, and Set times for the Sun for a given local date.
     */
    fun calculateSunEvents(date: JulianDate, observer: Observer, tzOffsetHours: Double = 0.0): EventTimes {
        return calculateObjectEvents(date, observer, targetAltDeg = -0.833, tzOffsetHours = tzOffsetHours) { jd ->
            AstroEngine.calculateSunPosition(jd)
        }
    }

    /**
     * Calculates Rise, Transit, and Set times for the Moon for a given local date.
     */
    fun calculateMoonEvents(date: JulianDate, observer: Observer, tzOffsetHours: Double = 0.0): EventTimes {
        return calculateObjectEvents(date, observer, targetAltDeg = 0.125, tzOffsetHours = tzOffsetHours) { jd ->
            AstroEngine.calculateMoonPosition(jd, observer)
        }
    }

    /**
     * Calculates Rise, Transit, and Set times for a Planet for a given local date.
     */
    fun calculatePlanetEvents(planet: Planet, date: JulianDate, observer: Observer, tzOffsetHours: Double = 0.0): EventTimes {
        return calculateObjectEvents(date, observer, targetAltDeg = -0.5667, tzOffsetHours = tzOffsetHours) { jd ->
            AstroEngine.calculatePlanetPosition(planet, jd)
        }
    }

    /**
     * Calculates Civil (-6°), Nautical (-12°), and Astronomical (-18°) Twilight times.
     */
    fun calculateTwilight(date: JulianDate, observer: Observer, tzOffsetHours: Double = 0.0): TwilightTimes {
        val civil = calculateObjectEvents(date, observer, targetAltDeg = -6.0, tzOffsetHours = tzOffsetHours) { jd ->
            AstroEngine.calculateSunPosition(jd)
        }
        val nautical = calculateObjectEvents(date, observer, targetAltDeg = -12.0, tzOffsetHours = tzOffsetHours) { jd ->
            AstroEngine.calculateSunPosition(jd)
        }
        val astro = calculateObjectEvents(date, observer, targetAltDeg = -18.0, tzOffsetHours = tzOffsetHours) { jd ->
            AstroEngine.calculateSunPosition(jd)
        }

        return TwilightTimes(
            civilDuskInstant = civil.setInstant,
            civilDawnInstant = civil.riseInstant,
            nauticalDuskInstant = nautical.setInstant,
            nauticalDawnInstant = nautical.riseInstant,
            astronomicalDuskInstant = astro.setInstant,
            astronomicalDawnInstant = astro.riseInstant
        )
    }

    /**
     * Calculates Astronomical Darkness Window (Period between Astro Dusk and Astro Dawn).
     */
    fun calculateDarknessWindow(date: JulianDate, observer: Observer, tzOffsetHours: Double = 0.0): DarknessWindow {
        val twilight = calculateTwilight(date, observer, tzOffsetHours = tzOffsetHours)
        return DarknessWindow(
            darknessStartInstant = twilight.astronomicalDuskInstant,
            darknessEndInstant = twilight.astronomicalDawnInstant
        )
    }

    private fun calculateObjectEvents(
        date: JulianDate,
        observer: Observer,
        targetAltDeg: Double,
        tzOffsetHours: Double = 0.0,
        getPosition: (JulianDate) -> com.example.skytracker.astronomy.core.Equatorial
    ): EventTimes {
        val effectiveTzHours = if (tzOffsetHours != 0.0) tzOffsetHours else Math.round(observer.longitudeDeg / 15.0).toDouble()

        // Start at exact local midnight (00:00:00 Local Time) of target date
        val midnightUtcJd = Math.floor(date.jd + 0.5) - 0.5
        val localMidnightUtcJd = midnightUtcJd - (effectiveTzHours / 24.0)
        val startJd = JulianDate(localMidnightUtcJd)
        val stepDays = 1.0 / 1440.0 // 1-minute fine sampling steps

        var riseInstant: Instant? = null
        var setInstant: Instant? = null
        var transitInstant: Instant? = null
        var maxAlt = -90.0

        var prevAlt = -90.0
        var prevJd = startJd

        for (i in 0..1440) {
            val currJd = JulianDate(startJd.jd + i * stepDays)
            val eq = getPosition(currJd)
            val horiz = AstroEngine.equatorialToHorizontal(eq, observer, currJd, withRefraction = false)
            val currAlt = horiz.altitudeDeg

            if (i > 0) {
                if (prevAlt < targetAltDeg && currAlt >= targetAltDeg && riseInstant == null) {
                    val frac = (targetAltDeg - prevAlt) / (currAlt - prevAlt)
                    val eventJd = JulianDate(prevJd.jd + frac * stepDays)
                    riseInstant = eventJd.toUtcInstant()
                }

                if (prevAlt >= targetAltDeg && currAlt < targetAltDeg && setInstant == null) {
                    val frac = (targetAltDeg - prevAlt) / (currAlt - prevAlt)
                    val eventJd = JulianDate(prevJd.jd + frac * stepDays)
                    setInstant = eventJd.toUtcInstant()
                }
            }

            if (currAlt > maxAlt) {
                maxAlt = currAlt
                transitInstant = currJd.toUtcInstant()
            }

            prevAlt = currAlt
            prevJd = currJd
        }

        return EventTimes(
            riseInstant = riseInstant,
            transitInstant = transitInstant,
            setInstant = setInstant
        )
    }
}
