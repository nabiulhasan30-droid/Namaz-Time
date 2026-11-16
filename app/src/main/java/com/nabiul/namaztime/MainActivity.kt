package com.nabiul.namaztime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nabiul.namaztime.ui.screens.AdminDashboardScreen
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
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "main"
                    ) {
                        composable("main") {
                            MainPrayerScreen(
                                viewModel = viewModel,
                                onNavigateToDailyLearning = { navController.navigate("daily_learning") },
                                onNavigateToQibla = { navController.navigate("qibla") },
                                onNavigateToTasbeeh = { navController.navigate("tasbeeh") },
                                onNavigateToSettings = { navController.navigate("settings") }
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
                                onNavigateToTasbeeh = { navController.navigate("tasbeeh") }
                            )
                        }
                    }
                }
            }
        }
    }
}
