package com.example.skytracker.presentation.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MissionsUiState(
    val missions: List<UserMissionState> = emptyList(),
    val totalXp: Int = 0,
    val activeStreakDays: Int = 1
)

class MissionsViewModel(
    private val repository: MissionsRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.seedInitialMissionsIfEmpty()
        }
    }

    val uiState: StateFlow<MissionsUiState> = repository.userMissions.map { list ->
        val totalXp = list.filter { it.isCompleted }.sumOf { it.xpReward }
        MissionsUiState(
            missions = list,
            totalXp = totalXp,
            activeStreakDays = if (totalXp > 0) 3 else 1
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MissionsUiState()
    )

    fun completeMissionStep(missionId: String, targetCount: Int) {
        viewModelScope.launch {
            repository.updateMissionProgress(missionId, targetCount, targetCount)
        }
    }
}
