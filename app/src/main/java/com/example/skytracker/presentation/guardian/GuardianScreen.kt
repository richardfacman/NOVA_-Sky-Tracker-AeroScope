package com.example.skytracker.presentation.guardian

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.guardian.DarkAdaptationTimer
import com.example.skytracker.astronomy.sensor.SensorFusionEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuardianScreen(
    trueHeadingDeg: Float = 180f,
    magneticHeadingDeg: Float = 178f,
    magneticAccuracy: Int = 3,
    locationAgeMs: Long = 1000L,
    batteryPercent: Int = 85,
    onExitGuardianMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val redAccent = Color(0xFFFF1744)
    val darkRed = Color(0xFF880000)
    val pureBlack = Color.Black

    val now = System.currentTimeMillis()
    val startTime = remember { now }
    val darkAdaptationState = remember(now) { DarkAdaptationTimer.calculateState(startTime, now) }

    val confidenceLevel = remember(magneticAccuracy, locationAgeMs) {
        SensorFusionEngine.evaluateConfidenceLevel(magneticAccuracy, locationAgeMs)
    }

    var showBrightWarningDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("GUARDIAN HUD (RED MODE)", color = redAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { showBrightWarningDialog = true }) {
                        Text("←", color = redAccent, fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = pureBlack)
            )
        },
        containerColor = pureBlack,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Navigation Disclaimer Card
            item {
                Surface(
                    color = darkRed,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "Guardian Mode Disclaimer: Not a certified navigation device."
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("⚠ NON-CERTIFIED DEVICE DISCLAIMER", color = redAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "GUARDIAN MODE IS NOT A CERTIFIED NAVIGATION DEVICE. DO NOT USE AS PRIMARY MARITIME OR AVIATION NAVIGATION AID.",
                            color = redAccent,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 2. Dark-Adaptation Progress Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = pureBlack),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(darkRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("EYE DARK-ADAPTATION TIMER", color = redAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${darkAdaptationState.adaptationPercentage}% Adapted (${darkAdaptationState.elapsedSeconds / 60}m elapsed)",
                            color = redAccent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(darkAdaptationState.sourceCitation, color = darkRed, fontSize = 9.sp)
                    }
                }
            }

            // 3. Compass HUD Telemetry
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = pureBlack),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(darkRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("COMPASS ORIENTATION HUD", color = redAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("True Heading: ${trueHeadingDeg.toInt()}° | Mag Heading: ${magneticHeadingDeg.toInt()}°", color = redAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Magnetometer Accuracy: $magneticAccuracy/3 | Confidence: $confidenceLevel", color = redAccent, fontSize = 12.sp)
                        Text("Battery Level: $batteryPercent% | GPS Age: ${locationAgeMs / 1000}s", color = darkRed, fontSize = 11.sp)
                    }
                }
            }
        }

        // Bright Mode Reset Warning Dialog
        if (showBrightWarningDialog) {
            AlertDialog(
                onDismissRequest = { showBrightWarningDialog = false },
                title = { Text("Reset Dark Adaptation?", color = redAccent) },
                text = { Text(darkAdaptationState.brightWarningText, color = redAccent) },
                confirmButton = {
                    TextButton(onClick = {
                        showBrightWarningDialog = false
                        onExitGuardianMode()
                    }) {
                        Text("EXIT RED MODE", color = redAccent, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBrightWarningDialog = false }) {
                        Text("STAY IN RED MODE", color = redAccent)
                    }
                },
                containerColor = pureBlack
            )
        }
    }
}
