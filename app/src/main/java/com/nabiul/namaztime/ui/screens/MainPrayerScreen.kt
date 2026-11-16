package com.nabiul.namaztime.ui.screens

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
import com.nabiul.namaztime.ui.components.*
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.ui.viewmodel.PrayerViewModel
import kotlinx.coroutines.launch

@Composable
fun MainPrayerScreen(
    viewModel: PrayerViewModel,
    onNavigateToDailyLearning: () -> Unit = {},
    onNavigateToQibla: () -> Unit = {},
    onNavigateToTasbeeh: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    versionName: String = "v56",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val schedule by viewModel.scheduleState.collectAsState()
    val liveClockBn by viewModel.liveClockTimeBn.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var showAboutAdmins by remember { mutableStateOf(false) }
    var showAboutDeveloper by remember { mutableStateOf(false) }
    var showThemeChooser by remember { mutableStateOf(false) }
    var showAnnualCalendar by remember { mutableStateOf(false) }

    if (showAboutAdmins) {
        AboutAdminsDialog(onDismiss = { showAboutAdmins = false })
    }
    if (showAboutDeveloper) {
        AboutDeveloperDialog(onDismiss = { showAboutDeveloper = false })
    }
    if (showThemeChooser) {
        ThemeChooserDialog(onDismiss = { showThemeChooser = false })
    }
    if (showAnnualCalendar) {
        AnnualCalendarDialog(onDismiss = { showAnnualCalendar = false })
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                onNavigateToHome = {
                    coroutineScope.launch { drawerState.close() }
                },
                onNavigateToDailyLearning = onNavigateToDailyLearning,
                onOpenAnnualCalendar = {
                    showAnnualCalendar = true
                },
                onNavigateToQibla = onNavigateToQibla,
                onNavigateToTasbeeh = onNavigateToTasbeeh,
                onOpenThemes = {
                    showThemeChooser = true
                },
                onNavigateToSettings = onNavigateToSettings,
                onOpenAboutAdmins = {
                    showAboutAdmins = true
                },
                onOpenAboutDeveloper = {
                    showAboutDeveloper = true
                },
                onCheckForUpdates = onCheckForUpdates,
                versionName = versionName,
                onCloseDrawer = {
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            // Fresh Mosque Background Wallpaper
            Image(
                painter = painterResource(id = R.drawable.bg_mosque),
                contentDescription = "Mosque Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Dynamic Gradient Overlay reflecting the active theme
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                currentTheme.backgroundBase.copy(alpha = 0.55f),
                                currentTheme.overlayTint.copy(alpha = 0.65f),
                                currentTheme.backgroundBase.copy(alpha = 0.94f)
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
                        onMenuClick = {
                            coroutineScope.launch { drawerState.open() }
                        },
                        onThemeClick = {
                            showThemeChooser = true
                        },
                        onInfoClick = {
                            showAboutAdmins = true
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
                            icon = { Icon(Icons.Default.Mosque, contentDescription = "Prayers") },
                            label = { Text("Prayers") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = currentTheme.primary,
                                selectedTextColor = currentTheme.primary,
                                indicatorColor = currentTheme.primary.copy(alpha = 0.25f)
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
                    // Chunk the 11 items into pairs of 2 for side-by-side layout
                    val chunkedPrayers = remember(curSchedule.prayers) {
                        curSchedule.prayers.chunked(2)
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 4.dp, top = 0.dp),
                        verticalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        // Upper Hero Section
                        item {
                            HeroSection(
                                hijriDateBn = curSchedule.hijriDateBn,
                                bengaliDateBn = curSchedule.bengaliDateBn,
                                gregorianDateBn = curSchedule.gregorianDateBn,
                                activePrayerName = curSchedule.activePrayer?.nameBn ?: "নামাজ",
                                nextPrayerName = curSchedule.nextPrayer?.nameBn ?: "পরবর্তী",
                                remainingMillis = curSchedule.remainingMillisToNext,
                                progressFraction = curSchedule.elapsedFractionOfActive
                            )
                        }

                        // "প্রতিদিনের শিক্ষা" Daily Learning Feature Banner Button
                        item {
                            DailyLearningHeroBanner(
                                onClick = onNavigateToDailyLearning,
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }

                        // Side-by-Side (2 Columns) Prayers List
                        items(chunkedPrayers) { rowItems ->
                            if (rowItems.size == 2) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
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
}
