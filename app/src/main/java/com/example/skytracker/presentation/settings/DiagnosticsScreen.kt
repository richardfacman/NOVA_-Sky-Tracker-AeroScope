package com.example.skytracker.presentation.settings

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.presentation.components.ConfidenceChip
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite

data class DiagnosticState(
    val trueHeadingDeg: Float = 182.4f,
    val magneticHeadingDeg: Float = 180.0f,
    val pitchDeg: Float = 32.1f,
    val rollDeg: Float = -1.2f,
    val sensorFusionSource: String = "Rotation Vector (TYPE_ROTATION_VECTOR)",
    val magneticAccuracy: Int = 3,
    val measuredMagFielduT: Float = 48.2f,
    val expectedMagFielduT: Float = 46.5f,
    val gyroRateDegPerSec: Float = 1.2f,
    val gpsFixAgeSec: Long = 2L,
    val confidenceLevel: ConfidenceLevel = ConfidenceLevel.HIGH,
    val confidenceScorePercent: Int = 96,
    val reasons: List<String> = listOf("Magnetometer accuracy 3/3 OK", "Magnetic field within normal range (+1.7 uT)", "Location fix fresh (2s)")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsScreen(
    state: DiagnosticState = DiagnosticState(),
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("SENSOR DIAGNOSTICS & INTEGRITY", color = SoftWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.semantics { contentDescription = "Navigate back from diagnostics" }
                    ) {
                        Text("←", color = SoftWhite, fontSize = 20.sp)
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
            item {
                // Confidence Header Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SYSTEM CONFIDENCE V2", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            ConfidenceChip(level = state.confidenceLevel)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Score: ${state.confidenceScorePercent}% | Sensor Source: ${state.sensorFusionSource}",
                            color = SoftWhite,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                // Live Orientation Values Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("LIVE ORIENTATION PIPELINE", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("True Heading: ${state.trueHeadingDeg}° (Mag: ${state.magneticHeadingDeg}°)", color = SoftWhite, fontSize = 13.sp)
                        Text("Pitch: ${state.pitchDeg}° | Roll: ${state.rollDeg}°", color = SoftWhite, fontSize = 13.sp)
                        Text("Gyro Motion Rate: ${state.gyroRateDegPerSec}°/s", color = SoftWhite, fontSize = 13.sp)
                    }
                }
            }

            item {
                // Geomagnetic & Location Integrity Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("MAGNETIC & GPS INTEGRITY", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Magnetometer Accuracy: ${state.magneticAccuracy}/3", color = SoftWhite, fontSize = 13.sp)
                        Text("Measured Mag Field: ${state.measuredMagFielduT} µT (Expected: ${state.expectedMagFielduT} µT)", color = SoftWhite, fontSize = 13.sp)
                        Text("GPS Fix Age: ${state.gpsFixAgeSec}s", color = SoftWhite, fontSize = 13.sp)
                    }
                }
            }

            item {
                Text("STRUCTURED CONFIDENCE REASONS", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            items(state.reasons) { reason ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = NearBlack),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "• $reason",
                        color = SoftWhite,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
