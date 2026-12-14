package com.example.skytracker.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ComposeUiNavigationTest {

    @Test
    fun testNavigationTabScaffoldTabsExistAndRoutesMatch() {
        val tabs = listOf(
            NovaTab.Home,
            NovaTab.SkyLens,
            NovaTab.Radar,
            NovaTab.Missions,
            NovaTab.Memory,
            NovaTab.Ai
        )

        assertEquals(6, tabs.size)
        assertEquals("home", NovaTab.Home.route)
        assertEquals("sky_lens", NovaTab.SkyLens.route)
        assertEquals("radar", NovaTab.Radar.route)
        assertEquals("missions", NovaTab.Missions.route)
        assertEquals("memory", NovaTab.Memory.route)
        assertEquals("ai", NovaTab.Ai.route)

        tabs.forEach { tab ->
            assertNotNull(tab.label)
            assertNotNull(tab.promptNote)
        }
    }
}
