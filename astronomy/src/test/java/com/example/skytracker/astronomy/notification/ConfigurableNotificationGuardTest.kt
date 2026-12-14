package com.example.skytracker.astronomy.notification

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ConfigurableNotificationGuardTest {

    @Test
    fun testDefaultPolicyAllows2100EveningAlert() {
        val defaultPolicy = NotificationPolicy() // New default: 00:00 to 06:00

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))
        cal.set(2026, Calendar.DECEMBER, 5, 21, 0, 0) // 21:00 (9 PM)
        val nowMs = cal.timeInMillis
        val lastNotifMs = nowMs - (25 * 3600 * 1000L) // 25 hours ago

        val canPost = NotificationGuardEngine.canPostNotification(
            policy = defaultPolicy,
            lastNotificationTimestampMs = lastNotifMs,
            nowMs = nowMs,
            timeZone = TimeZone.getTimeZone("Asia/Dhaka")
        )

        assertTrue("New default policy (00:00-06:00) MUST allow 21:00 evening alerts", canPost)
    }

    @Test
    fun testDefaultPolicyBlocks0200NightAlert() {
        val defaultPolicy = NotificationPolicy() // New default: 00:00 to 06:00

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))
        cal.set(2026, Calendar.DECEMBER, 5, 2, 0, 0) // 02:00 AM
        val nowMs = cal.timeInMillis
        val lastNotifMs = nowMs - (25 * 3600 * 1000L)

        val canPost = NotificationGuardEngine.canPostNotification(
            policy = defaultPolicy,
            lastNotificationTimestampMs = lastNotifMs,
            nowMs = nowMs,
            timeZone = TimeZone.getTimeZone("Asia/Dhaka")
        )

        assertFalse("New default policy (00:00-06:00) MUST block 02:00 AM alerts", canPost)
    }

    @Test
    fun testWindowCrossingMidnightSuppression() {
        val policy = NotificationPolicy(
            quietHoursEnabled = true,
            quietHoursStartHour = 22, // 22:00
            quietHoursEndHour = 6     // 06:00
        )

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))

        // 23:30 (11:30 PM) -> inside quiet hours
        cal.set(2026, Calendar.DECEMBER, 5, 23, 30, 0)
        val nowMs1 = cal.timeInMillis
        assertFalse(
            "23:30 must be blocked in 22:00-06:00 window",
            NotificationGuardEngine.canPostNotification(policy, nowMs1 - (30 * 3600 * 1000L), nowMs1, TimeZone.getTimeZone("Asia/Dhaka"))
        )

        // 03:00 (3 AM) -> inside quiet hours
        cal.set(2026, Calendar.DECEMBER, 6, 3, 0, 0)
        val nowMs2 = cal.timeInMillis
        assertFalse(
            "03:00 must be blocked in 22:00-06:00 window",
            NotificationGuardEngine.canPostNotification(policy, nowMs2 - (30 * 3600 * 1000L), nowMs2, TimeZone.getTimeZone("Asia/Dhaka"))
        )

        // 12:00 PM -> outside quiet hours
        cal.set(2026, Calendar.DECEMBER, 6, 12, 0, 0)
        val nowMs3 = cal.timeInMillis
        assertTrue(
            "12:00 PM must be allowed outside 22:00-06:00 window",
            NotificationGuardEngine.canPostNotification(policy, nowMs3 - (30 * 3600 * 1000L), nowMs3, TimeZone.getTimeZone("Asia/Dhaka"))
        )
    }

    @Test
    fun testTimeZoneChangeRespectsLocalTime() {
        val policy = NotificationPolicy(
            quietHoursEnabled = true,
            quietHoursStartHour = 0,
            quietHoursEndHour = 6
        )

        // Exact same UTC instant: 2026-12-05 20:00 UTC
        // In Dhaka (+6) -> 2026-12-06 02:00 AM (inside quiet hours 00:00-06:00 -> BLOCKED)
        // In New York (-5) -> 2026-12-05 15:00 PM (outside quiet hours 00:00-06:00 -> ALLOWED)
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utcCal.set(2026, Calendar.DECEMBER, 5, 20, 0, 0)
        val nowMs = utcCal.timeInMillis
        val lastNotifMs = nowMs - (30 * 3600 * 1000L)

        val canPostDhaka = NotificationGuardEngine.canPostNotification(policy, lastNotifMs, nowMs, TimeZone.getTimeZone("Asia/Dhaka"))
        val canPostNY = NotificationGuardEngine.canPostNotification(policy, lastNotifMs, nowMs, TimeZone.getTimeZone("America/New_York"))

        assertFalse("Dhaka 02:00 AM local time must be blocked by quiet hours", canPostDhaka)
        assertTrue("New York 15:00 PM local time must be allowed", canPostNY)
    }

    @Test
    fun testMasterSwitchAndDailyCapEnforcement() {
        val policyDisabled = NotificationPolicy(masterSwitchEnabled = false)
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))
        cal.set(2026, Calendar.DECEMBER, 5, 12, 0, 0)
        val nowMs = cal.timeInMillis

        assertFalse("Master switch OFF must reject all notifications", NotificationGuardEngine.canPostNotification(policyDisabled, 0L, nowMs))

        val policyEnabled = NotificationPolicy(masterSwitchEnabled = true, maxPerDay = 1)
        val recentNotifMs = nowMs - (12 * 3600 * 1000L) // 12 hours ago (< 24h cap)
        assertFalse("Daily cap (1 per 24h) must block notification sent 12h ago", NotificationGuardEngine.canPostNotification(policyEnabled, recentNotifMs, nowMs))
    }
}
