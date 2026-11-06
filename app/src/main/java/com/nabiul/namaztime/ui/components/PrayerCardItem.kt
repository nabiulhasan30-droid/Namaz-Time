package com.nabiul.namaztime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.data.model.AlarmMode
import com.nabiul.namaztime.data.model.PrayerTimeItem
import com.nabiul.namaztime.ui.theme.CardBorder
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.ui.theme.ZawalColor

@Composable
fun CompactPrayerGridCard(
    prayer: PrayerTimeItem,
    onAlarmToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTheme = ThemeManager.currentTheme
    val shape = RoundedCornerShape(12.dp)
    val borderModifier = if (prayer.isActive) {
        Modifier.border(2.dp, currentTheme.secondary, shape)
    } else {
        Modifier.border(1.dp, CardBorder, shape)
    }

    val cardBg = if (prayer.isActive) Color(0xF01F2535) else Color(0xCC161822)

    Box(
        modifier = modifier
            .then(borderModifier)
            .clip(shape)
            .background(cardBg)
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        // Color dot indicator at top-start
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 2.dp, start = 2.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(prayer.stripeColor)
        )

        // Sound / Mute Icon at top-end
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(20.dp)
                .clickable(enabled = !prayer.isProhibited) { onAlarmToggle() },
            contentAlignment = Alignment.Center
        ) {
            if (prayer.isProhibited) {
                Icon(
                    imageVector = Icons.Default.VolumeOff,
                    contentDescription = "Prohibited",
                    tint = ZawalColor,
                    modifier = Modifier.size(15.dp)
                )
            } else {
                val icon = when (prayer.alarmMode) {
                    AlarmMode.AZAN -> Icons.Default.VolumeUp
                    AlarmMode.BEEP -> Icons.Default.NotificationsActive
                    AlarmMode.MUTE -> Icons.Default.VolumeMute
                }
                val tint = when (prayer.alarmMode) {
                    AlarmMode.MUTE -> Color(0xFF6B7280)
                    else -> currentTheme.primary
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "Sound",
                    tint = tint,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        // Centered Content Column: Line 1 and Line 2
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 1.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Line 1: [ ১. ফযর আরম্ভ ] - Centered
            Text(
                text = "${prayer.indexBn}. ${prayer.nameBn}",
                color = if (prayer.isActive) currentTheme.primary else Color.White,
                fontSize = 13.sp,
                fontWeight = if (prayer.isActive) FontWeight.Bold else FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Line 2: [ ভোর ০৪:২১ ] - Centered
            Text(
                text = prayer.timeFormattedBn,
                color = if (prayer.isActive) currentTheme.primary else Color(0xFFF3F4F6),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )
        }
    }
}
