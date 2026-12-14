package com.example.skytracker.astronomy.notification

import java.util.Calendar
import java.util.TimeZone

data class NotificationPolicy(
    val masterSwitchEnabled: Boolean = true,
    val maxPerDay: Int = 1,
    val quietHoursEnabled: Boolean = true,
    val quietHoursStartHour: Int = 0, // NEW DEFAULT: 00:00 (Midnight)
    val quietHoursEndHour: Int = 6    // NEW DEFAULT: 06:00 (6 AM)
)

object NotificationGuardEngine {

    /**
     * Evaluates whether a notification can be posted according to policy caps and user quiet hours.
     */
    fun canPostNotification(
        policy: NotificationPolicy,
        lastNotificationTimestampMs: Long,
        nowMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        // 1. Master switch check
        if (!policy.masterSwitchEnabled) return false

        // 2. Daily cap check (1 per 24 hours)
        val elapsedHours = (nowMs - lastNotificationTimestampMs) / (1000.0 * 3600.0)
        if (elapsedHours < 24.0 / policy.maxPerDay) return false

        // 3. User-configurable Quiet hours check
        if (policy.quietHoursEnabled) {
            val cal = Calendar.getInstance(timeZone)
            cal.timeInMillis = nowMs
            val currentHour = cal.get(Calendar.HOUR_OF_DAY)

            if (policy.quietHoursStartHour > policy.quietHoursEndHour) {
                // Window crossing midnight e.g. 23:00 to 06:00
                if (currentHour >= policy.quietHoursStartHour || currentHour < policy.quietHoursEndHour) {
                    return false
                }
            } else if (policy.quietHoursStartHour < policy.quietHoursEndHour) {
                // Same-day window e.g. 00:00 to 06:00
                if (currentHour in policy.quietHoursStartHour until policy.quietHoursEndHour) {
                    return false
                }
            } else {
                // quietHoursStartHour == quietHoursEndHour
                if (currentHour == policy.quietHoursStartHour) {
                    return false
                }
            }
        }

        return true
    }
}
