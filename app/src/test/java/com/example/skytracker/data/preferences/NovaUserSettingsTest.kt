package com.example.skytracker.data.preferences

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NovaUserSettingsTest {

    @Test
    fun testSettingsDefaultsEnforcePrivacyAndDefaults() {
        val settings = NovaUserSettings()

        assertEquals("BEGINNER", settings.userMode)
        assertEquals("en", settings.language)

        // Privacy Rule: Every toggle that shares data MUST default to OFF (false)
        assertFalse("shareTelemetry must default to false (OFF)", settings.shareTelemetry)
        assertFalse("shareGeohash must default to false (OFF)", settings.shareGeohash)
        assertFalse("enableGlobalExplorer must default to false (OFF)", settings.enableGlobalExplorer)
    }
}
