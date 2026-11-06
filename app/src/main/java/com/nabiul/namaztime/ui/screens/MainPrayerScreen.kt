package com.nabiul.namaztime.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.nabiul.namaztime.R
import com.nabiul.namaztime.ui.components.HeroSection
import com.nabiul.namaztime.ui.components.PrayerCardItem
import com.nabiul.namaztime.ui.components.TopHeaderBar
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.GoldAccent
import com.nabiul.namaztime.ui.viewmodel.PrayerViewModel

@Composable
fun MainPrayerScreen(
    viewModel: PrayerViewModel,
    onNavigateToQibla: () -> Unit = {},
    onNavigateToTasbeeh: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val schedule by viewModel.scheduleState.collectAsState()
    val liveClock by viewModel.liveClockTime.collectAsState()

    // Location permission launcher
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                      permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                fusedClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModel.updateGpsLocation(loc.latitude, loc.longitude, "GPS Location (${String.format("%.2f", loc.latitude)}, ${String.format("%.2f", loc.longitude)})")
                        Toast.makeText(context, "GPS Location Updated!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Unable to get GPS fix, using default table", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        } else {
            Toast.makeText(context, "Location permission required for GPS update", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestGps() {
        val finePerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        if (finePerm == PackageManager.PERMISSION_GRANTED) {
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                fusedClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModel.updateGpsLocation(loc.latitude, loc.longitude, "GPS Location (${String.format("%.2f", loc.latitude)}, ${String.format("%.2f", loc.longitude)})")
                        Toast.makeText(context, "GPS Location Updated!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Turn on GPS device location", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        } else {
            locationLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Atmospheric Mosque Dome Background Image
        Image(
            painter = painterResource(id = R.drawable.bg_mosque),
            contentDescription = "Mosque Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Gradient Overlay for optimal contrast and readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkBackground.copy(alpha = 0.50f),
                            DarkBackground.copy(alpha = 0.70f),
                            DarkBackground.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        // Main Content Column
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopHeaderBar(
                    liveClock = liveClock,
                    onMenuClick = onNavigateToSettings,
                    onThemeClick = {
                        Toast.makeText(context, "Islamic Dark Theme Active", Toast.LENGTH_SHORT).show()
                    },
                    onInfoClick = {
                        Toast.makeText(context, "Namaz Time v1.0.0 by Nabiul Hasan", Toast.LENGTH_LONG).show()
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xCC0D0E12),
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = { },
                        icon = { Icon(Icons.Default.Mosque, contentDescription = "Prayer") },
                        label = { Text("Prayer") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GoldAccent,
                            selectedTextColor = GoldAccent,
                            indicatorColor = Color(0x33E5A93C)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToQibla,
                        icon = { Icon(Icons.Default.CompassCalibration, contentDescription = "Qibla") },
                        label = { Text("Qibla") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color(0xFF9CA3AF),
                            unselectedTextColor = Color(0xFF9CA3AF)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToTasbeeh,
                        icon = { Icon(Icons.Default.Schedule, contentDescription = "Tasbeeh") },
                        label = { Text("Tasbeeh") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color(0xFF9CA3AF),
                            unselectedTextColor = Color(0xFF9CA3AF)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToSettings,
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color(0xFF9CA3AF),
                            unselectedTextColor = Color(0xFF9CA3AF)
                        )
                    )
                }
            }
        ) { innerPadding ->
            val curSchedule = schedule
            if (curSchedule != null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Hero Section
                    item {
                        HeroSection(
                            hijriDate = curSchedule.hijriDate,
                            gregorianDate = curSchedule.gregorianDate,
                            locationName = curSchedule.locationName,
                            locationStatus = curSchedule.locationStatus,
                            activePrayerName = curSchedule.activePrayer?.nameEn ?: "Prayer",
                            nextPrayerName = curSchedule.nextPrayer?.nameEn ?: "Next",
                            remainingMillis = curSchedule.remainingMillisToNext,
                            progressFraction = curSchedule.elapsedFractionOfActive,
                            onUpdateGpsClick = { requestGps() }
                        )
                    }

                    // Prayer Items List
                    items(curSchedule.prayers) { prayer ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            PrayerCardItem(
                                prayer = prayer,
                                onAlarmToggle = {
                                    viewModel.toggleAlarmMode(prayer.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
