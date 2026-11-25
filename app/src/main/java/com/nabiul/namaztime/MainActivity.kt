package com.nabiul.namaztime

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nabiul.namaztime.data.updater.AppUpdateManager
import com.nabiul.namaztime.data.updater.UpdateInfo
import com.nabiul.namaztime.ui.components.AppUpdateDialog
import com.nabiul.namaztime.ui.screens.AdminDashboardScreen
import com.nabiul.namaztime.ui.screens.AdminTimetableEditorScreen
import com.nabiul.namaztime.ui.screens.DailyLearningScreen
import com.nabiul.namaztime.ui.screens.MainPrayerScreen
import com.nabiul.namaztime.ui.screens.QiblaScreen
import com.nabiul.namaztime.ui.screens.SettingsScreen
import com.nabiul.namaztime.ui.screens.TasbeehScreen
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.NamazTimeTheme
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.ui.viewmodel.DailyLearningViewModel
import com.nabiul.namaztime.ui.viewmodel.PrayerViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: PrayerViewModel by viewModels()
    private val dailyLearningViewModel: DailyLearningViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeManager.init(this)
        enableEdgeToEdge()
        setContent {
            NamazTimeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBackground
                ) {
                    val context = LocalContext.current
                    val navController = rememberNavController()

                    // In-App Update states (same architecture as PromptEdge)
                    val updateManager = remember { AppUpdateManager(context) }
                    var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
                    var isCheckingUpdate by remember { mutableStateOf(false) }
                    var showUpdateDialog by remember { mutableStateOf(false) }

                    fun checkUpdates(silent: Boolean = false) {
                        if (isCheckingUpdate) return
                        lifecycleScope.launch {
                            isCheckingUpdate = true
                            if (!silent) {
                                Toast.makeText(context, "Checking for updates...", Toast.LENGTH_SHORT).show()
                            }
                            val result = updateManager.checkForUpdates()
                            isCheckingUpdate = false
                            val info = result.getOrNull()
                            if (info != null && info.hasUpdate) {
                                availableUpdate = info
                                showUpdateDialog = true
                            } else if (info != null && !silent) {
                                Toast.makeText(
                                    context,
                                    "You are using the latest version! (${info.currentVersion})",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else if (!silent) {
                                val err = result.exceptionOrNull()?.localizedMessage ?: "Please check internet connection"
                                Toast.makeText(context, "Update check failed: $err", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    // Automatic background check on launch
                    LaunchedEffect(Unit) {
                        checkUpdates(silent = true)
                    }

                    // In-App Update Dialog
                    if (showUpdateDialog && availableUpdate != null) {
                        AppUpdateDialog(
                            updateInfo = availableUpdate!!,
                            updateManager = updateManager,
                            onDismiss = { showUpdateDialog = false }
                        )
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "main"
                    ) {
                        composable("main") {
                            MainPrayerScreen(
                                viewModel = viewModel,
                                dailyLearningViewModel = dailyLearningViewModel,
                                onNavigateToDailyLearning = { navController.navigate("daily_learning") },
                                onNavigateToAdminDashboard = { navController.navigate("admin_dashboard") },
                                onNavigateToQibla = { navController.navigate("qibla") },
                                onNavigateToTasbeeh = { navController.navigate("tasbeeh") },
                                onNavigateToSettings = { navController.navigate("settings") },
                                onCheckForUpdates = { checkUpdates(silent = false) },
                                versionName = updateManager.getCurrentVersionName()
                            )
                        }
                        composable("daily_learning") {
                            DailyLearningScreen(
                                viewModel = dailyLearningViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToAdminDashboard = { navController.navigate("admin_dashboard") }
                            )
                        }
                        composable("admin_dashboard") {
                            AdminDashboardScreen(
                                viewModel = dailyLearningViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToTimetableEditor = { navController.navigate("admin_timetable") }
                            )
                        }
                        composable("admin_timetable") {
                            AdminTimetableEditorScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("qibla") {
                            QiblaScreen(onBack = { navController.popBackStack() })
                        }
                        composable("tasbeeh") {
                            TasbeehScreen(onBack = { navController.popBackStack() })
                        }
                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToQibla = { navController.navigate("qibla") },
                                onNavigateToTasbeeh = { navController.navigate("tasbeeh") },
                                onCheckForUpdates = { checkUpdates(silent = false) },
                                versionName = updateManager.getCurrentVersionName()
                            )
                        }
                    }
                }
            }
        }
    }
}
