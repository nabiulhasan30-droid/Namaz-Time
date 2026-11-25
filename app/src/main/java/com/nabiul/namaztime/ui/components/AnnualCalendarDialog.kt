package com.nabiul.namaztime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nabiul.namaztime.data.config.CalendarConfigManager
import com.nabiul.namaztime.calculation.BengaliCalendarHelper
import com.nabiul.namaztime.calculation.HijriCalendarHelper
import com.nabiul.namaztime.data.local.JsonPrayerDatabase
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.util.BengaliFormatter
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnualCalendarDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val database = remember { JsonPrayerDatabase(context) }
    val overrideVersion by com.nabiul.namaztime.data.local.PrayerTimetableOverrideManager
        .getInstance(context)
        .version
        .collectAsState()

    val today = remember { Calendar.getInstance() }
    var selectedMonthIndex by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(today.get(Calendar.DAY_OF_MONTH)) }

    // Query database for selected date
    val selectedCal = remember(selectedMonthIndex, selectedDay) {
        Calendar.getInstance().apply {
            set(Calendar.MONTH, selectedMonthIndex)
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, selectedDay.coerceAtMost(maxDay))
        }
    }

    val scheduleEntries = remember(selectedCal, overrideVersion) {
        database.getScheduleForDate(selectedCal) ?: emptyList()
    }

    val wbBengaliDate = remember(selectedCal) {
        BengaliCalendarHelper.getBengaliDate(selectedCal).formatBn()
    }

    val hijriDateStr = remember(selectedCal, scheduleEntries) {
        val maghrib = scheduleEntries.find { it.id == "maghrib_start" }?.date
        val adjustment = CalendarConfigManager.getInstance(context).getHijriAdjustment()
        val h = HijriCalendarHelper.getHijriDate(selectedCal, maghribDate = maghrib, adjustmentDays = adjustment)
        "${BengaliFormatter.toBn(h.day)} ${h.monthNameBn}, ${BengaliFormatter.toBn(h.year)} হিজরি"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(22.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkBackground),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, currentTheme.primary.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = currentTheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "Annual Prayer Schedule",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "365-Day Offline Calendar",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = Color(0x33FFFFFF))

                // Month Selector Scrollable Row
                ScrollableTabRow(
                    selectedTabIndex = selectedMonthIndex,
                    containerColor = Color.Transparent,
                    contentColor = currentTheme.primary,
                    edgePadding = 4.dp,
                    indicator = {}
                ) {
                    BengaliFormatter.BN_MONTHS.forEachIndexed { index, monthName ->
                        val isSelected = index == selectedMonthIndex
                        Tab(
                            selected = isSelected,
                            onClick = { selectedMonthIndex = index },
                            modifier = Modifier
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) currentTheme.primary else CardBackground)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = monthName,
                                color = if (isSelected) Color.Black else Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Day Selector Slider / Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBackground)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Hijri: $hijriDateStr",
                            color = currentTheme.primary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Bengali: $wbBengaliDate",
                            color = currentTheme.secondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Gregorian: ${BengaliFormatter.toBn(selectedDay)} ${BengaliFormatter.BN_MONTHS[selectedMonthIndex]}",
                            color = Color(0xFFD1D5DB),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { if (selectedDay > 1) selectedDay-- },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Prev", fontSize = 11.5.sp, color = Color.White)
                        }
                        Button(
                            onClick = { if (selectedDay < 31) selectedDay++ },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Next", fontSize = 11.5.sp, color = Color.White)
                        }
                    }
                }

                // Prayer List for Selected Date
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(scheduleEntries) { entry ->
                        val cal = Calendar.getInstance().apply { time = entry.date }
                        var h = cal.get(Calendar.HOUR)
                        if (h == 0) h = 12
                        val m = cal.get(Calendar.MINUTE)
                        val formattedTimeBn = BengaliFormatter.toBn(String.format(Locale.ENGLISH, "%02d:%02d", h, m))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (entry.isProhibited) Color(0x22EF5350) else CardBackground)
                                .border(
                                    0.5.dp,
                                    if (entry.isProhibited) Color(0xFFEF5350) else Color(0x22FFFFFF),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (entry.isProhibited) Color(0xFFEF5350) else currentTheme.primary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = BengaliFormatter.toBn(entry.index),
                                        color = if (entry.isProhibited) Color.White else currentTheme.primary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = entry.nameBn + if (entry.isProhibited) " 🚫" else "",
                                    color = if (entry.isProhibited) Color(0xFFFF8A80) else Color.White,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Text(
                                text = "${entry.periodBn} $formattedTimeBn",
                                color = if (entry.isProhibited) Color(0xFFFF8A80) else currentTheme.primary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
