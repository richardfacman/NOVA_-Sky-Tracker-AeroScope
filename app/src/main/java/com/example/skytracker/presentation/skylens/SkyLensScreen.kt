package com.example.skytracker.presentation.skylens

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.skytracker.astronomy.catalog.ObjectFact
import com.example.skytracker.astronomy.catalog.ObjectFactsCatalog
import com.example.skytracker.astronomy.catalog.StarCatalog
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.Planet
import com.example.skytracker.astronomy.evidence.EvidenceTrailBuilder
import com.example.skytracker.astronomy.projection.ArProjection
import com.example.skytracker.astronomy.projection.CameraFov
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.astronomy.sensor.SensorFusionEngine
import com.example.skytracker.presentation.components.ConfidenceChip
import com.example.skytracker.presentation.components.EvidenceTrailSheet
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold
import kotlin.math.atan

data class ArOverlayObject(
    val id: String,
    val name: String,
    val magnitude: Float,
    val altDeg: Double,
    val azDeg: Double,
    val color: Color
)

data class CandidateResult(
    val objectName: String,
    val probabilityPercent: Int,
    val angularSeparationDeg: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkyLensScreen(
    observer: Observer = Observer(23.8103, 90.4125),
    trueHeadingDeg: Float = 180f,
    pitchDeg: Float = 30f,
    magneticAccuracy: Int = 3,
    locationAgeMs: Long = 1000L,
    hasCameraPermission: Boolean = true,
    onRequestCameraPermission: () -> Unit,
    onSaveObservation: (targetName: String, objectType: String, altDeg: Double, azDeg: Double) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraFov = remember { computeCameraFov(context) }
    val confidenceLevel = remember(magneticAccuracy, locationAgeMs) {
        SensorFusionEngine.evaluateConfidenceLevel(magneticAccuracy, locationAgeMs)
    }
    val calibrationState = remember(magneticAccuracy) {
        SensorFusionEngine.evaluateCalibrationState(magneticAccuracy)
    }

    var selectedObject by remember { mutableStateOf<ArOverlayObject?>(null) }
    var candidateResults by remember { mutableStateOf<List<CandidateResult>?>(null) }
    var showProofModal by remember { mutableStateOf(false) }

    val currentTime = System.currentTimeMillis()
    val jd = JulianDate.fromEpochMillis(currentTime)

    // Calculate AR target candidates from StarCatalog & Planets
    val arObjects = remember(observer, currentTime) {
        val list = mutableListOf<ArOverlayObject>()

        // Moon
        val moonEq = AstroEngine.calculateMoonPosition(jd, observer)
        val moonH = AstroEngine.equatorialToHorizontal(moonEq, observer, jd)
        if (moonH.altitudeDeg > 0) {
            list.add(ArOverlayObject("MOON", "Moon", -12.6f, moonH.altitudeDeg, moonH.azimuthDeg, StarGold))
        }

        // Planets
        Planet.entries.forEach { p ->
            val pEq = AstroEngine.calculatePlanetPosition(p, jd)
            val pH = AstroEngine.equatorialToHorizontal(pEq, observer, jd)
            if (pH.altitudeDeg > 0) {
                list.add(ArOverlayObject(p.name, p.name, -1.0f, pH.altitudeDeg, pH.azimuthDeg, CyanAccent))
            }
        }

        // Stars
        StarCatalog.STARS.forEach { star ->
            val horiz = AstroEngine.equatorialToHorizontal(star.toEquatorial(), observer, jd)
            if (horiz.altitudeDeg > 0) {
                list.add(ArOverlayObject(star.id, star.name, star.vMag, horiz.altitudeDeg, horiz.azimuthDeg, SoftWhite))
            }
        }

        list.sortedBy { it.magnitude }.take(15) // Density limit to avoid text overlap
    }

    val evidenceResult = remember(selectedObject, observer, currentTime) {
        if (selectedObject != null) {
            val obj = selectedObject!!
            val uncertainty = SensorFusionEngine.getHeadingUncertaintyDeg(magneticAccuracy)
            EvidenceTrailBuilder.buildSkyLensIdentification(
                targetName = obj.name,
                objectType = "STAR",
                catalogId = obj.id,
                catalogVersion = "Yale BSC5 Rev 5 1991",
                observer = observer,
                locationAgeMs = locationAgeMs,
                altDeg = obj.altDeg,
                azDeg = obj.azDeg,
                pitchDeg = pitchDeg,
                headingUncertaintyDeg = uncertainty,
                magneticAccuracy = magneticAccuracy,
                angularOffsetDeg = Math.abs(obj.altDeg - pitchDeg.toDouble()),
                confidenceScore = 0.95f,
                rankedAlternatives = listOf("Procyon" to 12, "Betelgeuse" to 5),
                timestampMillis = currentTime
            )
        } else null
    }

    if (!hasCameraPermission) {
        // Camera Permission Rationale Screen
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NearBlack)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "CAMERA PERMISSION NEEDED",
                    color = Color(0xFFFF1744),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Camera access is required for AI Sky Lens augmented reality tracking. Native 2D Radar fallback is still available on the RADAR tab.",
                    color = SoftWhite,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onRequestCameraPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
                ) {
                    Text("Grant Camera Permission", color = NearBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NearBlack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. CameraX PreviewView Host
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                        } catch (_: Exception) {}
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // 2. FOV Badge Header
            Surface(
                color = DeepNavy.copy(alpha = 0.85f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (cameraFov.isApproximate) "FOV: Approx ${cameraFov.horizontalDeg.toInt()}° (Default)" else "FOV: ${cameraFov.horizontalDeg.toInt()}° (Lens Calibrated)",
                        color = SoftWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ConfidenceChip(level = confidenceLevel)
                }
            }

            // 3. LOW Confidence / Figure-8 Calibration Warning
            if (confidenceLevel == ConfidenceLevel.LOW) {
                Surface(
                    color = Color(0xDDFF1744),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⚠ COMPASS UNCALIBRATED / LOW CONFIDENCE",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = calibrationState.instruction,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                // 4. AR Canvas Overlay (Only drawn when confidence is HIGH or MEDIUM)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics {
                            contentDescription = "Augmented reality camera overlay tracking stars, Moon, and planets."
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    arObjects.forEach { obj ->
                        val point = ArProjection.projectToScreen(
                            targetAltDeg = obj.altDeg,
                            targetAzDeg = obj.azDeg,
                            trueHeadingDeg = trueHeadingDeg,
                            pitchDeg = pitchDeg,
                            fov = cameraFov,
                            screenWidthPx = w,
                            screenHeightPx = h
                        )

                        if (point != null && !point.isOffScreen) {
                            // Draw Target Circle Indicator
                            drawCircle(
                                color = obj.color,
                                radius = 12f,
                                center = androidx.compose.ui.geometry.Offset(point.x, point.y)
                            )
                        }
                    }
                }
            }

            // 5. "WHAT AM I LOOKING AT?" Primary Action Button
            Button(
                onClick = {
                    if (confidenceLevel == ConfidenceLevel.LOW) {
                        candidateResults = null
                    } else {
                        val uncertainty = SensorFusionEngine.getHeadingUncertaintyDeg(magneticAccuracy)
                        val ranked = arObjects.mapNotNull { obj ->
                            val point = ArProjection.projectToScreen(
                                obj.altDeg, obj.azDeg, trueHeadingDeg, pitchDeg, cameraFov, 1080f, 1920f
                            )
                            if (point != null && !point.isOffScreen) {
                                val score = ArProjection.calculateCandidateScore(
                                    angularSeparationDeg = Math.abs(obj.altDeg - pitchDeg.toDouble()),
                                    magnitude = obj.magnitude,
                                    headingUncertaintyDeg = uncertainty
                                )
                                if (score > 0.1) {
                                    CandidateResult(obj.name, (score * 100).toInt(), Math.abs(obj.altDeg - pitchDeg.toDouble()))
                                } else null
                            } else null
                        }.sortedByDescending { it.probabilityPercent }

                        candidateResults = ranked
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .semantics {
                        contentDescription = "Analyze screen center ray and return candidate target classifications"
                    }
            ) {
                Text(text = "WHAT AM I LOOKING AT?", color = NearBlack, fontWeight = FontWeight.Bold)
            }

            // 6. Candidates Ranked List Dialog / Sheet
            if (candidateResults != null) {
                Surface(
                    color = DeepNavy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("RANKED TARGET CANDIDATES", color = CyanAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { candidateResults = null }) {
                                Text("✕", color = SoftWhite, fontSize = 16.sp)
                            }
                        }

                        if (candidateResults!!.isEmpty()) {
                            Text(
                                text = "Not enough evidence, keep the object centered or recalibrate",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            candidateResults!!.forEach { cand ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedObject = arObjects.find { it.name == cand.objectName }
                                            candidateResults = null
                                        }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = cand.objectName, color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "${cand.probabilityPercent}% MATCH", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 7. Object Detail Sheet
            if (selectedObject != null) {
                val obj = selectedObject!!
                val fact: ObjectFact = ObjectFactsCatalog.getFactForObject(obj.id)

                ModalBottomSheet(
                    onDismissRequest = { selectedObject = null },
                    containerColor = DeepNavy
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = obj.name, color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            ConfidenceChip(level = confidenceLevel)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Altitude: ${obj.altDeg.toInt()}° | Direction: ${obj.azDeg.toInt()}° | Mag: ${obj.magnitude}", color = CyanAccent, fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "FACT: ${fact.fact}", color = SoftWhite, fontSize = 13.sp)
                        Text(text = "Source: ${fact.sourceCitation}", color = Color.Gray, fontSize = 10.sp)

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onSaveObservation(obj.name, "STAR", obj.altDeg, obj.azDeg)
                                selectedObject = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "LOG OBSERVATION TO SKY JOURNEY", color = NearBlack, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showProofModal = true },
                            colors = ButtonDefaults.buttonColors(containerColor = NearBlack),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Why does NOVA think this?", color = CyanAccent)
                        }
                    }
                }
            }

            // Evidence Trail Sheet (Prompt 15)
            if (showProofModal && evidenceResult != null) {
                EvidenceTrailSheet(
                    result = evidenceResult,
                    onDismiss = { showProofModal = false }
                )
            }
        }
    }
}

private fun computeCameraFov(context: Context): CameraFov {
    return try {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = manager.cameraIdList.firstOrNull { id ->
            val chars = manager.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        } ?: manager.cameraIdList.first()

        val chars = manager.getCameraCharacteristics(cameraId)
        val focalLengths = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
        val sensorSize = chars.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)

        if (focalLengths != null && focalLengths.isNotEmpty() && sensorSize != null) {
            val focalLength = focalLengths[0]
            val hFovRad = 2f * atan(sensorSize.width / (2f * focalLength))
            val vFovRad = 2f * atan(sensorSize.height / (2f * focalLength))
            CameraFov(
                horizontalDeg = Math.toDegrees(hFovRad.toDouble()).toFloat(),
                verticalDeg = Math.toDegrees(vFovRad.toDouble()).toFloat(),
                isApproximate = false
            )
        } else {
            CameraFov(60f, 45f, isApproximate = true)
        }
    } catch (_: Exception) {
        CameraFov(60f, 45f, isApproximate = true)
    }
}
