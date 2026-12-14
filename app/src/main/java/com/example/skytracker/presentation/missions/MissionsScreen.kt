package com.example.skytracker.presentation.missions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.counterfactual.CounterfactualEngine
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.missions.MissionsEngine
import com.example.skytracker.presentation.skytwin.SkyTwinCanvas
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionsScreen(
    observer: Observer = Observer(23.8103, 90.4125),
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf("MISSIONS") } // "MISSIONS", "SKY_TWIN", "COUNTERFACTUAL"

    // Sky Twin State
    var selectedLocationName by remember { mutableStateOf("Dhaka") }
    var selectedLocationObserver by remember { mutableStateOf(observer) }
    var timeOffsetHours by remember { mutableFloatStateOf(0f) }

    // Counterfactual Delay State
    var delayMinutes by remember { mutableFloatStateOf(40f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("SKY MISSIONS & TWIN", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy)
            )
        },
        containerColor = NearBlack,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Tab Switcher Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepNavy, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { activeTab = "MISSIONS" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTab == "MISSIONS") CyanAccent else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Missions", color = if (activeTab == "MISSIONS") NearBlack else SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { activeTab = "SKY_TWIN" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTab == "SKY_TWIN") CyanAccent else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Sky Twin", color = if (activeTab == "SKY_TWIN") NearBlack else SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { activeTab = "COUNTERFACTUAL" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTab == "COUNTERFACTUAL") CyanAccent else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("What If?", color = if (activeTab == "COUNTERFACTUAL") NearBlack else SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (activeTab) {
                "MISSIONS" -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(MissionsEngine.DEFINITIONS) { mission ->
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
                                        Text(mission.title, color = SoftWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text("+${mission.xpReward} XP", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(mission.description, color = Color.LightGray, fontSize = 12.sp)

                                    if (mission.lessonGuideNote != null) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Surface(
                                            color = NearBlack,
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(mission.lessonGuideNote!!, color = CyanAccent, fontSize = 10.sp, modifier = Modifier.padding(8.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { 0.2f },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = CyanAccent,
                                        trackColor = NearBlack
                                    )
                                }
                            }
                        }
                    }
                }

                "SKY_TWIN" -> {
                    val targetMs = System.currentTimeMillis() + (timeOffsetHours * 3600 * 1000L).toLong()
                    val targetJd = JulianDate.fromEpochMillis(targetMs)

                    Column(modifier = Modifier.weight(1f)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DeepNavy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("LOCATION & TIME SCRUBBER", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Location: $selectedLocationName", color = SoftWhite, fontSize = 13.sp)
                                    Text("Time Offset: +${timeOffsetHours.toInt()}h", color = CyanAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Slider(
                                    value = timeOffsetHours,
                                    onValueChange = { timeOffsetHours = it },
                                    valueRange = 0f..48f,
                                    colors = SliderDefaults.colors(thumbColor = CyanAccent, activeTrackColor = CyanAccent)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            SkyTwinCanvas(
                                observer = selectedLocationObserver,
                                julianDate = targetJd,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                "COUNTERFACTUAL" -> {
                    val comp = CounterfactualEngine.compareVisibility(
                        currentScore = 65,
                        futureCloudCoverPercent = 10,
                        futureMoonAltDeg = -5.0,
                        futureMoonIlluminationPercent = 0,
                        minutesDelay = delayMinutes.toInt()
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DeepNavy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("WHAT IF I WAIT ${delayMinutes.toInt()} MINUTES?", color = StarGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Slider(
                                    value = delayMinutes,
                                    onValueChange = { delayMinutes = it },
                                    valueRange = 10f..120f,
                                    colors = SliderDefaults.colors(thumbColor = StarGold, activeTrackColor = StarGold)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = NearBlack),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(comp.recommendation, color = CyanAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Score Now: ${comp.currentScore}/100 ➔ Score in ${comp.minutesDelay}m: ${comp.futureScore}/100", color = SoftWhite, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(comp.forecastResolutionNote, color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
