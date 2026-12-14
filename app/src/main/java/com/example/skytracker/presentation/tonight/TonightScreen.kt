package com.example.skytracker.presentation.tonight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.catalog.StarCatalog
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.astronomy.provider.LightPollutionData
import com.example.skytracker.astronomy.provider.WeatherData
import com.example.skytracker.astronomy.visibility.SkyVisibilityEngine
import com.example.skytracker.presentation.components.FreshnessLabel
import com.example.skytracker.presentation.components.SourceBadge
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TonightTarget(
    val id: String,
    val name: String,
    val designation: String,
    val magnitude: Float,
    val altitudeDeg: Double,
    val azimuthDeg: Double,
    val reason: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TonightScreen(
    observer: Observer = Observer(23.8103, 90.4125), // Default Dhaka
    weather: WeatherData? = WeatherData("OPEN_METEO", 20f, 15, 55, 10000, "VFR"),
    lightPollution: LightPollutionData? = LightPollutionData(4, 20.5f),
    onBackClick: () -> Unit
) {
    val currentTime = System.currentTimeMillis()
    val jd = JulianDate.fromEpochMillis(currentTime)

    // Compute Sky Visibility Score & Stargazing Window
    val scoreResult = remember(observer, currentTime) {
        SkyVisibilityEngine.calculateVisibilityScore(observer, jd, weather, lightPollution)
    }

    val bestWindow = remember(observer, currentTime) {
        SkyVisibilityEngine.findBest30MinWindow(
            observer = observer,
            startNightMillis = currentTime,
            endNightMillis = currentTime + (8 * 3600 * 1000L),
            weather = weather,
            lightPollution = lightPollution
        )
    }

    // Compute tonight's best objects deterministically from StarCatalog
    val tonightTargets = remember(observer, currentTime) {
        StarCatalog.STARS.mapNotNull { star ->
            val horiz = AstroEngine.equatorialToHorizontal(star.toEquatorial(), observer, jd)
            if (horiz.altitudeDeg > 10.0) {
                TonightTarget(
                    id = star.id,
                    name = star.name,
                    designation = star.designation,
                    magnitude = star.vMag,
                    altitudeDeg = horiz.altitudeDeg,
                    azimuthDeg = horiz.azimuthDeg,
                    reason = "Bright target (Mag ${star.vMag}) well above local horizon (${horiz.altitudeDeg.toInt()}° Alt)"
                )
            } else null
        }.sortedBy { it.magnitude }
    }

    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val windowStartStr = timeFormat.format(Date(bestWindow.startTimeMillis))
    val windowEndStr = timeFormat.format(Date(bestWindow.endTimeMillis))

    val bestTargetName = tonightTargets.firstOrNull()?.name ?: "Sirius"
    val skyStory = "Tonight above latitude ${String.format(Locale.getDefault(), "%.1f", observer.latitudeDeg)}°N, the top viewing target is $bestTargetName. The sky visibility score is ${scoreResult.score}/100 (${scoreResult.qualifierLabel}). Best 30-minute observation window is between $windowStartStr and $windowEndStr. ${scoreResult.plainLanguageExplanation}"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "TONIGHT'S SKY FORECAST",
                        color = SoftWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.semantics {
                            contentDescription = "Navigate back to Home"
                        }
                    ) {
                        Text("←", color = CyanAccent, fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy)
            )
        },
        containerColor = NearBlack
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Telemetry Badges
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SourceBadge(source = DataSource.COMPUTED)
                    FreshnessLabel(fetchedAtMillis = currentTime)
                }
            }

            // 2. Score Banner Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("CAN I SEE THE STARS TONIGHT?", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${scoreResult.score}/100",
                                color = StarGold,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                            Text(
                                text = scoreResult.qualifierLabel,
                                color = SoftWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = scoreResult.plainLanguageExplanation,
                            color = SoftWhite,
                            fontSize = 12.sp
                        )
                        val darkerNote = scoreResult.suggestedDarkerAreaNote
                        if (darkerNote != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = darkerNote,
                                color = StarGold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // 3. Best 30-Min Window Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("BEST 30-MINUTE OBSERVATION WINDOW", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "⏱ $windowStartStr – $windowEndStr (Avg Score ${bestWindow.averageScore}/100)",
                            color = SoftWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = bestWindow.summaryNote,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 4. Sky Story Template Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("TONIGHT'S SKY STORY", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = skyStory,
                            color = SoftWhite,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // 5. Visibility Factors Breakdown Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("WHY THIS SCORE? (FACTOR BREAKDOWN)", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        scoreResult.factorBreakdowns.forEach { factor ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(factor.factorName, color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Source: ${factor.sourceName}", color = Color.Gray, fontSize = 10.sp)
                                }
                                Text(
                                    text = factor.valueDisplay,
                                    color = CyanAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 6. Attribution Notice
            item {
                Text(
                    text = "Weather data provided by Open-Meteo.com under CC BY 4.0 license.",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    modifier = Modifier.semantics {
                        contentDescription = "Attribution: Weather data by Open-Meteo.com under CC BY 4.0"
                    }
                )
            }

            // 7. Best Objects List Header
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "BEST OBJECTS TO OBSERVE TONIGHT",
                    color = CyanAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // 8. Best Targets List
            items(tonightTargets) { target ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "Target ${target.name}, magnitude ${target.magnitude}, altitude ${target.altitudeDeg.toInt()} degrees"
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = target.name,
                                color = SoftWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mag: ${target.magnitude}",
                                color = CyanAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = target.designation,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Alt: ${target.altitudeDeg.toInt()}° | Az: ${target.azimuthDeg.toInt()}°",
                            color = SoftWhite,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
