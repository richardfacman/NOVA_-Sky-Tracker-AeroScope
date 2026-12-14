package com.example.skytracker.presentation.onboarding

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skytracker.presentation.theme.CyanAccent
import com.example.skytracker.presentation.theme.DeepNavy
import com.example.skytracker.presentation.theme.NearBlack
import com.example.skytracker.presentation.theme.SoftWhite
import com.example.skytracker.presentation.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onCompleteOnboarding: (userMode: String, isCoarseLocationOnly: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(1) } // 1..4
    var isCoarseLocationOnly by remember { mutableStateOf(true) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var selectedUserMode by remember { mutableStateOf("EXPLORER") } // BEGINNER, EXPLORER, RESEARCHER

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("NOVA ONBOARDING ($step/4)", color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (step) {
                    1 -> {
                        // Step 1: Location Precision
                        Column {
                            Text("STEP 1: LOCATION PRIVACY", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Choose Location Precision", color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                colors = CardDefaults.cardColors(containerColor = DeepNavy),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Coarse Geohash 5 (~5km grid)", color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Button(
                                            onClick = { isCoarseLocationOnly = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = if (isCoarseLocationOnly) CyanAccent else NearBlack)
                                        ) {
                                            Text("Select", color = if (isCoarseLocationOnly) NearBlack else SoftWhite, fontSize = 11.sp)
                                        }
                                    }
                                    Text("Exact GPS coordinates NEVER leave your device. Only regional Geohash cells are used for weather & flights.", color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    2 -> {
                        // Step 2: Notifications Preference
                        Column {
                            Text("STEP 2: NOTIFICATIONS", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Daily Stargazing Briefs", color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                colors = CardDefaults.cardColors(containerColor = DeepNavy),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Daily Cap: Max 1 / Day", color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Button(
                                            onClick = { notificationsEnabled = !notificationsEnabled },
                                            colors = ButtonDefaults.buttonColors(containerColor = if (notificationsEnabled) CyanAccent else NearBlack)
                                        ) {
                                            Text(if (notificationsEnabled) "ON" else "OFF", color = if (notificationsEnabled) NearBlack else SoftWhite, fontSize = 11.sp)
                                        }
                                    }
                                    Text("Quiet hours (10 PM to 7 AM) strictly enforced. No manipulative promotional alerts.", color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    3 -> {
                        // Step 3: User Mode Choice (Progressive Disclosure)
                        Column {
                            Text("STEP 3: USER MODE", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Depth of Detail Preference", color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))

                            listOf("BEGINNER", "EXPLORER", "RESEARCHER").forEach { m ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (selectedUserMode == m) DeepNavy else NearBlack),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(m, color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Button(
                                            onClick = { selectedUserMode = m },
                                            colors = ButtonDefaults.buttonColors(containerColor = if (selectedUserMode == m) CyanAccent else DeepNavy)
                                        ) {
                                            Text("Select", color = if (selectedUserMode == m) NearBlack else SoftWhite, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        // Step 4: First Light Target Challenge
                        Column {
                            Text("STEP 4: FIRST LIGHT CHALLENGE", color = StarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Find Your First Celestial Target", color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                colors = CardDefaults.cardColors(containerColor = DeepNavy),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("TARGET: SIRIUS (Alpha Canis Majoris)", color = StarGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Brightest star currently above your local horizon at Alt 45°.", color = SoftWhite, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("➜ Turn 20° Right, Tilt 15° Up to complete 'First Light' mission!", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step-- },
                        colors = ButtonDefaults.buttonColors(contentColor = SoftWhite)
                    ) {
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        if (step < 4) {
                            step++
                        } else {
                            onCompleteOnboarding(selectedUserMode, isCoarseLocationOnly)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
                ) {
                    Text(if (step == 4) "COMPLETE FIRST LIGHT" else "Next Step", color = NearBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
