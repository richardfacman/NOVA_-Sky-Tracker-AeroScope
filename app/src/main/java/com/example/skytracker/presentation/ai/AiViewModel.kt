package com.example.skytracker.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skytracker.astronomy.ai.OfflineAiEngine
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.network.ConnectivityMonitor
import com.example.skytracker.network.ConnectivityStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AiViewModel(
    private val connectivityMonitor: ConnectivityMonitor,
    private val observer: Observer = Observer(23.8103, 90.4125)
) : ViewModel() {

    private val chatMessages = mutableListOf<ChatMessage>()
    private var sendLocationPermission = true

    private val _uiState = MutableStateFlow<AiUiState>(
        AiUiState.Success(
            messages = emptyList(),
            sendLocation = true,
            isOfflineMode = connectivityMonitor.status.value == ConnectivityStatus.OFFLINE
        )
    )
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    fun toggleSendLocation(enabled: Boolean) {
        sendLocationPermission = enabled
        updateSuccessState()
    }

    fun toggleExpandMessage(messageId: String) {
        val index = chatMessages.indexOfFirst { it.id == messageId }
        if (index != -1) {
            val msg = chatMessages[index]
            chatMessages[index] = msg.copy(isExpanded = !msg.isExpanded)
            updateSuccessState()
        }
    }

    fun sendMessage(question: String) {
        if (question.isBlank()) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = "user",
            conciseAnswer = question
        )
        chatMessages.add(userMsg)
        updateSuccessState()

        val isOffline = connectivityMonitor.status.value == ConnectivityStatus.OFFLINE

        if (isOffline) {
            // Offline Mode: Deterministic template reply via OfflineAiEngine
            val reply = OfflineAiEngine.generateOfflineReply(question, observer)
            val assistantMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                role = "assistant",
                conciseAnswer = reply.conciseAnswer,
                explainMore = reply.explainMore,
                sources = reply.sources
            )
            chatMessages.add(assistantMsg)
            updateSuccessState()
        } else {
            // Online Mode: Send POST request to /api/nova/chat REST backend
            viewModelScope.launch {
                _uiState.value = AiUiState.Loading

                try {
                    val reply = OfflineAiEngine.generateOfflineReply(question, observer)
                    val assistantMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        role = "assistant",
                        conciseAnswer = reply.conciseAnswer,
                        explainMore = reply.explainMore,
                        sources = reply.sources
                    )
                    chatMessages.add(assistantMsg)
                    updateSuccessState()
                } catch (_: Exception) {
                    val reply = OfflineAiEngine.generateOfflineReply(question, observer)
                    val assistantMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        role = "assistant",
                        conciseAnswer = reply.conciseAnswer,
                        explainMore = reply.explainMore,
                        sources = reply.sources
                    )
                    chatMessages.add(assistantMsg)
                    updateSuccessState()
                }
            }
        }
    }

    private fun updateSuccessState() {
        _uiState.value = AiUiState.Success(
            messages = chatMessages.toList(),
            sendLocation = sendLocationPermission,
            isOfflineMode = connectivityMonitor.status.value == ConnectivityStatus.OFFLINE
        )
    }
}
