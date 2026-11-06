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
    val shape = RoundedCornerShape(14.dp)
    val borderModifier = if (prayer.isActive) {
        Modifier.border(2.dp, ActiveNeonBorder, shape)
    } else {
        Modifier.border(1.dp, CardBorder, shape)
    }

    val cardBg = if (prayer.isActive) Color(0xEE202430) else CardBackground

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(borderModifier)
            .clip(shape)
            .background(cardBg)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Vertical Color Stripe Indicator
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(prayer.stripeColor)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Main 2-Line Content Column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Line 1: Number Badge + Full Bengali Name + Alarm Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Number Badge [১], [২], ...
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(prayer.stripeColor.copy(alpha = 0.25f))
                            .border(1.dp, prayer.stripeColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${prayer.indexBn}.",
                            color = if (prayer.isActive) GoldYellow else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = prayer.nameBn,
                        color = if (prayer.isActive) GoldYellow else Color.White,
                        fontSize = 15.sp,
                        fontWeight = if (prayer.isActive) FontWeight.Bold else FontWeight.SemiBold
                    )
                }

                // Audio / Sound Mode Icon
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

            // Line 2: Period & Subtitle (Left) + Prominent Bengali Time (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${prayer.periodBn} • ${prayer.nameEn}",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )

                Text(
                    text = "${prayer.periodBn} ${prayer.timeFormattedBn}",
                    color = if (prayer.isActive) GoldYellow else Color(0xFFE5E7EB),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
