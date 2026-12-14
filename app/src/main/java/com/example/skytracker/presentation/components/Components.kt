package com.example.skytracker.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.network.ConnectivityStatus

@Composable
fun SourceBadge(
    source: DataSource,
    modifier: Modifier = Modifier
) {
    val (label, bgColor, textColor) = when (source) {
        DataSource.LIVE -> Triple("LIVE TELEMETRY", Color(0xFF00E676), Color.Black)
        DataSource.CACHED -> Triple("CACHED DATA", Color(0xFF00B0FF), Color.Black)
        DataSource.SIMULATED -> Triple("SIMULATED DATA", Color(0xFFFF1744), Color.White)
        DataSource.COMPUTED -> Triple("COMPUTED OFFLINE", Color(0xFFFFD700), Color.Black)
    }

    Surface(
        modifier = modifier.semantics {
            contentDescription = "Data source indicator: $label"
        },
        shape = RoundedCornerShape(4.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun FreshnessLabel(
    fetchedAtMillis: Long,
    modifier: Modifier = Modifier
) {
    val ageSeconds = (System.currentTimeMillis() - fetchedAtMillis) / 1000
    val text = if (ageSeconds < 5) "UPDATED JUST NOW" else "UPDATED ${ageSeconds}s AGO"

    Text(
        text = text,
        color = Color.LightGray,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier.semantics {
            contentDescription = "Data freshness: $text"
        }
    )
}

@Composable
fun ConnectivityChip(
    status: ConnectivityStatus,
    modifier: Modifier = Modifier
) {
    val (label, bgColor) = when (status) {
        ConnectivityStatus.ONLINE -> "ONLINE" to Color(0xFF00E676)
        ConnectivityStatus.OFFLINE -> "OFFLINE MODE" to Color(0xFFFF1744)
    }

    Surface(
        modifier = modifier.semantics {
            contentDescription = "Network connectivity status: $label"
        },
        shape = RoundedCornerShape(12.dp),
        color = bgColor.copy(alpha = 0.2f)
    ) {
        Text(
            text = "● $label",
            color = bgColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ConfidenceChip(
    level: ConfidenceLevel,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.semantics {
            contentDescription = "Sensor orientation confidence: ${level.label}"
        },
        shape = RoundedCornerShape(6.dp),
        color = Color.DarkGray
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${level.symbol} ",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = level.label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun LoadingState(
    message: String = "Loading...",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = "Loading indicator: $message" },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color(0xFF00B0FF))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = message, color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .semantics { contentDescription = "Error message: $message" },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "⚠️", fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = message, color = Color(0xFFFF1744), fontSize = 14.sp)
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B0FF))
                ) {
                    Text("Retry", color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .semantics { contentDescription = "Empty state message: $message" },
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, color = Color.Gray, fontSize = 14.sp)
    }
}
