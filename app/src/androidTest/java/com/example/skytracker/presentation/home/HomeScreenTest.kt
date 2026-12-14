package com.example.skytracker.presentation.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.MoonPhaseDetails
import com.example.skytracker.astronomy.model.DataEnvelope
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.network.ConnectivityStatus
import com.example.skytracker.presentation.components.ConfidenceLevel
import com.example.skytracker.presentation.theme.NovaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testHomeScreenLoadingStateRendersCorrectly() {
        composeTestRule.setContent {
            NovaTheme {
                HomeScreen(
                    state = HomeUiState.Loading,
                    onExploreClick = {},
                    onTonightClick = {},
                    onSelectCity = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Loading indicator: Calculating sky vectors...", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun testHomeScreenPermissionDeniedRendersManualCityOption() {
        composeTestRule.setContent {
            NovaTheme {
                HomeScreen(
                    state = HomeUiState.PermissionDenied(),
                    onExploreClick = {},
                    onTonightClick = {},
                    onSelectCity = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("LOCATION PERMISSION REQUIRED")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Dhaka, Bangladesh")
            .assertIsDisplayed()
    }

    @Test
    fun testHomeScreenSuccessStateRendersHeaderAndBadges() {
        val now = System.currentTimeMillis()
        val mockMoon = MoonSummaryInfo(
            altitudeDeg = 45.0,
            azimuthDeg = 180.0,
            cardinalDirection = "S",
            illuminatedPercent = 75,
            phaseName = "Waxing Gibbous",
            details = MoonPhaseDetails(30.0, 0.75, 75, 0.35, "Waxing Gibbous")
        )

        val successState = HomeUiState.Success(
            observer = Observer(23.8103, 90.4125),
            connectivityStatus = ConnectivityStatus.ONLINE,
            compassHeadingDeg = 180f,
            cardinalDirection = "S",
            confidenceLevel = ConfidenceLevel.HIGH,
            moonData = DataEnvelope(mockMoon, DataSource.COMPUTED, now, now + 60000L, "COMPUTED"),
            starsData = DataEnvelope(emptyList(), DataSource.COMPUTED, now, now + 60000L, "COMPUTED"),
            planetsData = DataEnvelope(emptyList(), DataSource.COMPUTED, now, now + 60000L, "COMPUTED"),
            satelliteData = null,
            aircraftData = null,
            weatherData = null,
            skyVisibilitySummary = "Not calculated yet (Prompt 13)",
            lastRecomputedMillis = now
        )

        composeTestRule.setContent {
            NovaTheme {
                HomeScreen(
                    state = successState,
                    onExploreClick = {},
                    onTonightClick = {},
                    onSelectCity = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("WHAT'S ABOVE YOU?")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Waxing Gibbous (75% Illuminated)", substring = true)
            .assertIsDisplayed()
    }
}
