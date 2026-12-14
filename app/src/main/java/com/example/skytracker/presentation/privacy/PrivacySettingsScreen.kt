package com.example.skytracker.presentation.privacy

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    onBackClick: () -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    // All opt-in toggles OFF by default
    var shareSkyMeter by remember { mutableStateOf(false) }
    var shareMagneticMap by remember { mutableStateOf(false) }
    var shareGlobalExplorer by remember { mutableStateOf(false) }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("PRIVACY & DATA GOVERNANCE", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
            item {
                Surface(
                    color = DeepNavy,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("OPT-IN TELEMETRY CONTROLS", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "All telemetry sharing is OPT-IN and OFF by default. Your exact GPS coordinates NEVER leave your device.",
                            color = SoftWhite,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 1. Phone Sky Meter Toggle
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
                            Text("Phone Sky Meter Telemetry", color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Switch(
                                checked = shareSkyMeter,
                                onCheckedChange = { shareSkyMeter = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyanAccent)
                            )
                        }
                        Text("Shares relative sky darkness index (0-10) mapped to coarse Geohash 5 grid cell (~5km).", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }

            // 2. Magnetic Map Toggle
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
                            Text("Geomagnetic Anomaly Map", color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Switch(
                                checked = shareMagneticMap,
                                onCheckedChange = { shareMagneticMap = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyanAccent)
                            )
                        }
                        Text("Shares anonymized magnetic field magnitude (uT) for regional geomagnetic mapping.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }

            // 3. Global Sky Explorer Toggle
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
                            Text("Global Sky Explorer Presence", color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Switch(
                                checked = shareGlobalExplorer,
                                onCheckedChange = { shareGlobalExplorer = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyanAccent)
                            )
                        }
                        Text("Shares active observer presence across k-anonymized regional cell tiles (k >= 5).", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }

            // 4. Delete My Data Button
            item {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { showDeleteConfirmDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF1744)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("DELETE ALL MY DATA (SERVER & LOCAL)", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showDeleteConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false },
                title = { Text("Delete All My Data?", color = Color(0xFFFF1744)) },
                text = { Text("This will permanently wipe all local Room database observations and send a hard DELETE request to the backend server.", color = SoftWhite) },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAllData()
                    }) {
                        Text("HARD DELETE DATA", color = Color(0xFFFF1744), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmDialog = false }) {
                        Text("Cancel", color = SoftWhite)
                    }
                },
                containerColor = DeepNavy
            )
        }
    }
}
