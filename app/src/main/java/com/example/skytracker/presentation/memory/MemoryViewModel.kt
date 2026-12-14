package com.example.skytracker.presentation.memory

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skytracker.data.database.ObservationDao
import com.example.skytracker.data.database.ObservationWithReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.File

class MemoryViewModel(
    private val observationDao: ObservationDao
) : ViewModel() {

    private val _uiState = MutableStateFlow<MemoryUiState>(MemoryUiState.Loading)
    val uiState: StateFlow<MemoryUiState> = _uiState.asStateFlow()

    private var currentFilter = "ALL"

    init {
        loadObservations()
    }

    fun setFilter(objectType: String) {
        currentFilter = objectType
        loadObservations()
    }

    fun selectObservation(item: ObservationWithReceipt?) {
        val state = _uiState.value
        if (state is MemoryUiState.Success) {
            _uiState.value = state.copy(selectedObservation = item)
        }
    }

    fun saveNotes(observationId: String, notes: String) {
        viewModelScope.launch {
            observationDao.updateNotes(observationId, notes)
            selectObservation(null)
        }
    }

    fun deleteObservation(observationId: String) {
        viewModelScope.launch {
            observationDao.deleteObservation(observationId)
            selectObservation(null)
        }
    }

    fun deleteAllObservations() {
        viewModelScope.launch {
            observationDao.deleteAllObservations()
            selectObservation(null)
        }
    }

    fun exportCsv(context: Context) {
        val state = _uiState.value
        if (state !is MemoryUiState.Success || state.observations.isEmpty()) return

        viewModelScope.launch {
            val csvHeader = "ObservationID,TargetName,ObjectType,Timestamp,CoarseGeohash,AltitudeDeg,AzimuthDeg,VisibilityScore,Confidence,Notes,ReceiptID,SHA256Hash\n"
            val csvBody = state.observations.joinToString("\n") { item ->
                val obs = item.observation
                val rc = item.receipt
                val cleanNotes = obs.notes.replace(",", " ")
                "${obs.id},${obs.targetName},${obs.objectType},${obs.timestamp},${obs.geohash},${obs.altitudeDeg},${obs.azimuthDeg},${obs.visibilityScore},${obs.confidenceLevel},\"$cleanNotes\",${rc?.receiptId ?: ""},${rc?.sha256Hash ?: ""}"
            }

            val file = File(context.cacheDir, "my_sky_journey_export.csv")
            file.writeText(csvHeader + csvBody)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export Sky Journey CSV"))
        }
    }

    private fun loadObservations() {
        viewModelScope.launch {
            val flow = if (currentFilter == "ALL") {
                observationDao.getAllObservationsWithReceipts()
            } else {
                observationDao.getObservationsByType(currentFilter)
            }

            flow.catch { e ->
                _uiState.value = MemoryUiState.Error("Failed to load sky journal: ${e.message}")
            }.collect { items ->
                _uiState.value = MemoryUiState.Success(
                    observations = items,
                    filterObjectType = currentFilter
                )
            }
        }
    }
}
