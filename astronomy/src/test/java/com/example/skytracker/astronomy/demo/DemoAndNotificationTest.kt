package com.example.skytracker.astronomy.demo

import com.example.skytracker.astronomy.notification.NotificationGuardEngine
import com.example.skytracker.astronomy.notification.NotificationPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DemoAndNotificationTest {

    @Test
    fun testDemoModeNeverShowsLiveBadge() {
        DemoModeManager.setDemoMode(true)
        val badge = DemoModeManager.resolveBadgeLabel("LIVE")

        assertEquals("SIMULATED", badge)
        assertTrue(DemoModeManager.isDemoModeActive())

        DemoModeManager.setDemoMode(false)
        assertEquals("LIVE", DemoModeManager.resolveBadgeLabel("LIVE"))
    }

    @Test
    fun testDemoModeDataExcludedFromResearchExport() {
        val mixedData = listOf(
            "obs-001" to false, // Real observation
            "obs-002" to true,  // Demo observation
            "obs-003" to false  // Real observation
        )

        val researchExport = DemoModeManager.filterResearchObservations(mixedData)

        assertEquals(2, researchExport.size)
        assertTrue("Research export must contain obs-001", researchExport.contains("obs-001"))
        assertFalse("Research export must NOT contain demo obs-002", researchExport.contains("obs-002"))
    }

    @Test
    fun testNotificationCapAndQuietHoursEnforcement() {
        val utc = TimeZone.getTimeZone("UTC")
        val policy = NotificationPolicy(masterSwitchEnabled = true, maxPerDay = 1, quietHoursStartHour = 22, quietHoursEndHour = 7)

        val cal = Calendar.getInstance(utc)
        cal.set(2024, Calendar.JANUARY, 1, 14, 0, 0) // 2:00 PM (Active hours)
        val afternoonMs = cal.timeInMillis

        val lastPosted26HoursAgo = afternoonMs - (26 * 3600 * 1000L)

        // 1. Should allow afternoon notification when 26 hours elapsed
        val canPostAfternoon = NotificationGuardEngine.canPostNotification(policy, lastPosted26HoursAgo, afternoonMs, utc)
        assertTrue("Should allow notification during active afternoon hours", canPostAfternoon)

        // 2. Should block if posted recently (10 hours ago)
        val lastPosted10HoursAgo = afternoonMs - (10 * 3600 * 1000L)
        val canPostTooSoon = NotificationGuardEngine.canPostNotification(policy, lastPosted10HoursAgo, afternoonMs, utc)
        assertFalse("Should block notification when 24h daily cap not met", canPostTooSoon)

        // 3. Should block during quiet hours (11:00 PM / 23:00)
        cal.set(2024, Calendar.JANUARY, 1, 23, 0, 0)
        val nightMs = cal.timeInMillis
        val canPostNight = NotificationGuardEngine.canPostNotification(policy, lastPosted26HoursAgo, nightMs, utc)
        assertFalse("Should block notification during quiet hours (23:00)", canPostNight)

        // 4. Should block when master switch disabled
        val disabledPolicy = policy.copy(masterSwitchEnabled = false)
        val canPostDisabled = NotificationGuardEngine.canPostNotification(disabledPolicy, lastPosted26HoursAgo, afternoonMs, utc)
        assertFalse("Should block all notifications when master switch is disabled", canPostDisabled)
    }
}
