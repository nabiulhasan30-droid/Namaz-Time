package com.nabiul.namaztime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.data.model.AlarmMode
import com.nabiul.namaztime.data.model.PrayerTimeItem
import com.nabiul.namaztime.ui.theme.ActiveNeonBorder
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.CardBorder
import com.nabiul.namaztime.ui.theme.GoldAccent
import com.nabiul.namaztime.ui.theme.GoldYellow
import com.nabiul.namaztime.ui.theme.ZawalColor

@Composable
fun PrayerCardItem(
    prayer: PrayerTimeItem,
    onAlarmToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val borderModifier = if (prayer.isActive) {
        Modifier.border(1.5.dp, ActiveNeonBorder, shape)
    } else {
        Modifier.border(1.dp, CardBorder, shape)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(borderModifier)
            .clip(shape)
            .background(CardBackground)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Color Stripe Pill and Prayer Name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(prayer.stripeColor)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = prayer.nameEn,
                color = if (prayer.isActive) GoldYellow else Color.White,
                fontSize = 16.sp,
                fontWeight = if (prayer.isActive) FontWeight.Bold else FontWeight.Medium
            )
        }

        // Right: Time and Audio Icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = prayer.timeFormatted,
                color = if (prayer.isActive) GoldYellow else Color(0xFFE5E7EB),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )

            // Audio / Alarm icon
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(enabled = !prayer.isProhibited) { onAlarmToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (prayer.isProhibited) {
                    Icon(
                        imageVector = Icons.Default.VolumeOff,
                        contentDescription = "Prohibited",
                        tint = ZawalColor,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    val icon = when (prayer.alarmMode) {
                        AlarmMode.AZAN -> Icons.Default.VolumeUp
                        AlarmMode.BEEP -> Icons.Default.NotificationsActive
                        AlarmMode.MUTE -> Icons.Default.VolumeMute
                    }
                    val tint = when (prayer.alarmMode) {
                        AlarmMode.MUTE -> Color(0xFF6B7280)
                        else -> GoldAccent
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = "Alarm Mode",
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
