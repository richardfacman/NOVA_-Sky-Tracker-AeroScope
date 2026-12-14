package com.example.skytracker.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ConnectivityStatus {
    OFFLINE,
    ONLINE
}

interface ConnectivityMonitor {
    val status: StateFlow<ConnectivityStatus>
}

class FakeConnectivityMonitor(
    initialStatus: ConnectivityStatus = ConnectivityStatus.ONLINE
) : ConnectivityMonitor {
    private val _status = MutableStateFlow(initialStatus)
    override val status: StateFlow<ConnectivityStatus> = _status.asStateFlow()

    fun setStatus(newStatus: ConnectivityStatus) {
        _status.value = newStatus
    }
}
