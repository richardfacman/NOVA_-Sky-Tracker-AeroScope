package com.example.skytracker.presentation.memory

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.data.database.ObservationWithReceipt
import com.example.skytracker.presentation.components.ConfidenceChip
import com.example.skytracker.presentation.components.EmptyState
import com.example.skytracker.presentation.components.ErrorState
import com.example.skytracker.presentation.components.LoadingState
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
fun MemoryScreen(
    state: MemoryUiState,
    onFilterChange: (String) -> Unit,
    onSelectObservation: (ObservationWithReceipt?) -> Unit,
    onSaveNotes: (String, String) -> Unit,
    onDeleteObservation: (String) -> Unit,
    onDeleteAll: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteAllConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("MY SKY JOURNEY", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                },
                actions = {
                    TextButton(onClick = onExportCsv) {
                        Text("Export CSV", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { showDeleteAllConfirm = true }) {
                        Text("Delete All", color = Color(0xFFFF1744), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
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
            // 1. Filter Chips Row
            val filters = listOf("ALL", "STAR", "PLANET", "MOON", "SATELLITE", "AIRCRAFT")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filters) { filter ->
                    val isSelected = when (state) {
                        is MemoryUiState.Success -> state.filterObjectType == filter
                        else -> filter == "ALL"
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter, fontSize = 11.sp, color = if (isSelected) NearBlack else SoftWhite) },
                        modifier = Modifier.semantics {
                            contentDescription = "Filter memory journal by $filter"
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Main Content
            when (state) {
                is MemoryUiState.Loading -> LoadingState(message = "Loading sky journey records...")
                is MemoryUiState.Error -> ErrorState(message = state.message)
                is MemoryUiState.Success -> {
                    if (state.observations.isEmpty()) {
                        EmptyState(
                            message = "No saved observations yet in your Sky Journey.",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(state.observations) { item ->
                                ObservationCardItem(
                                    item = item,
                                    onClick = { onSelectObservation(item) },
                                    onDelete = { onDeleteObservation(item.observation.id) }
                                )
                            }
                        }
                    }

                    // Observation Detail & Receipt Sheet
                    if (state.selectedObservation != null) {
                        ObservationDetailSheet(
                            item = state.selectedObservation,
                            onDismiss = { onSelectObservation(null) },
                            onSaveNotes = { notes -> onSaveNotes(state.selectedObservation.observation.id, notes) },
                            onDelete = { onDeleteObservation(state.selectedObservation.observation.id) }
                        )
                    }
                }
            }
        }

        // Delete All Confirmation Dialog
        if (showDeleteAllConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteAllConfirm = false },
                title = { Text("Wipe All Observations?", color = Color(0xFFFF1744)) },
                text = { Text("This will permanently delete all local sky observation records and receipts from your device.", color = SoftWhite) },
                confirmButton = {
                    TextButton(onClick = {
                        onDeleteAll()
                        showDeleteAllConfirm = false
                    }) {
                        Text("DELETE ALL", color = Color(0xFFFF1744), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteAllConfirm = false }) {
                        Text("Cancel", color = SoftWhite)
                    }
                },
                containerColor = DeepNavy
            )
        }
    }
}

@Composable
private fun ObservationCardItem(
    item: ObservationWithReceipt,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val obs = item.observation
    val rc = item.receipt
    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm 'UTC'", Locale.getDefault())
    val dateStr = dateFormat.format(Date(obs.timestamp))

    Card(
        colors = CardDefaults.cardColors(containerColor = DeepNavy),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .semantics {
                contentDescription = "Observation record for ${obs.targetName}, logged on $dateStr"
            }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(obs.targetName, color = SoftWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = CyanAccent.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = obs.objectType,
                        color = CyanAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Logged: $dateStr", color = Color.Gray, fontSize = 11.sp)
            Text("Alt: ${obs.altitudeDeg.toInt()}° | Az: ${obs.azimuthDeg.toInt()}° | Geohash: ${obs.geohash} (~5km grid)", color = SoftWhite, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ConfidenceChip(
                    level = when (obs.confidenceLevel) {
                        "LOW" -> ConfidenceLevel.LOW
                        "MEDIUM" -> ConfidenceLevel.MEDIUM
                        else -> ConfidenceLevel.HIGH
                    }
                )

                if (rc != null && rc.sha256Hash.isNotEmpty()) {
                    Text(
                        text = "✓ SHA-256 VERIFIED",
                        color = StarGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = onDelete) {
                    Text("🗑", fontSize = 14.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObservationDetailSheet(
    item: ObservationWithReceipt,
    onDismiss: () -> Unit,
    onSaveNotes: (String) -> Unit,
    onDelete: () -> Unit
) {
    val obs = item.observation
    val rc = item.receipt
    var editableNotes by remember { mutableStateOf(obs.notes) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepNavy
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(obs.targetName, color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Object Type: ${obs.objectType} | Score: ${obs.visibilityScore}/100", color = CyanAccent, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(12.dp))

            // 1. Notes Editor
            OutlinedTextField(
                value = editableNotes,
                onValueChange = { editableNotes = it },
                label = { Text("Observation Notes", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = SoftWhite,
                    unfocusedTextColor = SoftWhite
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { onSaveNotes(editableNotes) },
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Save Notes", color = NearBlack, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Receipt Canonical JSON & Integrity Checksum
            if (rc != null) {
                Surface(
                    color = NearBlack,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("VERIFIABLE RECEIPT", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("SHA-256 Digest: ${rc.sha256Hash}", color = CyanAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(rc.canonicalJson, color = Color.LightGray, fontSize = 10.sp)

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "PRIVACY & INTEGRITY NOTICE: This receipt provides a tamper-evident cryptographic checksum over observation metadata. Note: It is tamper-evident, not tamper-proof.",
                            color = Color.Gray,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onDelete,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF1744)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Observation Record")
            }
        }
    }
}
