package com.example.skytracker.presentation.ai

data class ChatMessage(
    val id: String,
    val role: String, // "user" or "assistant"
    val conciseAnswer: String,
    val explainMore: String? = null,
    val isExpanded: Boolean = false,
    val sources: List<String> = emptyList(),
    val timestampMs: Long = System.currentTimeMillis()
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class RateLimited(val message: String = "Daily rate limit reached. Re-arm in 24 hours.") : AiUiState
    data class Error(val message: String) : AiUiState
    data class Success(
        val messages: List<ChatMessage>,
        val sendLocation: Boolean = true,
        val isOfflineMode: Boolean = false
    ) : AiUiState
}
