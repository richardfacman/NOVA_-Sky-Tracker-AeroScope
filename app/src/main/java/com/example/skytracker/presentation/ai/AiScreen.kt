package com.example.skytracker.presentation.ai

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import com.example.skytracker.presentation.components.EmptyState
import com.example.skytracker.presentation.components.ErrorState
import com.example.skytracker.presentation.components.LoadingState
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScreen(
    state: AiUiState,
    onSendMessage: (String) -> Unit,
    onToggleSendLocation: (Boolean) -> Unit,
    onToggleExpandMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val suggestedQuestions = listOf(
        "Why is Sirius bright?",
        "What am I looking at?",
        "Why can't I see stars?",
        "What should I observe tonight?",
        "Where should I point my phone?"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("NOVA AI SPATIAL COPILOT", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
            // 1. Privacy Banner & Location Toggle
            val isLocationEnabled = when (state) {
                is AiUiState.Success -> state.sendLocation
                else -> true
            }

            Surface(
                color = DeepNavy,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Share Coarse Geohash (~5km):", color = SoftWhite, fontSize = 12.sp)
                        Switch(
                            checked = isLocationEnabled,
                            onCheckedChange = onToggleSendLocation,
                            colors = SwitchDefaults.colors(checkedThumbColor = CyanAccent)
                        )
                    }
                    Text(
                        text = if (isLocationEnabled) "Privacy: Coarse Geohash wh50v (~5km) & celestial metrics sent." else "Privacy: Location sharing disabled. No location sent.",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Suggested Questions Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(suggestedQuestions) { q ->
                    Surface(
                        color = DeepNavy,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.clickable { onSendMessage(q) }
                    ) {
                        Text(
                            text = q,
                            color = CyanAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Main Chat Stream View
            Box(modifier = Modifier.weight(1f)) {
                when (state) {
                    is AiUiState.Loading -> LoadingState(message = "NOVA AI analyzing grounded telemetry...")
                    is AiUiState.Error -> ErrorState(message = state.message)
                    is AiUiState.RateLimited -> ErrorState(message = state.message)
                    is AiUiState.Success, is AiUiState.Idle -> {
                        val messages = (state as? AiUiState.Success)?.messages ?: emptyList()
                        if (messages.isEmpty()) {
                            EmptyState(
                                message = "Ask NOVA AI any astronomy or flight tracking query above.",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(messages) { msg ->
                                    ChatMessageItem(
                                        msg = msg,
                                        onExpandToggle = { onToggleExpandMessage(msg.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask NOVA AI...", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
                ) {
                    Text("Send", color = NearBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ChatMessageItem(
    msg: ChatMessage,
    onExpandToggle: () -> Unit
) {
    val isUser = msg.role == "user"

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            color = if (isUser) DeepNavy else NearBlack,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .semantics {
                    contentDescription = "${msg.role} message: ${msg.conciseAnswer}"
                }
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (isUser) "YOU" else "NOVA AI COPILOT",
                    color = if (isUser) StarGold else CyanAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg.conciseAnswer,
                    color = SoftWhite,
                    fontSize = 13.sp
                )

                if (!isUser && msg.explainMore != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    if (msg.isExpanded) {
                        Text(
                            text = msg.explainMore,
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Sources: " + msg.sources.joinToString(", "),
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }

                    Text(
                        text = if (msg.isExpanded) "Show Less ▲" else "Explain More ▼",
                        color = CyanAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onExpandToggle() }
                            .padding(top = 4.dp)
                    )
                }
            }
        }
    }
}
