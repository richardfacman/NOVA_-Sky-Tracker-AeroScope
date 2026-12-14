package com.example.skytracker.presentation.radar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.core.Horizontal
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold
import kotlin.math.cos
import kotlin.math.sin

data class RadarObject(
    val id: String,
    val name: String,
    val horizontal: Horizontal,
    val color: Color,
    val radiusDp: Float = 6f
)

@Composable
fun RadarCanvas(
    objects: List<RadarObject>,
    trueHeadingDeg: Float,
    isHeadingUp: Boolean,
    selectedTarget: RadarObject?,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "Native 2D polar sky radar chart displaying visible stars, planets, and compass horizon."
            }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxRadius = minOf(cx, cy) * 0.85f

        val rotationAngleDeg = if (isHeadingUp) -trueHeadingDeg else 0f

        // 1. Draw Compass Rings (Horizon circle at alt 0°, 30°, 60°)
        drawCircle(color = Color(0x3300B0FF), radius = maxRadius, style = Stroke(width = 2.dp.toPx()))
        drawCircle(color = Color(0x2200B0FF), radius = maxRadius * 0.66f, style = Stroke(width = 1.dp.toPx()))
        drawCircle(color = Color(0x1100B0FF), radius = maxRadius * 0.33f, style = Stroke(width = 1.dp.toPx()))

        // Crosshairs
        drawLine(Color(0x2200B0FF), Offset(cx - maxRadius, cy), Offset(cx + maxRadius, cy), strokeWidth = 1.dp.toPx())
        drawLine(Color(0x2200B0FF), Offset(cx, cy - maxRadius), Offset(cx, cy + maxRadius), strokeWidth = 1.dp.toPx())

        // 2. Cardinal Labels (N, E, S, W)
        drawCardinalLabels(cx, cy, maxRadius, rotationAngleDeg, textMeasurer)

        // 3. Draw Celestial Objects mapped to Polar Stereographic Coordinates
        for (obj in objects) {
            val alt = obj.horizontal.altitudeDeg
            if (alt < 0.0) continue // Subterranean objects hidden

            // Distance from center: alt=90° -> r=0; alt=0° -> r=maxRadius
            val r = ((90.0 - alt) / 90.0) * maxRadius
            val azRad = Math.toRadians(obj.horizontal.azimuthDeg + rotationAngleDeg)

            val px = cx + (r * sin(azRad)).toFloat()
            val py = cy - (r * cos(azRad)).toFloat()

            drawCircle(color = obj.color, radius = obj.radiusDp.dp.toPx(), center = Offset(px, py))

            // Text Label
            drawText(
                textMeasurer = textMeasurer,
                text = obj.name,
                topLeft = Offset(px + 8.dp.toPx(), py - 8.dp.toPx()),
                style = TextStyle(color = SoftWhite, fontSize = 10.sp)
            )
        }

        // 4. Draw Off-Screen Target Guiding Arrow if selected target is below horizon or off-view
        if (selectedTarget != null) {
            val alt = selectedTarget.horizontal.altitudeDeg
            if (alt < 0.0) {
                val azRad = Math.toRadians(selectedTarget.horizontal.azimuthDeg + rotationAngleDeg)
                val arrowX = cx + (maxRadius * sin(azRad)).toFloat()
                val arrowY = cy - (maxRadius * cos(azRad)).toFloat()

                // Draw pulsing gold arrow marker pointing outwards
                drawCircle(color = StarGold, radius = 8.dp.toPx(), center = Offset(arrowX, arrowY))
                drawText(
                    textMeasurer = textMeasurer,
                    text = "➜ ${selectedTarget.name} (BELOW HORIZON)",
                    topLeft = Offset(arrowX - 40.dp.toPx(), arrowY + 12.dp.toPx()),
                    style = TextStyle(color = StarGold, fontSize = 10.sp)
                )
            }
        }
    }
}

private fun DrawScope.drawCardinalLabels(
    cx: Float,
    cy: Float,
    maxRadius: Float,
    rotationAngleDeg: Float,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val cardinals = listOf("N" to 0f, "E" to 90f, "S" to 180f, "W" to 270f)
    val labelDist = maxRadius + 16.dp.toPx()

    for ((label, angle) in cardinals) {
        val rad = Math.toRadians((angle + rotationAngleDeg).toDouble())
        val lx = cx + (labelDist * sin(rad)).toFloat()
        val ly = cy - (labelDist * cos(rad)).toFloat()

        drawText(
            textMeasurer = textMeasurer,
            text = label,
            topLeft = Offset(lx - 6.dp.toPx(), ly - 8.dp.toPx()),
            style = TextStyle(color = CyanAccent, fontSize = 12.sp)
        )
    }
}
