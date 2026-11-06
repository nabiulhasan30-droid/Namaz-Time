package com.nabiul.namaztime.ui.screens

import android.widget.Toast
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
import com.nabiul.namaztime.R
import com.nabiul.namaztime.ui.components.CompactPrayerGridCard
import com.nabiul.namaztime.ui.components.HeroSection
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
    val liveClockBn by viewModel.liveClockTimeBn.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        // Fresh Mosque Background Wallpaper
        Image(
            painter = painterResource(id = R.drawable.bg_mosque),
            contentDescription = "Mosque Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Gradient Overlay for optimal legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkBackground.copy(alpha = 0.50f),
                            DarkBackground.copy(alpha = 0.72f),
                            DarkBackground.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        // Main Scaffold with safe window insets
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopHeaderBar(
                    liveClock = liveClockBn,
                    onMenuClick = onNavigateToSettings,
                    onThemeClick = {
                        Toast.makeText(context, "ইসলামিক ডার্ক থিম সক্রিয় রয়েছে", Toast.LENGTH_SHORT).show()
                    },
                    onInfoClick = {
                        Toast.makeText(context, "নামাজের সময় v1.0.3 — সংকলক: মহঃ মনোয়ার রহমান", Toast.LENGTH_LONG).show()
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xDD0D0E12),
                    tonalElevation = 0.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = { },
                        icon = { Icon(Icons.Default.Mosque, contentDescription = "নামাজ") },
                        label = { Text("নামাজ") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GoldAccent,
                            selectedTextColor = GoldAccent,
                            indicatorColor = Color(0x33E5A93C)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToQibla,
                        icon = { Icon(Icons.Default.CompassCalibration, contentDescription = "কিবলা") },
                        label = { Text("কিবলা") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color(0xFF9CA3AF),
                            unselectedTextColor = Color(0xFF9CA3AF)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToTasbeeh,
                        icon = { Icon(Icons.Default.Schedule, contentDescription = "তসবিহ") },
                        label = { Text("তসবিহ") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color(0xFF9CA3AF),
                            unselectedTextColor = Color(0xFF9CA3AF)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateToSettings,
                        icon = { Icon(Icons.Default.Settings, contentDescription = "সেটিংস") },
                        label = { Text("সেটিংস") },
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
                // Chunk the 11 items into pairs of 2 for side-by-side layout
                val chunkedPrayers = remember(curSchedule.prayers) {
                    curSchedule.prayers.chunked(2)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, bottom = 12.dp, top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Upper Hero Section
                    item {
                        HeroSection(
                            hijriDateBn = curSchedule.hijriDateBn,
                            gregorianDateBn = curSchedule.gregorianDateBn,
                            locationNameBn = curSchedule.locationNameBn,
                            locationStatusBn = curSchedule.locationStatusBn,
                            activePrayerName = curSchedule.activePrayer?.nameBn ?: "নামাজ",
                            nextPrayerName = curSchedule.nextPrayer?.nameBn ?: "পরবর্তী",
                            remainingMillis = curSchedule.remainingMillisToNext,
                            progressFraction = curSchedule.elapsedFractionOfActive,
                            onUpdateGpsClick = {
                                Toast.makeText(context, "বাৎসরিক নির্ভুল অফলাইন ডাটাবেস সক্রিয় রয়েছে", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    // Side-by-Side (2 Columns) Prayers List
                    items(chunkedPrayers) { rowItems ->
                        if (rowItems.size == 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CompactPrayerGridCard(
                                    prayer = rowItems[0],
                                    onAlarmToggle = {
                                        viewModel.toggleAlarmMode(rowItems[0].id)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                CompactPrayerGridCard(
                                    prayer = rowItems[1],
                                    onAlarmToggle = {
                                        viewModel.toggleAlarmMode(rowItems[1].id)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else if (rowItems.size == 1) {
                            // 11th item: Tahajjud - centered in the middle of the screen!
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CompactPrayerGridCard(
                                    prayer = rowItems[0],
                                    onAlarmToggle = {
                                        viewModel.toggleAlarmMode(rowItems[0].id)
                                    },
                                    modifier = Modifier.fillMaxWidth(0.65f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
