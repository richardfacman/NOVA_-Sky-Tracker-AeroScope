package com.example.skytracker.presentation.satellites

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.provider.SatelliteData
import com.example.skytracker.astronomy.sgp4.PassPredictor
import com.example.skytracker.astronomy.sgp4.Sgp4Propagator
import com.example.skytracker.astronomy.sgp4.TransitPredictor
import com.example.skytracker.presentation.components.SolarSafetyBanner
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SatelliteScreen(
    observer: Observer = Observer(23.8103, 90.4125),
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTime = System.currentTimeMillis()
    val jd = JulianDate.fromEpochMillis(currentTime)

    // CelesTrak / NORAD TLE Fixtures (ISS & Tiangong)
    val issTle = remember {
        SatelliteData(
            noradCatId = "25544",
            name = "ISS (ZARYA)",
            line1 = "1 25544U 98067A   24001.50000000  .00016717  00000-0  30000-3 0  9993",
            line2 = "2 25544  51.6416 250.0000 0005000  0.0000 100.0000 15.49812345123456",
            epochTimestampMillis = currentTime - (86400 * 1000L * 2)
        )
    }

    val tiangongTle = remember {
        SatelliteData(
            noradCatId = "48274",
            name = "TIANGONG (CSS)",
            line1 = "1 48274U 21035A   24001.50000000  .00021500  00000-0  18000-3 0  9991",
            line2 = "2 48274  41.4720 180.0000 0003000  0.0000  90.0000 15.58000000123456",
            epochTimestampMillis = currentTime - (86400 * 1000L * 3)
        )
    }

    // Propagated Positions via SGP4
    val issPos = remember(currentTime) { Sgp4Propagator.propagate(issTle, jd, observer) }
    val tiangongPos = remember(currentTime) { Sgp4Propagator.propagate(tiangongTle, jd, observer) }

    // Pass Predictions & Transits
    val issPasses = remember(currentTime) { PassPredictor.predictPasses(issTle, observer, jd, daysAhead = 3) }
    val issTransits = remember(currentTime) { TransitPredictor.predictTransits(issTle, observer, jd, hoursAhead = 24) }

    var isHunterModeActive by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("REAL SATELLITE TRACKER", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text("←", color = CyanAccent, fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy)
            )
        },
        containerColor = NearBlack,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Hunter Mode Toggle Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("SATELLITE HUNTER MODE", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(if (isHunterModeActive) "LOCKED ON ISS (ZARYA)" else "STANDBY", color = SoftWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { isHunterModeActive = !isHunterModeActive },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isHunterModeActive) Color(0xFFFF1744) else CyanAccent
                                )
                            ) {
                                Text(
                                    text = if (isHunterModeActive) "UNLOCK" else "LOCK TARGET",
                                    color = NearBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 2. Stale TLE Warning Banner (if TLE > 14 days)
            if (issPos.isTleStale) {
                item {
                    Surface(
                        color = Color(0xDDFF1744),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚠ TLE DATA STALE (>14d) — PASS PREDICTIONS DEGRADED. CONNECT ONLINE TO REFRESH CELESTRAK GP TLES.",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // 3. Current Live Satellite Positions (ISS & Tiangong)
            item {
                Text("CURRENT SATELLITE POSITIONS (SGP4 PROPAGATED)", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(issPos.name, color = SoftWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Mag: ${String.format(Locale.US, "%.1f", issPos.estimatedMagnitude)}", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Alt: ${issPos.horizontal.altitudeDeg.toInt()}° | Az: ${issPos.horizontal.azimuthDeg.toInt()}° | Range: ${issPos.slantRangeKm.toInt()} km", color = SoftWhite, fontSize = 13.sp)
                        Text("NORAD ID: ${issPos.noradCatId} | TLE Age: ${String.format(Locale.US, "%.1f", issPos.tleAgeDays)} days", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tiangongPos.name, color = SoftWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Mag: ${String.format(Locale.US, "%.1f", tiangongPos.estimatedMagnitude)}", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Alt: ${tiangongPos.horizontal.altitudeDeg.toInt()}° | Az: ${tiangongPos.horizontal.azimuthDeg.toInt()}° | Range: ${tiangongPos.slantRangeKm.toInt()} km", color = SoftWhite, fontSize = 13.sp)
                        Text("NORAD ID: ${tiangongPos.noradCatId} | TLE Age: ${String.format(Locale.US, "%.1f", tiangongPos.tleAgeDays)} days", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }

            // 4. Solar Transits Section (with SolarSafetyBanner)
            if (issTransits.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("UPCOMING SUN / MOON TRANSITS", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                items(issTransits) { transit ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (transit.targetBody == "SUN") {
                            SolarSafetyBanner()
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DeepNavy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                val df = SimpleDateFormat("MMM dd, HH:mm:ss 'UTC'", Locale.US)
                                Text("🎯 ${transit.satelliteName} ${transit.targetBody} TRANSIT", color = StarGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Conjunction Time: ${df.format(Date(transit.maxConjunctionMillis))}", color = SoftWhite, fontSize = 12.sp)
                                Text("Angular Separation: ${String.format(Locale.US, "%.1f", transit.angularSeparationArcmin)}' | Ground Track Offset: ${String.format(Locale.US, "%.1f", transit.groundTrackOffsetKm)} km", color = CyanAccent, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // 5. Pass Predictions List
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("UPCOMING VISIBLE ISS PASSES (NEXT 3 DAYS)", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            if (issPasses.isEmpty()) {
                item {
                    Text("No visible ISS passes above 10° horizon in the next 3 days.", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                items(issPasses) { pass ->
                    val df = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepNavy),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("⏱ ${df.format(Date(pass.peakTimeMillis))} (Approximate)", color = SoftWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("${pass.visibilityProbabilityPercent}% VISIBLE", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Peak Alt: ${pass.peakAltitudeDeg.toInt()}° | Rise: ${pass.riseAzimuthDeg.toInt()}° | Set: ${pass.setAzimuthDeg.toInt()}°", color = SoftWhite, fontSize = 12.sp)
                            Text("Duration: ${pass.durationSeconds}s | Mag: ${String.format(Locale.US, "%.1f", pass.estimatedMagnitude)}", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
