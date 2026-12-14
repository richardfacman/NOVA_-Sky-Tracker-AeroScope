package com.example.skytracker.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.presentation.components.ConfidenceChip
import com.example.skytracker.presentation.components.ConnectivityChip
import com.example.skytracker.presentation.components.EmptyState
import com.example.skytracker.presentation.components.ErrorState
import com.example.skytracker.presentation.components.FreshnessLabel
import com.example.skytracker.presentation.components.LoadingState
import com.example.skytracker.presentation.components.SourceBadge
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold

@Composable
fun HomeScreen(
    state: HomeUiState,
    onExploreClick: () -> Unit,
    onTonightClick: () -> Unit,
    onSelectCity: (com.example.skytracker.astronomy.core.Observer) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = NearBlack
    ) {
        when (state) {
            is HomeUiState.Loading -> {
                LoadingState(message = "Calculating sky vectors...")
            }
            is HomeUiState.NoLocation -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LoadingState(message = state.message)
                }
            }
            is HomeUiState.PermissionDenied -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "LOCATION PERMISSION REQUIRED",
                        color = Color(0xFFFF1744),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.explanation,
                        color = SoftWhite,
                        fontSize = 13.sp,
                        modifier = Modifier.semantics {
                            contentDescription = "Permission explanation: ${state.explanation}"
                        }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "OR SELECT A MANUAL HORIZON LOCATION:",
                        color = CyanAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    state.manualCities.forEach { (cityName, obs) ->
                        Button(
                            onClick = { onSelectCity(obs) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .semantics {
                                    contentDescription = "Select manual horizon $cityName"
                                }
                        ) {
                            Text(text = cityName, color = SoftWhite)
                        }
                    }
                }
            }
            is HomeUiState.Error -> {
                ErrorState(message = state.message, onRetry = onRetry)
            }
            is HomeUiState.Success -> {
                HomeSuccessContent(
                    state = state,
                    onExploreClick = onExploreClick,
                    onTonightClick = onTonightClick
                )
            }
        }
    }
}

@Composable
private fun HomeSuccessContent(
    state: HomeUiState.Success,
    onExploreClick: () -> Unit,
    onTonightClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header & Connectivity
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WHAT'S ABOVE YOU?",
                    color = SoftWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics {
                        contentDescription = "Header: What's above you"
                    }
                )
                ConnectivityChip(status = state.connectivityStatus)
            }
        }

        // 2. Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onExploreClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .semantics { contentDescription = "Primary button: Explore the sky in AR Sky Lens" }
                ) {
                    Text(text = "EXPLORE THE SKY", color = NearBlack, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onTonightClick,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .semantics { contentDescription = "Secondary button: View tonight's stargazing mission" }
                ) {
                    Text(text = "TONIGHT'S MISSION", color = CyanAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Moon Card
        item {
            HomeSectionCard(
                title = "MOON",
                source = state.moonData.source,
                fetchedAtMillis = state.moonData.fetchedAtMillis
            ) {
                val moon = state.moonData.value
                Text(
                    text = "${moon.phaseName} (${moon.illuminatedPercent}% Illuminated)",
                    color = StarGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Alt: ${moon.altitudeDeg.toInt()}° | Direction: ${moon.cardinalDirection} (${moon.azimuthDeg.toInt()}°)",
                    color = SoftWhite,
                    fontSize = 13.sp
                )
            }
        }

        // 4. Brightest Stars Card
        item {
            HomeSectionCard(
                title = "BRIGHTEST VISIBLE STARS",
                source = state.starsData.source,
                fetchedAtMillis = state.starsData.fetchedAtMillis
            ) {
                val stars = state.starsData.value
                if (stars.isEmpty()) {
                    Text("No major stars above horizon", color = Color.Gray, fontSize = 12.sp)
                } else {
                    stars.forEach { star ->
                        Text(
                            text = "• ${star.name} (Mag ${star.magnitude}) — ${star.horizontal.altitudeDeg.toInt()}° Alt",
                            color = SoftWhite,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // 5. Visible Planets Card
        item {
            HomeSectionCard(
                title = "VISIBLE PLANETS",
                source = state.planetsData.source,
                fetchedAtMillis = state.planetsData.fetchedAtMillis
            ) {
                val planets = state.planetsData.value
                if (planets.isEmpty()) {
                    Text("No planets above local horizon", color = Color.Gray, fontSize = 12.sp)
                } else {
                    planets.forEach { planet ->
                        Text(
                            text = "• ${planet.name} (${String.format("%.2f", planet.distanceAu)} AU) — ${planet.horizontal.altitudeDeg.toInt()}° Alt",
                            color = SoftWhite,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // 6. Satellites Card (Honest: never invents fake data)
        item {
            val satData = state.satelliteData
            HomeSectionCard(
                title = "SATELLITES",
                source = satData?.source,
                fetchedAtMillis = satData?.fetchedAtMillis ?: state.lastRecomputedMillis
            ) {
                Text(
                    text = if (satData == null || satData.value.isEmpty()) "Satellite telemetry unavailable" else satData.note,
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.semantics {
                        contentDescription = "Satellite status"
                    }
                )
            }
        }

        // 7. Overhead Aircraft Card
        item {
            val acData = state.aircraftData
            HomeSectionCard(
                title = "OVERHEAD AIRCRAFT",
                source = if (acData != null && acData.value.isNotEmpty()) acData.source else null,
                fetchedAtMillis = acData?.fetchedAtMillis ?: state.lastRecomputedMillis
            ) {
                if (acData == null || acData.value.isEmpty()) {
                    Text(acData?.note ?: "Aircraft data temporarily unavailable", color = Color.Gray, fontSize = 13.sp)
                } else {
                    acData.value.forEach { ac ->
                        Text(
                            text = "• ${ac.callsign} — ${ac.altitudeFt} ft (${ac.speedKt} kts)",
                            color = SoftWhite,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // 8. Weather & Sky Visibility
        item {
            val wData = state.weatherData
            HomeSectionCard(
                title = "ATMOSPHERE & WEATHER",
                source = if (wData != null && wData.value.flightCategory != "UNAVAILABLE") wData.source else null,
                fetchedAtMillis = wData?.fetchedAtMillis ?: state.lastRecomputedMillis
            ) {
                if (wData == null || wData.value.flightCategory == "UNAVAILABLE") {
                    Text(wData?.note ?: "Weather unavailable offline", color = Color.Gray, fontSize = 13.sp)
                } else {
                    Text("Station ${wData.value.stationId}: ${wData.value.tempC}°C | Flight Category: ${wData.value.flightCategory}", color = SoftWhite, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Sky Visibility: ${state.skyVisibilitySummary}", color = CyanAccent, fontSize = 12.sp)
            }
        }

        // 9. Orientation & Compass Confidence Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepNavy),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ORIENTATION & COMPASS", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        ConfidenceChip(level = state.confidenceLevel)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Heading: ${state.compassHeadingDeg.toInt()}° (${state.cardinalDirection})",
                        color = SoftWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeSectionCard(
    title: String,
    source: DataSource? = null,
    fetchedAtMillis: Long,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DeepNavy),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (source != null) {
                        SourceBadge(source = source)
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    FreshnessLabel(fetchedAtMillis = fetchedAtMillis)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}
