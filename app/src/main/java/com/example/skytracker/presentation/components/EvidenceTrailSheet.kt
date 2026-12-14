package com.example.skytracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.skytracker.astronomy.evidence.IdentificationResult
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class EvidenceViewMode {
    EXPLORER,
    RESEARCHER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvidenceTrailSheet(
    result: IdentificationResult,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var viewMode by remember { mutableStateOf(EvidenceViewMode.EXPLORER) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepNavy,
        modifier = modifier.semantics {
            contentDescription = "Why does NOVA think this? Evidence trail verification bottom sheet."
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("WHY DOES NOVA THINK THIS?", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(result.targetName, color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDismiss) {
                    Text("✕", color = SoftWhite, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mode Toggle (EXPLORER vs RESEARCHER)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NearBlack, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { viewMode = EvidenceViewMode.EXPLORER },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewMode == EvidenceViewMode.EXPLORER) CyanAccent else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Explorer Mode", color = if (viewMode == EvidenceViewMode.EXPLORER) NearBlack else SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { viewMode = EvidenceViewMode.RESEARCHER },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewMode == EvidenceViewMode.RESEARCHER) CyanAccent else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Researcher Mode", color = if (viewMode == EvidenceViewMode.RESEARCHER) NearBlack else SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                // 1. Beginner Friendly Summary Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NearBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("IDENTIFICATION CONFIDENCE", color = StarGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${(result.confidenceScore * 100).toInt()}% Match Score",
                                color = SoftWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (result.rankedAlternatives.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Ranked Alternatives: " + result.rankedAlternatives.joinToString(", ") { "${it.first} (${it.second}%)" },
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // 2. Evidence List Items
                items(result.evidenceList) { evidence ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NearBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(evidence.claim, color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (evidence.quality == "HIGH") Color(0xFF00E676).copy(alpha = 0.2f) else Color(0xFFFF1744).copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = evidence.quality,
                                        color = if (evidence.quality == "HIGH") Color(0xFF00E676) else Color(0xFFFF1744),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Source: ${evidence.source}", color = CyanAccent, fontSize = 11.sp)

                            if (viewMode == EvidenceViewMode.RESEARCHER) {
                                val dateFormat = SimpleDateFormat("HH:mm:ss.SSS 'UTC'", Locale.US)
                                val dateStr = dateFormat.format(Date(evidence.timestamp))
                                Text("Detail: ${evidence.detail}", color = Color.LightGray, fontSize = 11.sp)
                                Text("Timestamp: $dateStr", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                    }
                }

                // 3. "What Would Change This Answer?" Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NearBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("WHAT WOULD CHANGE THIS ANSWER?", color = StarGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = result.whatWouldChangeThisAnswer,
                                color = SoftWhite,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Close Verification Trail", color = NearBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}
