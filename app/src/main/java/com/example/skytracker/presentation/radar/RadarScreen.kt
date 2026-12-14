package com.example.skytracker.presentation.radar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.skytracker.astronomy.catalog.StarCatalog
import com.example.skytracker.astronomy.core.Horizontal
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.Planet
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.presentation.components.ConfidenceChip
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadarScreen(
    observer: Observer = Observer(23.8103, 90.4125),
    trueHeadingDeg: Float = 180f,
    confidenceLevel: ConfidenceLevel = ConfidenceLevel.HIGH,
    onSaveObservation: (targetName: String, objectType: String, altDeg: Double, azDeg: Double) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var isHeadingUp by remember { mutableStateOf(true) }
    var selectedTargetId by remember { mutableStateOf("HR2491") } // Default Sirius
    var targetMenuExpanded by remember { mutableStateOf(false) }

    val currentTime = System.currentTimeMillis()
    val jd = JulianDate.fromEpochMillis(currentTime)

    // Build list of RadarObjects from ephemeris
    val radarObjects: List<RadarObject> = remember(observer, currentTime) {
        val list = mutableListOf<RadarObject>()

        // Moon
        val moonEq = AstroEngine.calculateMoonPosition(jd, observer)
        val moonH = AstroEngine.equatorialToHorizontal(moonEq, observer, jd)
        list.add(RadarObject("MOON", "Moon", moonH, StarGold, 8f))

        // Planets
        Planet.entries.forEach { p ->
            val pEq = AstroEngine.calculatePlanetPosition(p, jd)
            val pH = AstroEngine.equatorialToHorizontal(pEq, observer, jd)
            list.add(RadarObject(p.name, p.name, pH, CyanAccent, 6f))
        }

        // Major Catalog Stars
        StarCatalog.STARS.forEach { star ->
            val horiz = AstroEngine.equatorialToHorizontal(star.toEquatorial(), observer, jd)
            list.add(RadarObject(star.id, star.name, horiz, SoftWhite, 5f))
        }

        list
    }

    val selectedTarget = radarObjects.find { it.id == selectedTargetId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("NATIVE 2D SKY RADAR", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                },
                actions = {
                    ConfidenceChip(level = confidenceLevel)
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
            // Control Bar: Heading-Up vs North-Up Toggle & Target Picker & Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Orientation Mode Switcher
                Button(
                    onClick = { isHeadingUp = !isHeadingUp },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                    modifier = Modifier.semantics {
                        contentDescription = "Toggle radar orientation mode: currently ${if (isHeadingUp) "Heading-Up" else "North-Up"}"
                    }
                ) {
                    Text(
                        text = if (isHeadingUp) "HEADING-UP" else "NORTH-UP",
                        color = CyanAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Target Selector Dropdown
                Box {
                    OutlinedButton(
                        onClick = { targetMenuExpanded = true },
                        modifier = Modifier.semantics {
                            contentDescription = "Select target object for off-screen guiding arrow: currently ${selectedTarget?.name ?: "Sirius"}"
                        }
                    ) {
                        Text(
                            text = "TARGET: ${selectedTarget?.name ?: "SIRIUS"}",
                            color = StarGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    DropdownMenu(
                        expanded = targetMenuExpanded,
                        onDismissRequest = { targetMenuExpanded = false },
                        modifier = Modifier.background(DeepNavy)
                    ) {
                        radarObjects.take(8).forEach { obj ->
                            DropdownMenuItem(
                                text = { Text(obj.name, color = SoftWhite, fontSize = 13.sp) },
                                onClick = {
                                    selectedTargetId = obj.id
                                    targetMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Save Observation Button
                Button(
                    onClick = {
                        val target = selectedTarget
                        if (target != null) {
                            onSaveObservation(
                                target.name,
                                "STAR",
                                target.horizontal.altitudeDeg,
                                target.horizontal.azimuthDeg
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                    modifier = Modifier.semantics {
                        contentDescription = "Save selected target to Sky Journey observation journal"
                    }
                ) {
                    Text("LOG", color = NearBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Radar Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                RadarCanvas(
                    objects = radarObjects,
                    trueHeadingDeg = trueHeadingDeg,
                    isHeadingUp = isHeadingUp,
                    selectedTarget = selectedTarget,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Radar Status Bar
            Surface(
                color = DeepNavy,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "HEADING: ${trueHeadingDeg.toInt()}°",
                        color = SoftWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "VISIBLE OBJECTS: ${radarObjects.count { it.horizontal.altitudeDeg > 0 }}",
                        color = CyanAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
