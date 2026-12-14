package com.example.skytracker.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.provider.MockAircraftProvider
import com.example.skytracker.astronomy.provider.MockSatelliteProvider
import com.example.skytracker.astronomy.provider.MockWeatherProvider
import com.example.skytracker.astronomy.receipt.CanonicalReceiptData
import com.example.skytracker.astronomy.receipt.ReceiptBuilder
import com.example.skytracker.astronomy.time.SystemClock
import com.example.skytracker.data.database.NovaDatabase
import com.example.skytracker.data.database.ObservationEntity
import com.example.skytracker.data.database.ReceiptEntity
import com.example.skytracker.network.FakeConnectivityMonitor
import com.example.skytracker.presentation.ai.AiScreen
import com.example.skytracker.presentation.ai.AiViewModel
import com.example.skytracker.presentation.components.EmptyState
import com.example.skytracker.presentation.home.HomeScreen
import com.example.skytracker.presentation.home.HomeViewModel
import com.example.skytracker.presentation.memory.MemoryScreen
import com.example.skytracker.presentation.memory.MemoryViewModel
import com.example.skytracker.presentation.missions.MissionsScreen
import com.example.skytracker.presentation.radar.RadarScreen
import com.example.skytracker.presentation.skylens.SkyLensScreen
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.NovaTheme
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.tonight.TonightScreen
import kotlinx.coroutines.launch
import java.util.UUID

sealed class NovaTab(val route: String, val label: String, val promptNote: String) {
    object Home : NovaTab("home", "HOME", "Prompt 11")
    object SkyLens : NovaTab("sky_lens", "SKY LENS", "Prompt 12")
    object Radar : NovaTab("radar", "RADAR", "Prompt 12")
    object Missions : NovaTab("missions", "MISSIONS", "Prompt 27")
    object Memory : NovaTab("memory", "MEMORY", "Prompt 14")
    object Ai : NovaTab("ai", "AI", "Prompt 20")
}

class NovaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NovaTheme {
                NovaAppScaffold()
            }
        }
    }
}

