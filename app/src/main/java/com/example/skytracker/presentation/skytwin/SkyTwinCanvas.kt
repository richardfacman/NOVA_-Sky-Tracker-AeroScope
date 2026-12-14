package com.example.skytracker.presentation.skytwin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.astronomy.catalog.StarCatalog
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.Planet
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.SoftWhite
import kotlin.math.cos
import kotlin.math.sin

data class ConstellationLine(
    val star1Id: String,
    val star2Id: String
)

@Composable
fun SkyTwinCanvas(
    observer: Observer,
    julianDate: JulianDate,
    confidenceLevel: ConfidenceLevel = ConfidenceLevel.HIGH,
    modifier: Modifier = Modifier
) {
    var panAzimuthDeg by remember { mutableFloatStateOf(180f) }
    var panPitchDeg by remember { mutableFloatStateOf(45f) }
    var fovScale by remember { mutableFloatStateOf(1.0f) } // 0.5 (zoom in) to 2.0 (zoom out)

    val textMeasurer = rememberTextMeasurer()

    // Constellation lines definitions (Orion & Ursa Major)
    val constellationLines = remember {
        listOf(
            ConstellationLine("HR2061", "HR1790"), // Betelgeuse to Bellatrix
            ConstellationLine("HR1790", "HR1903"), // Bellatrix to Rigel
            ConstellationLine("HR1903", "HR2004"), // Rigel to Saiph
            ConstellationLine("HR2004", "HR2061"), // Saiph to Betelgeuse
            ConstellationLine("HR4295", "HR4301"), // Merak to Dubhe (Ursa Major)
            ConstellationLine("HR4301", "HR4660"), // Dubhe to Megrez
            ConstellationLine("HR4660", "HR4554")  // Megrez to Phecda
        )
    }

    // Compute Horizontal positions at time julianDate for observer
    val starPositions = remember(julianDate, observer) {
        StarCatalog.STARS.map { star ->
            val horiz = AstroEngine.equatorialToHorizontal(star.toEquatorial(), observer, julianDate)
            star to horiz
        }
    }

    val planetPositions = remember(julianDate, observer) {
        Planet.entries.map { planet ->
            val eq = AstroEngine.calculatePlanetPosition(planet, julianDate)
            val horiz = AstroEngine.equatorialToHorizontal(eq, observer, julianDate)
            planet to horiz
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "Native Sky Twin 3D celestial dome renderer showing stars, planets, and constellation lines."
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    panAzimuthDeg = (panAzimuthDeg - pan.x * 0.2f + 360f) % 360f
                    panPitchDeg = (panPitchDeg + pan.y * 0.2f).coerceIn(0f, 90f)
                    fovScale = (fovScale / zoom).coerceIn(0.5f, 2.0f)
                }
            }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxRadius = minOf(cx, cy) * 0.85f * fovScale

        // 1. Draw Horizon Ring & Cardinals
        drawCircle(color = Color(0x3300B0FF), radius = maxRadius, style = Stroke(width = 2.dp.toPx()))
        drawCircle(color = Color(0x2200B0FF), radius = maxRadius * 0.5f, style = Stroke(width = 1.dp.toPx()))

        // 2. Draw Constellation Connection Lines
        for (line in constellationLines) {
            val star1 = starPositions.find { it.first.id == line.star1Id }
            val star2 = starPositions.find { it.first.id == line.star2Id }

            if (star1 != null && star2 != null) {
                val h1 = star1.second
                val h2 = star2.second

                if (h1.altitudeDeg > 0 && h2.altitudeDeg > 0) {
                    val r1 = ((90.0 - h1.altitudeDeg) / 90.0) * maxRadius
                    val r2 = ((90.0 - h2.altitudeDeg) / 90.0) * maxRadius

                    val azRad1 = Math.toRadians(h1.azimuthDeg - panAzimuthDeg)
                    val azRad2 = Math.toRadians(h2.azimuthDeg - panAzimuthDeg)

                    val p1 = Offset(cx + (r1 * sin(azRad1)).toFloat(), cy - (r1 * cos(azRad1)).toFloat())
                    val p2 = Offset(cx + (r2 * sin(azRad2)).toFloat(), cy - (r2 * cos(azRad2)).toFloat())

                    drawLine(color = Color(0x6600B0FF), start = p1, end = p2, strokeWidth = 1.dp.toPx())
                }
            }
        }

        // 3. Draw Stars
        for ((star, horiz) in starPositions) {
            val alt = horiz.altitudeDeg
            if (alt < 0.0) continue

            val r = ((90.0 - alt) / 90.0) * maxRadius
            val azRad = Math.toRadians(horiz.azimuthDeg - panAzimuthDeg)

            val px = cx + (r * sin(azRad)).toFloat()
            val py = cy - (r * cos(azRad)).toFloat()

            val radiusPx = (6.0 - star.vMag.toDouble()).coerceIn(2.0, 8.0).dp.toPx()
            drawCircle(color = SoftWhite, radius = radiusPx, center = Offset(px, py))

            if (star.vMag < 1.0f) {
                drawText(
                    textMeasurer = textMeasurer,
                    text = star.name,
                    topLeft = Offset(px + 6.dp.toPx(), py - 6.dp.toPx()),
                    style = TextStyle(color = SoftWhite, fontSize = 10.sp)
                )
            }
        }

        // 4. Draw Planets
        for ((planet, horiz) in planetPositions) {
            val alt = horiz.altitudeDeg
            if (alt < 0.0) continue

            val r = ((90.0 - alt) / 90.0) * maxRadius
            val azRad = Math.toRadians(horiz.azimuthDeg - panAzimuthDeg)

            val px = cx + (r * sin(azRad)).toFloat()
            val py = cy - (r * cos(azRad)).toFloat()

            drawCircle(color = CyanAccent, radius = 6.dp.toPx(), center = Offset(px, py))
            drawText(
                textMeasurer = textMeasurer,
                text = planet.name,
                topLeft = Offset(px + 8.dp.toPx(), py - 8.dp.toPx()),
                style = TextStyle(color = CyanAccent, fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            )
        }
    }
}
