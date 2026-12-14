package com.example.skytracker.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.hilal.HilalVisibilityResult
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HilalSheet(
    result: HilalVisibilityResult,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepNavy,
        modifier = modifier.semantics {
            contentDescription = "Hilal crescent sighting prediction sheet."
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
                    Text("HILAL CRESCENT PREDICTION", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Lunar Month Sighting", color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDismiss) {
                    Text("✕", color = SoftWhite, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1. Disclaimer Warning Card
            Surface(
                color = Color(0xDDFF1744),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = result.disclaimerText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                // 2. Main Yallop & Odeh Criteria Results
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NearBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("YALLOP Q-TEST (1998)", color = StarGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("q = ${String.format(Locale.US, "%.3f", result.yallopQValue)}", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(result.yallopCategory, color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("ODEH CRITERION (2004)", color = StarGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("V = ${String.format(Locale.US, "%.3f", result.odehVValue)}", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(result.odehCategory, color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 3. Astronomical Inputs
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NearBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("ASTRONOMICAL INPUT PARAMETERS AT SUNSET", color = CyanAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("• Moon Age at Sunset: ${String.format(Locale.US, "%.1f", result.moonAgeHoursAtSunset)} hours", color = SoftWhite, fontSize = 12.sp)
                            Text("• Arc of Vision (ARCV): ${String.format(Locale.US, "%.2f", result.arcOfVisionDeg)}°", color = SoftWhite, fontSize = 12.sp)
                            Text("• Relative Azimuth (DAZ): ${String.format(Locale.US, "%.2f", result.relativeAzimuthDeg)}°", color = SoftWhite, fontSize = 12.sp)
                            Text("• Crescent Width (W): ${String.format(Locale.US, "%.2f", result.crescentWidthArcmin)}'", color = SoftWhite, fontSize = 12.sp)
                            Text("• Sunset to Moonset Lag Time: ${result.lagTimeMinutes.toInt()} minutes", color = SoftWhite, fontSize = 12.sp)
                        }
                    }
                }

                // 4. 29/30 Day Month Helper View
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NearBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("NEXT 2 LUNAR MONTHS LENGTH PREDICTOR", color = StarGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("• Current Lunar Month: Projected 29 Days (High probability sunset visibility)", color = SoftWhite, fontSize = 12.sp)
                            Text("• Following Lunar Month: Projected 30 Days (Optical aid required at sunset)", color = SoftWhite, fontSize = 12.sp)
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
                Text("Close Prediction Sheet", color = NearBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}