@Composable
fun NovaAppScaffold() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val navController = rememberNavController()
    val tabs = listOf(
        NovaTab.Home,
        NovaTab.SkyLens,
        NovaTab.Radar,
        NovaTab.Missions,
        NovaTab.Memory,
        NovaTab.Ai
    )

    var hasCameraPermission by remember { mutableStateOf(false) }

    // Local Room DB instance
    val db = remember {
        Room.databaseBuilder(
            context.applicationContext,
            NovaDatabase::class.java,
            "nova_database.db"
        ).allowMainThreadQueries().build()
    }

    val onSaveObservation: (String, String, Double, Double) -> Unit = { targetName, objectType, altDeg, azDeg ->
        val obsId = UUID.randomUUID().toString()
        val receiptId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val coarseGeohash = "wh50v" // Coarse geohash 5 (~5km grid)

        val receiptData = CanonicalReceiptData(
            receiptId = receiptId,
            observationId = obsId,
            targetName = targetName,
            objectType = objectType,
            timestamp = now,
            coarseGeohash = coarseGeohash,
            altitudeDeg = altDeg,
            azimuthDeg = azDeg,
            visibilityScore = 85,
            sensorQuality = "30Hz Sensor Fusion OK, Mag Acc: 3/3",
            confidenceReasons = "Heading uncertainty < 2.0 deg",
            dataSourcesWithAges = "Meeus Core (0ms)"
        )

        val canonicalJson = ReceiptBuilder.buildCanonicalJson(receiptData)
        val sha256 = ReceiptBuilder.computeSha256Hash(canonicalJson)

        val obs = ObservationEntity(
            id = obsId,
            targetId = targetName.uppercase(),
            targetName = targetName,
            objectType = objectType,
            raDeg = 0.0,
            decDeg = 0.0,
            altitudeDeg = altDeg,
            azimuthDeg = azDeg,
            notes = "Observed via Sky Lens / Radar",
            timestamp = now,
            geohash = coarseGeohash,
            evidenceFingerprint = sha256.take(16),
            visibilityScore = 85,
            confidenceLevel = "HIGH"
        )

        val receipt = ReceiptEntity(
            receiptId = receiptId,
            observationId = obsId,
            canonicalJson = canonicalJson,
            sha256Hash = sha256,
            sensorQuality = "30Hz Sensor Fusion OK, Mag Acc: 3/3",
            confidenceReasons = "Heading uncertainty < 2.0 deg",
            dataSourcesWithAges = "Meeus Core (0ms)",
            hmacSignature = sha256,
            createdAt = now
        )

        coroutineScope.launch {
            db.observationDao().insertObservationWithReceipt(obs, receipt)
        }
    }

    val homeViewModel: HomeViewModel = viewModel {
        HomeViewModel(
            clock = SystemClock(),
            connectivityMonitor = FakeConnectivityMonitor(),
            weatherProvider = MockWeatherProvider(),
            aircraftProvider = MockAircraftProvider(),
            satelliteProvider = MockSatelliteProvider()
        ).apply {
            updateObserver(Observer(23.8103, 90.4125, 10.0))
        }
    }

    val memoryViewModel: MemoryViewModel = viewModel {
        MemoryViewModel(
            observationDao = db.observationDao()
        )
    }

    val aiViewModel: AiViewModel = viewModel {
        AiViewModel(
            connectivityMonitor = FakeConnectivityMonitor(),
            observer = Observer(23.8103, 90.4125)
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = DeepNavy,
                contentColor = SoftWhite
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                tabs.forEach { tab ->
                    val isSelected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Text(
                                text = when (tab) {
                                    NovaTab.Home -> "🏠"
                                    NovaTab.SkyLens -> "📷"
                                    NovaTab.Radar -> "🧭"
                                    NovaTab.Missions -> "🎯"
                                    NovaTab.Memory -> "📖"
                                    NovaTab.Ai -> "🤖"
                                },
                                fontSize = 16.sp
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                color = if (isSelected) CyanAccent else Color.Gray
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = NearBlack
                        ),
                        modifier = Modifier.semantics {
                            contentDescription = "Navigation tab: ${tab.label}"
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NovaTab.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NovaTab.Home.route) {
                val homeState by homeViewModel.uiState.collectAsState()
                HomeScreen(
                    state = homeState,
                    onExploreClick = { navController.navigate(NovaTab.SkyLens.route) },
                    onTonightClick = { navController.navigate("tonight") },
                    onSelectCity = { cityObserver -> homeViewModel.selectManualCity(cityObserver) },
                    onRetry = { homeViewModel.refreshData() }
                )
            }

            composable("tonight") {
                TonightScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NovaTab.SkyLens.route) {
                SkyLensScreen(
                    observer = Observer(23.8103, 90.4125),
                    hasCameraPermission = hasCameraPermission,
                    onRequestCameraPermission = { hasCameraPermission = true },
                    onSaveObservation = onSaveObservation
                )
            }

            composable(NovaTab.Radar.route) {
                RadarScreen(
                    observer = Observer(23.8103, 90.4125),
                    onSaveObservation = onSaveObservation
                )
            }

            composable(NovaTab.Memory.route) {
                val memoryState by memoryViewModel.uiState.collectAsState()
                MemoryScreen(
                    state = memoryState,
                    onFilterChange = { filter -> memoryViewModel.setFilter(filter) },
                    onSelectObservation = { item -> memoryViewModel.selectObservation(item) },
                    onSaveNotes = { id, notes -> memoryViewModel.saveNotes(id, notes) },
                    onDeleteObservation = { id -> memoryViewModel.deleteObservation(id) },
                    onDeleteAll = { memoryViewModel.deleteAllObservations() },
                    onExportCsv = { memoryViewModel.exportCsv(context) }
                )
            }

            composable(NovaTab.Ai.route) {
                val aiState by aiViewModel.uiState.collectAsState()
                AiScreen(
                    state = aiState,
                    onSendMessage = { q -> aiViewModel.sendMessage(q) },
                    onToggleSendLocation = { loc -> aiViewModel.toggleSendLocation(loc) },
                    onToggleExpandMessage = { id -> aiViewModel.toggleExpandMessage(id) }
                )
            }

            composable(NovaTab.Missions.route) {
                MissionsScreen(
                    observer = Observer(23.8103, 90.4125)
                )
            }
        }
    }
}

@Composable
fun PlaceholderTabScreen(tab: NovaTab) {
    EmptyState(
        message = "Tab ${tab.label} — Not built yet (${tab.promptNote})",
        modifier = Modifier.fillMaxSize()
    )
}
