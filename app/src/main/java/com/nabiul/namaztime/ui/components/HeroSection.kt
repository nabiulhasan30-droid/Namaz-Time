package com.nabiul.namaztime.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.ui.theme.ThemeManager

@Composable
fun HeroSection(
    hijriDateBn: String,
    bengaliDateBn: String,
    gregorianDateBn: String,
    activePrayerName: String,
    nextPrayerName: String,
    remainingMillis: Long,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    val currentTheme = ThemeManager.currentTheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Column: 3 Dates (Arabic, Bengali, English)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // 1. Hijri (আরবি / হিজরি) Date
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Mosque,
                    contentDescription = null,
                    tint = currentTheme.primary,
                    modifier = Modifier.size(13.5.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = hijriDateBn,
                    color = currentTheme.primary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // 2. West Bengal Bengali Calendar Date (পশ্চিমবঙ্গ পঞ্জিকা অনুযায়ী বাংলা সন ও তারিখ)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = currentTheme.secondary,
                    modifier = Modifier.size(13.5.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = bengaliDateBn,
                    color = currentTheme.secondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // 3. Gregorian (ইংরেজি) Date
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = Color(0xFFC7CBD1),
                    modifier = Modifier.size(13.5.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = gregorianDateBn,
                    color = Color(0xFFE5E7EB),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right Column: Circular Countdown Widget
        CircularCountdownWidget(
            activePrayerName = activePrayerName,
            nextPrayerName = nextPrayerName,
            remainingMillis = remainingMillis,
            progressFraction = progressFraction
        )
    }
}
