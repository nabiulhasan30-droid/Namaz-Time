package com.nabiul.namaztime.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.R
import com.nabiul.namaztime.ui.components.AboutAdminsDialog
import com.nabiul.namaztime.ui.components.AboutAppDialog
import com.nabiul.namaztime.ui.components.AboutDeveloperDialog
import com.nabiul.namaztime.ui.components.AnnualCalendarDialog
import com.nabiul.namaztime.ui.components.ThemeChooserDialog
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.ui.viewmodel.PrayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: PrayerViewModel,
    onBack: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToTasbeeh: () -> Unit,
    onCheckForUpdates: () -> Unit = {},
    versionName: String = "v56",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val displayVersion = if (versionName.startsWith("v", ignoreCase = true)) versionName else "v$versionName"
    val scrollState = rememberScrollState()

    // Persistent Settings Preferences
    val prefs = remember { context.getSharedPreferences("namaz_user_settings", Context.MODE_PRIVATE) }
    var azanAlertEnabled by remember { mutableStateOf(prefs.getBoolean("pref_azan_alert", true)) }
    var preReminderEnabled by remember { mutableStateOf(prefs.getBoolean("pref_pre_reminder", true)) }
    var zawalVibrationEnabled by remember { mutableStateOf(prefs.getBoolean("pref_zawal_vibrate", true)) }
    var soundMode by remember { mutableStateOf(prefs.getString("pref_sound_mode", "আজান (Adhan)") ?: "আজান (Adhan)") }

    var showThemeDialog by remember { mutableStateOf(false) }
    var showAdminsDialog by remember { mutableStateOf(false) }
    var showDeveloperDialog by remember { mutableStateOf(false) }
    var showAboutAppDialog by remember { mutableStateOf(false) }
    var showAnnualCalendar by remember { mutableStateOf(false) }

    if (showThemeDialog) {
        ThemeChooserDialog(onDismiss = { showThemeDialog = false })
    }
    if (showAdminsDialog) {
        AboutAdminsDialog(onDismiss = { showAdminsDialog = false })
    }
    if (showDeveloperDialog) {
        AboutDeveloperDialog(onDismiss = { showDeveloperDialog = false })
    }
    if (showAboutAppDialog) {
        AboutAppDialog(onDismiss = { showAboutAppDialog = false })
    }
    if (showAnnualCalendar) {
        AnnualCalendarDialog(onDismiss = { showAnnualCalendar = false })
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Settings & Preferences", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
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
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. আজান ও নোটিফিকেশন সেটিংস
            SectionTitle(title = "Adhan & Notification Alerts", icon = Icons.Default.NotificationsActive, tint = currentTheme.primary)

            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0x33FFFFFF))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingToggleRow(
                        title = "Adhan Alert at Prayer Start",
                        subtitle = "Plays alert notification when prayer time begins",
                        checked = azanAlertEnabled,
                        onCheckedChange = {
                            azanAlertEnabled = it
                            prefs.edit().putBoolean("pref_azan_alert", it).apply()
                        },
                        tint = currentTheme.primary
                    )

                    HorizontalDivider(color = Color(0x22FFFFFF))

                    SettingToggleRow(
                        title = "10-Minute Advance Reminder",
                        subtitle = "Reminds you 10 minutes before prayer starts or ends",
                        checked = preReminderEnabled,
                        onCheckedChange = {
                            preReminderEnabled = it
                            prefs.edit().putBoolean("pref_pre_reminder", it).apply()
                        },
                        tint = currentTheme.primary
                    )

                    HorizontalDivider(color = Color(0x22FFFFFF))

                    SettingToggleRow(
                        title = "Zawal (Prohibited Time) Vibration",
                        subtitle = "Alerts automatically during prohibited prayer times",
                        checked = zawalVibrationEnabled,
                        onCheckedChange = {
                            zawalVibrationEnabled = it
                            prefs.edit().putBoolean("pref_zawal_vibrate", it).apply()
                        },
                        tint = currentTheme.primary
                    )
                }
            }

            // 2. ডিসপ্লে ও থিম সেটিংস
            SectionTitle(title = "Display & Color Themes", icon = Icons.Default.Palette, tint = currentTheme.primary)

            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0x33FFFFFF))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showThemeDialog = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("App Color Theme", color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                            Text("Current: ${currentTheme.nameEn}", color = currentTheme.primary, fontSize = 12.5.sp)
                        }
                        Button(
                            onClick = { showThemeDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary.copy(alpha = 0.2f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Change", color = currentTheme.primary, fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider(color = Color(0x22FFFFFF))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Time Format", color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                            Text("12-Hour Format (Hours & Minutes)", color = Color(0xFF9CA3AF), fontSize = 12.5.sp)
                        }
                        Text("12-Hour", color = currentTheme.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    HorizontalDivider(color = Color(0x22FFFFFF))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Number & Date Language", color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                            Text("Bengali Numerals (০, ১, ২, ৩...)", color = Color(0xFF9CA3AF), fontSize = 12.5.sp)
                        }
                        Text("Bengali (BN)", color = currentTheme.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 3. অফলাইন ডাটাবেস ও লোকেশন তথ্য
            SectionTitle(title = "Database & Location", icon = Icons.Default.LocationOn, tint = currentTheme.primary)

            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0x33FFFFFF))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "365-Day Offline Database",
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Database Status: Full 365-day offline prayer schedule loaded. No internet connection required to view prayer timings.",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { showAnnualCalendar = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary.copy(alpha = 0.15f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = currentTheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Browse Annual Schedule", color = currentTheme.primary, fontSize = 13.sp)
                    }
                }
            }

            // 4. ইসলামিক টুলস শর্টকাট
            SectionTitle(title = "Islamic Utilities", icon = Icons.Default.Mosque, tint = currentTheme.primary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f).clickable { onNavigateToQibla() },
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0x33FFFFFF))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CompassCalibration, contentDescription = null, tint = currentTheme.primary, modifier = Modifier.size(24.dp))
                        Text("Qibla Compass", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f).clickable { onNavigateToTasbeeh() },
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0x33FFFFFF))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = currentTheme.primary, modifier = Modifier.size(24.dp))
                        Text("Digital Tasbeeh", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 5. About This App
            SectionTitle(title = "About This App", icon = Icons.Default.Info, tint = currentTheme.primary)

            Card(
                modifier = Modifier.fillMaxWidth().clickable { showAboutAppDialog = true },
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primary.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "এই অ্যাপ সম্পর্কে",
                            color = currentTheme.primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "অ্যাপের উদ্দেশ্য ও প্রামাণ্য সময়সূচীর বিবরণ",
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        onClick = { showAboutAppDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("পড়ুন", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 6. About Admins
            SectionTitle(title = "About Admins", icon = Icons.Default.SupervisorAccount, tint = currentTheme.primary)

            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.admin_nabiul),
                                contentDescription = "Nabiul Hasan",
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, currentTheme.primary, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    text = "Hafez Mau. Nabiul Hasan",
                                    color = currentTheme.primary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "(App Developer & Admin)",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Button(
                            onClick = { showAdminsDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Details", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 6. About Developer
            SectionTitle(title = "About Developer", icon = Icons.Default.Verified, tint = currentTheme.primary)

            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.admin_nabiul),
                                contentDescription = "Nabiul Hasan",
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, currentTheme.primary, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    text = "Nabiul Hasan",
                                    color = currentTheme.primary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Hafiz E Quran, Maulana (Alim)\nM.A (English & Arabic), B.Ed",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        Button(
                            onClick = { showDeveloperDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Profile", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = Color(0x22FFFFFF))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:9874818757"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x332E7D32)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4CAF50)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF81C784), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call", color = Color(0xFFA5D6A7), fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:nabiulwap@gmail.com"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x331565C0)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF42A5F5)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Email", color = Color(0xFFBBDEFB), fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // App Update & Version Section
            SectionTitle(title = "App Info & Updates", icon = Icons.Default.RocketLaunch, tint = currentTheme.primary)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Namaz Time",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Installed Version: $displayVersion",
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp
                            )
                        }

                        Button(
                            onClick = onCheckForUpdates,
                            colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check for Updates", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    icon: ImageVector,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(text = title, color = tint, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = Color(0xFF9CA3AF), fontSize = 11.5.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = tint,
                uncheckedThumbColor = Color(0xFF9CA3AF),
                uncheckedTrackColor = Color(0xFF374151)
            )
        )
    }
}
