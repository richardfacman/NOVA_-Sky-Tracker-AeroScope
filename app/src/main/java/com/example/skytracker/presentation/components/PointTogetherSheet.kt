package com.example.skytracker.presentation.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.guidance.EyesFreeGuidanceEngine
import com.example.skytracker.astronomy.sharing.PointTogetherEngine
import com.example.skytracker.astronomy.sharing.PointTogetherPayload
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointTogetherSheet(
    observer: Observer = Observer(23.8103, 90.4125),
    targetName: String = "Sirius",
    targetKind: String = "CELESTIAL",
    raDeg: Double = 101.28,
    decDeg: Double = -16.71,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf("SHARE") } // "SHARE" or "RECEIVE"
    var receivePayloadText by remember { mutableStateOf("") }
    var decodedPayload by remember { mutableStateOf<PointTogetherPayload?>(null) }
    var decodeError by remember { mutableStateOf<String?>(null) }

    // Generate Share Payload
    val encodedSharePayload = remember(targetName, targetKind, raDeg, decDeg) {
        PointTogetherEngine.encodePayload(
            targetKind = targetKind,
            targetId = targetName.uppercase(),
            targetName = targetName,
            raDeg = raDeg,
            decDeg = decDeg
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepNavy,
        modifier = modifier.semantics {
            contentDescription = "Point Together offline target sharing sheet."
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
                    Text("POINT TOGETHER", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Offline Target Sharing", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDismiss) {
                    Text("✕", color = SoftWhite, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mode Switcher (SHARE QR vs RECEIVE QR)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NearBlack, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { mode = "SHARE" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mode == "SHARE") CyanAccent else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Share Target QR", color = if (mode == "SHARE") NearBlack else SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { mode = "RECEIVE" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mode == "RECEIVE") CyanAccent else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Receive / Scan", color = if (mode == "RECEIVE") NearBlack else SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (mode == "SHARE") {
                // 1. Share Mode Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = NearBlack),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("TARGET: $targetName ($targetKind)", color = StarGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("RA: ${String.format(Locale.US, "%.2f", raDeg)}° | Dec: ${String.format(Locale.US, "%.2f", decDeg)}°", color = SoftWhite, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("OFFLINE QR CODE PAYLOAD:", color = CyanAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Surface(
                            color = DeepNavy,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(encodedSharePayload, color = Color.LightGray, fontSize = 9.sp, modifier = Modifier.padding(8.dp))
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFF00E676).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🔒 SENDER PRIVACY GUARANTEE: Sender location coordinates are NEVER transmitted in shared payload. Receiver computes local Alt/Az independently.",
                                color = Color(0xFF00E676),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            } else {
                // 2. Receive Mode Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = NearBlack),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("DECODE RECEIVED QR PAYLOAD", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = receivePayloadText,
                            onValueChange = { receivePayloadText = it },
                            placeholder = { Text("Paste or Scan QR Payload...", color = Color.Gray) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanAccent,
                                unfocusedBorderColor = Color.Gray,
                                focusedTextColor = SoftWhite,
                                unfocusedTextColor = SoftWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val res = PointTogetherEngine.decodePayload(receivePayloadText)
                                if (res.isSuccess) {
                                    decodedPayload = res.getOrNull()
                                    decodeError = null
                                } else {
                                    decodedPayload = null
                                    decodeError = res.exceptionOrNull()?.message ?: "Invalid QR payload"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Decode & Track Target", color = NearBlack, fontWeight = FontWeight.Bold)
                        }

                        if (decodeError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("⚠️ ${decodeError!!}", color = Color(0xFFFF1744), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (decodedPayload != null) {
                            val payload = decodedPayload!!
                            val jd = JulianDate.fromEpochMillis(System.currentTimeMillis())
                            val (recAlt, recAz) = PointTogetherEngine.computeReceiverTargetGeometry(payload, observer, jd)
                            val guidance = EyesFreeGuidanceEngine.calculateGuidance(recAz, recAlt, 180f, 30f)

                            Spacer(modifier = Modifier.height(12.dp))
                            Text("TARGET: ${payload.targetName}", color = StarGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Local Alt: ${recAlt.toInt()}° | Az: ${recAz.toInt()}°", color = CyanAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Eyes-Free Cue: ${guidance.talkBackAnnouncement}", color = SoftWhite, fontSize = 11.sp)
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
                Text("Close Point Together", color = SoftWhite)
            }
        }
    }
}
