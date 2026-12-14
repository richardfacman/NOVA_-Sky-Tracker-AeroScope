package com.example.skytracker.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.R
import com.example.skytracker.astronomy.demo.LabsFeatureFlags
import com.example.skytracker.data.preferences.NovaSettingsDataStore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabsScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val dataStore = NovaSettingsDataStore(context)
    val settings by dataStore.settingsFlow.collectAsState(initial = com.example.skytracker.data.preferences.NovaUserSettings())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_labs), fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        },
        containerColor = Color(0xFF0B0F19)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // EXPERIMENTAL BANNER
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Experimental Warning", tint = Color(0xFFFCA5A5))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.labs_experimental_banner),
                        color = Color(0xFFFECACA),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // Explanation
            Text(
                text = stringResource(R.string.labs_explanation),
                color = Color(0xFF94A3B8),
                fontSize = 13.sp
            )

            // 1. Hilal Crescent Sighting
            LabSwitchCard(
                title = stringResource(R.string.lab_hilal_title),
                description = stringResource(R.string.lab_hilal_desc),
                checked = settings.labHilal,
                onCheckedChange = { enabled ->
                    scope.launch {
                        dataStore.updateLabFlag(NovaSettingsDataStore.KEY_LAB_HILAL, enabled)
                        LabsFeatureFlags.LAB_HILAL = enabled
                    }
                }
            )

            // 2. Sky Photo Solver
            LabSwitchCard(
                title = stringResource(R.string.lab_photo_solver_title),
                description = stringResource(R.string.lab_photo_solver_desc),
                checked = settings.labPhotoSolver,
                onCheckedChange = { enabled ->
                    scope.launch {
                        dataStore.updateLabFlag(NovaSettingsDataStore.KEY_LAB_PHOTO_SOLVER, enabled)
                        LabsFeatureFlags.LAB_PHOTO_SOLVER = enabled
                    }
                }
            )

            // 3. Real-Horizon DEM Terrain
            LabSwitchCard(
                title = stringResource(R.string.lab_real_terrain_title),
                description = stringResource(R.string.lab_real_terrain_desc),
                checked = settings.labRealTerrain,
                onCheckedChange = { enabled ->
                    scope.launch {
                        dataStore.updateLabFlag(NovaSettingsDataStore.KEY_LAB_REAL_TERRAIN, enabled)
                        LabsFeatureFlags.LAB_REAL_TERRAIN = enabled
                    }
                }
            )

            // 4. Point Together P2P Sync
            LabSwitchCard(
                title = stringResource(R.string.lab_point_together_title),
                description = stringResource(R.string.lab_point_together_desc),
                checked = settings.labPointTogether,
                onCheckedChange = { enabled ->
                    scope.launch {
                        dataStore.updateLabFlag(NovaSettingsDataStore.KEY_LAB_POINT_TOGETHER, enabled)
                        LabsFeatureFlags.LAB_POINT_TOGETHER = enabled
                    }
                }
            )

            // 5. Sky Light Pollution Meter
            LabSwitchCard(
                title = stringResource(R.string.lab_sky_meter_title),
                description = stringResource(R.string.lab_sky_meter_desc),
                checked = settings.labSkyMeter,
                onCheckedChange = { enabled ->
                    scope.launch {
                        dataStore.updateLabFlag(NovaSettingsDataStore.KEY_LAB_SKY_METER, enabled)
                        LabsFeatureFlags.LAB_SKY_METER = enabled
                    }
                }
            )

            // 6. Geomagnetic Anomaly Map
            LabSwitchCard(
                title = stringResource(R.string.lab_magnetic_map_title),
                description = stringResource(R.string.lab_magnetic_map_desc),
                checked = settings.labMagneticMap,
                onCheckedChange = { enabled ->
                    scope.launch {
                        dataStore.updateLabFlag(NovaSettingsDataStore.KEY_LAB_MAGNETIC_MAP, enabled)
                        LabsFeatureFlags.LAB_MAGNETIC_MAP = enabled
                    }
                }
            )

            // 7. Global Stargazing Explorer
            LabSwitchCard(
                title = stringResource(R.string.lab_global_explorer_title),
                description = stringResource(R.string.lab_global_explorer_desc),
                checked = settings.labGlobalExplorer,
                onCheckedChange = { enabled ->
                    scope.launch {
                        dataStore.updateLabFlag(NovaSettingsDataStore.KEY_LAB_GLOBAL_EXPLORER, enabled)
                        LabsFeatureFlags.LAB_GLOBAL_EXPLORER = enabled
                    }
                }
            )
        }
    }
}

@Composable
private fun LabSwitchCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF38BDF8),
                        uncheckedThumbColor = Color(0xFF94A3B8),
                        uncheckedTrackColor = Color(0xFF334155)
                    )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp
            )
        }
    }
}
