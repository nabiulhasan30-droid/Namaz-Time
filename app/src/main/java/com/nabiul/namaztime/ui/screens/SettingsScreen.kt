package com.nabiul.namaztime.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.GoldAccent
import com.nabiul.namaztime.ui.viewmodel.PrayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: PrayerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMadhab by remember { mutableStateOf("Hanafi (আসর ২ গুন ছায়া)") }
    var selectedMethod by remember { mutableStateOf("Karachi (Indian Subcontinent)") }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Settings & Preferences", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Fiqh & Asr Calculation
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "মাজহাব / আসর গণনা পদ্ধতি",
                        color = GoldAccent,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = selectedMadhab,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }

            // Calculation Method
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "হিসাব পদ্ধতি (Calculation Method)",
                        color = GoldAccent,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = selectedMethod,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }

            // Database Credit Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "অফলাইন বাৎসরিক সময়সূচী সংকলক",
                        color = GoldAccent,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "মহঃ মনোয়ার রহমান\nফোন: 7872115887\nঅঞ্চল: উত্তর ২৪ পরগনা / শাশন / মজলিশপুর ও পার্শ্ববর্তী এলাকা",
                        color = Color(0xFFD1D5DB),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            // App Version Info
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Namaz Time Native",
                        color = GoldAccent,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ভার্সন: 1.0.0 (Native Kotlin + Jetpack Compose)\nডেভেলপার: নবীউল হাসান (Nabiul Hasan)\nইমেইল: nabiulwap@gmail.com",
                        color = Color(0xFFD1D5DB),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}
