package com.nabiul.namaztime.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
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
    gregorianDateBn: String,
    locationNameBn: String,
    locationStatusBn: String,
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
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Column: Dates & Location in Bengali
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Hijri Date in Bengali
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = currentTheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = hijriDateBn,
                    color = currentTheme.primary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Gregorian Date in Bengali
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = Color(0xFFC7CBD1),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = gregorianDateBn,
                    color = Color(0xFFE5E7EB),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            // Location in Bengali
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = locationNameBn,
                        color = Color(0xFFE5E7EB),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = locationStatusBn,
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.5.sp
                    )
                }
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
