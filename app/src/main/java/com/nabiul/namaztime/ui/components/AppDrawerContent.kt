package com.nabiul.namaztime.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.R
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager

@Composable
fun AppDrawerContent(
    onNavigateToHome: () -> Unit,
    onNavigateToDailyLearning: () -> Unit = {},
    onOpenAnnualCalendar: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToTasbeeh: () -> Unit,
    onOpenThemes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenAboutDeveloper: () -> Unit,
    onCheckForUpdates: () -> Unit = {},
    versionName: String = "1.2.6",
    onCloseDrawer: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme

    ModalDrawerSheet(
        drawerContainerColor = DarkBackground,
        drawerContentColor = Color.White,
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Drawer Header
                Box(
                    modifier = Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(currentTheme.primary.copy(alpha = 0.3f), CardBackground)
                            )
                        )
                        .border(1.dp, currentTheme.primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(currentTheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mosque,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "নামাজের সময়",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Islamic Prayer Schedule",
                                color = currentTheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Navigation Items
                DrawerMenuItem(
                    icon = Icons.Default.Mosque,
                    title = "আজকের নামাজের ওয়াক্ত",
                    subtitle = "দৈনিক ১১টি সময়সূচী",
                    tint = currentTheme.primary,
                    onClick = {
                        onCloseDrawer()
                        onNavigateToHome()
                    }
                )

                DrawerMenuItem(
                    icon = Icons.Default.AutoStories,
                    title = "প্রতিদিনের শিক্ষা",
                    subtitle = "কুরআন, হাদিস ও ইসলামী ব্লগ",
                    tint = currentTheme.primary,
                    onClick = {
                        onCloseDrawer()
                        onNavigateToDailyLearning()
                    }
                )

                DrawerMenuItem(
                    icon = Icons.Default.CalendarMonth,
                    title = "বাৎসরিক সময়সূচী",
                    subtitle = "৩৬৫ দিনের অফলাইন ক্যালেন্ডার",
                    tint = currentTheme.primary,
                    onClick = {
                        onCloseDrawer()
                        onOpenAnnualCalendar()
                    }
                )

                DrawerMenuItem(
                    icon = Icons.Default.CompassCalibration,
                    title = "কিবলা কম্পাস",
                    subtitle = "কাবা শরীফের দিকদর্শন",
                    tint = currentTheme.primary,
                    onClick = {
                        onCloseDrawer()
                        onNavigateToQibla()
                    }
                )

                DrawerMenuItem(
                    icon = Icons.Default.Schedule,
                    title = "ডিজিটাল তসবিহ",
                    subtitle = "ভাইব্রেশন সহ জিকির কাউন্টার",
                    tint = currentTheme.primary,
                    onClick = {
                        onCloseDrawer()
                        onNavigateToTasbeeh()
                    }
                )

                DrawerMenuItem(
                    icon = Icons.Default.Palette,
                    title = "থিম পরিবর্তন",
                    subtitle = "৫টি ইসলামিক কালার থিম",
                    tint = currentTheme.primary,
                    onClick = {
                        onCloseDrawer()
                        onOpenThemes()
                    }
                )

                DrawerMenuItem(
                    icon = Icons.Default.Settings,
                    title = "সেটিংস ও অপশন",
                    subtitle = "আজান, নোটিফিকেশন ও পছন্দ",
                    tint = currentTheme.primary,
                    onClick = {
                        onCloseDrawer()
                        onNavigateToSettings()
                    }
                )

                DrawerMenuItem(
                    icon = Icons.Default.Verified,
                    title = "About Developer",
                    subtitle = "Nabiul Hasan",
                    tint = currentTheme.primary,
                    avatarRes = R.drawable.profile_user,
                    onClick = {
                        onCloseDrawer()
                        onOpenAboutDeveloper()
                    }
                )

                DrawerMenuItem(
                    icon = Icons.Default.RocketLaunch,
                    title = "অ্যাপ আপডেট যাচাই",
                    subtitle = "নতুন সংস্করণ আছে কিনা দেখুন",
                    tint = currentTheme.secondary,
                    onClick = {
                        onCloseDrawer()
                        onCheckForUpdates()
                    }
                )
            }

            // Bottom Footer
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider(color = Color(0x22FFFFFF))

                DrawerMenuItem(
                    icon = Icons.Default.Share,
                    title = "অ্যাপটি শেয়ার করুন",
                    subtitle = "সদকায়ে জারিয়া হিসেবে প্রচার করুন",
                    tint = Color(0xFF64B5F6),
                    onClick = {
                        onCloseDrawer()
                        shareApp(context)
                    }
                )

                Text(
                    text = "সংস্করণ v$versionName • নেটিভ অ্যান্ড্রয়েড",
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun DrawerMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    avatarRes: Int? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (avatarRes != null) {
            Image(
                painter = painterResource(id = avatarRes),
                contentDescription = title,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(1.dp, tint, CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = Color(0xFF9CA3AF),
                fontSize = 11.sp
            )
        }
    }
}

private fun shareApp(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                "নামাজের সময় - নির্ভুল ইসলামিক অ্যাপ"
            )
            putExtra(
                Intent.EXTRA_TEXT,
                "নামাজের সময় অ্যাপটি ডাউনলোড করুন। ৩৬৫ দিনের সম্পূর্ণ অফলাইন বাৎসরিক সময়সূচী, কিবলা কম্পাস ও ডিজিটাল তসবিহ সহ চমৎকার ইসলামিক অ্যাপ!\nডাউনলোড লিংক: https://github.com/nabiulhasan30-droid/Namaz-Time/releases"
            )
        }
        context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
