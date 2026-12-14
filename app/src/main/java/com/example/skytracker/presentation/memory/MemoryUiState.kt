package com.example.skytracker.presentation.memory

import com.example.skytracker.data.database.ObservationWithReceipt

sealed interface MemoryUiState {
    data object Loading : MemoryUiState

    data class Error(val message: String) : MemoryUiState

    data class Success(
        val observations: List<ObservationWithReceipt>,
        val filterObjectType: String = "ALL",
        val selectedObservation: ObservationWithReceipt? = null
    ) : MemoryUiState
}
