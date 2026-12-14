package com.example.skytracker.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.skytracker.astronomy.evidence.EvidenceItem
import com.example.skytracker.astronomy.evidence.IdentificationResult
import com.example.skytracker.astronomy.mystery.MysteryClassificationResult
import com.example.skytracker.astronomy.mystery.MysterySkyClassifier
import com.example.skytracker.astronomy.mystery.MysteryTrajectorySample
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MysterySkySheet(
    confidenceLevel: ConfidenceLevel,
    azimuthDeg: Double,
    elevationDeg: Double,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isBlinking by remember { mutableStateOf(false) }
    val samples = remember { mutableStateListOf<MysteryTrajectorySample>() }
    var classificationResult by remember { mutableStateOf<MysteryClassificationResult?>(null) }
    var showEvidenceSheet by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepNavy,
        modifier = modifier.semantics {
            contentDescription = "Mystery Sky probabilistic classifier sheet."
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("MYSTERY SKY CLASSIFIER", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Probabilistic Trajectory Analysis", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDismiss) {
                    Text("✕", color = SoftWhite, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1. Controls & Sampler Card
            Card(
                colors = CardDefaults.cardColors(containerColor = NearBlack),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Blinking Strobes / Lights:", color = SoftWhite, fontSize = 13.sp)
                        Switch(
                            checked = isBlinking,
                            onCheckedChange = { isBlinking = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyanAccent)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Samples Collected: ${samples.size} / 5", color = StarGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = {
                                if (samples.size < 5) {
                                    samples.add(MysteryTrajectorySample(azimuthDeg, elevationDeg, System.currentTimeMillis()))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                        ) {
                            Text("Capture Sample", color = SoftWhite, fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Classify Action Button
            Button(
                onClick = {
                    classificationResult = MysterySkyClassifier.classifyTrajectory(
                        samples = samples,
                        sensorConfidence = confidenceLevel,
                        isBlinking = isBlinking
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ANALYZE MYSTERY SKY OBJECT", color = NearBlack, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Results Section
            if (classificationResult != null) {
                val res = classificationResult!!

                if (res.isInsufficientEvidence) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xDDFF1744)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("⚠️ INSUFFICIENT EVIDENCE", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(res.insufficientReason ?: "Continue observing and capture more trajectory samples.", color = Color.White, fontSize = 11.sp)
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NearBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TOP MATCH CLASSIFICATION", color = StarGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(res.topCandidateName ?: "Unidentified", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("EVIDENCE SCORES (BAYESIAN MODEL):", color = CyanAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                            res.candidateScores.forEach { score ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(score.candidateName, color = SoftWhite, fontSize = 12.sp)
                                    Text("${score.evidenceScore}% Score", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { showEvidenceSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Why does NOVA think this?", color = CyanAccent, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NearBlack),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Close Classifier", color = SoftWhite)
            }
        }

        if (showEvidenceSheet && classificationResult != null && classificationResult!!.topCandidateName != null) {
            val res = classificationResult!!
            val idResult = IdentificationResult.create(
                targetName = res.topCandidateName!!,
                objectType = "MYSTERY",
                confidenceScore = (res.candidateScores.firstOrNull()?.evidenceScore ?: 50) / 100f,
                evidenceList = if (res.evidenceList.isNotEmpty()) res.evidenceList else listOf(EvidenceItem("Mystery Trajectory", "Bayesian Model", "Matched trajectory profile", System.currentTimeMillis())),
                rankedAlternatives = res.candidateScores.drop(1).map { it.candidateName to it.evidenceScore },
                whatWouldChangeThisAnswer = "Collecting additional samples or clearing magnetometer interference will refine candidate evidence probabilities."
            )

            EvidenceTrailSheet(
                result = idResult,
                onDismiss = { showEvidenceSheet = false }
            )
        }
    }
}
