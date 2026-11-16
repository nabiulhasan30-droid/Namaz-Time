package com.nabiul.namaztime.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nabiul.namaztime.calculation.HijriCalendarHelper
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.util.BengaliFormatter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HijriDateCustomizerDialog(
    initialAdjustmentDays: Int = 0,
    onDismiss: () -> Unit,
    onSaveAdjustment: (adjustmentDays: Int, dateFormattedBn: String) -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme

    val todayCalendar = remember { Calendar.getInstance() }

    // Base Hijri Date (without any adjustments)
    val baseHijri = remember {
        HijriCalendarHelper.getHijriDate(todayCalendar, adjustmentDays = 0)
    }

    var selectedAdjustment by remember { mutableIntStateOf(initialAdjustmentDays) }

    // Currently previewed Hijri Date
    val previewHijri = remember(selectedAdjustment) {
        HijriCalendarHelper.getHijriDate(todayCalendar, adjustmentDays = selectedAdjustment)
    }

    // Direct selectors
    var selectedDay by remember(selectedAdjustment) { mutableIntStateOf(previewHijri.day) }
    var selectedMonth by remember(selectedAdjustment) { mutableIntStateOf(previewHijri.month) }
    var selectedYear by remember(selectedAdjustment) { mutableIntStateOf(previewHijri.year) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.2.dp, currentTheme.primary.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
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
                        Text(
                            text = "হিজরি (আরবি) তারিখ সমন্বয়",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = Color.White
                        )
                    }
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Current Preview Banner Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(currentTheme.primary.copy(alpha = 0.22f), CardBackground)
                                )
                            )
                            .border(1.dp, currentTheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "প্রদর্শিত হিজরি তারিখ (লাইভ প্রিভিউ):",
                                    color = currentTheme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                val offsetStr = when {
                                    selectedAdjustment > 0 -> "+${BengaliFormatter.toBn(selectedAdjustment)} দিন"
                                    selectedAdjustment < 0 -> "${BengaliFormatter.toBn(selectedAdjustment)} দিন"
                                    else -> "স্বাভাবিক"
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(currentTheme.primary.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = offsetStr,
                                        color = currentTheme.primary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = "${BengaliFormatter.toBn(previewHijri.day)} ${previewHijri.monthNameBn}, ${BengaliFormatter.toBn(previewHijri.year)} হিজরি",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            )

                            Text(
                                text = "স্বাভাবিক গণনা: ${BengaliFormatter.toBn(baseHijri.day)} ${baseHijri.monthNameBn}, ${BengaliFormatter.toBn(baseHijri.year)} হিজরি",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Section: Quick 1-tap Adjustment Offset
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "দ্রুত দিন সমন্বয় (Quick Offset):",
                            color = currentTheme.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val options = listOf(-2, -1, 0, 1, 2)
                            options.forEach { opt ->
                                val isSelected = selectedAdjustment == opt
                                val label = when (opt) {
                                    -2 -> "-২ দিন"
                                    -1 -> "-১ দিন"
                                    0 -> "স্বাভাবিক (০)"
                                    1 -> "+১ দিন"
                                    2 -> "+২ দিন"
                                    else -> "$opt"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) currentTheme.primary
                                            else Color(0xFF1E2330)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) currentTheme.primary else Color.White.copy(alpha = 0.15f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            selectedAdjustment = opt
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Section: Direct Day Selection (1 to 30)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "হিজরি দিন নির্বাচন করুন (১ - ৩০):",
                            color = currentTheme.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items((1..30).toList()) { day ->
                                val isSelected = previewHijri.day == day
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) currentTheme.primary
                                            else Color(0xFF1E2330)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) currentTheme.primary else Color.White.copy(alpha = 0.15f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            val offset = HijriCalendarHelper.findAdjustmentForTargetDate(
                                                calendar = todayCalendar,
                                                targetDay = day,
                                                targetMonth = previewHijri.month,
                                                targetYear = previewHijri.year
                                            )
                                            selectedAdjustment = offset
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = BengaliFormatter.toBn(day),
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Section: Month Selection (1 to 12)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "হিজরি মাস নির্বাচন করুন:",
                            color = currentTheme.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(HijriCalendarHelper.HIJRI_MONTHS_BN.mapIndexed { idx, name -> Pair(idx + 1, name) }) { (monthNum, monthName) ->
                                val isSelected = previewHijri.month == monthNum
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) currentTheme.primary
                                            else Color(0xFF1E2330)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) currentTheme.primary else Color.White.copy(alpha = 0.15f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            val offset = HijriCalendarHelper.findAdjustmentForTargetDate(
                                                calendar = todayCalendar,
                                                targetDay = previewHijri.day,
                                                targetMonth = monthNum,
                                                targetYear = previewHijri.year
                                            )
                                            selectedAdjustment = offset
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = monthName,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Note on Automatic Progression & Cloud Broadcast
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF131A26))
                            .border(1.dp, Color(0x3338BDF8), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "💡 স্বয়ংক্রিয় ধারাবাহিকতা ও ক্লাউড সিঙ্ক:",
                                color = Color(0xFF38BDF8),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• একবার পরিবর্তন করে সেভ করলে প্রতিদিন মাগরিবের পর থেকে হিজরি তারিখটি স্বয়ংক্রিয়ভাবে নিজে নিজে পরবর্তী দিনগুলোতে বাড়তে থাকবে (অ্যাডমিনকে প্রতিদিন পরিবর্তন করতে হবে না)।",
                                color = Color(0xFFD1D5DB),
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                            Text(
                                text = "• এই পরিবর্তনটি Firebase ক্লাউডের মাধ্যমে সমস্ত ব্যবহারকারীর অ্যাপে লাইভ আপডেট হয়ে যাবে।",
                                color = Color(0xFFD1D5DB),
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Text("বাতিল")
                    }

                    Button(
                        onClick = {
                            val formattedDateBn = "${BengaliFormatter.toBn(previewHijri.day)} ${previewHijri.monthNameBn}, ${BengaliFormatter.toBn(previewHijri.year)} হিজরি"
                            onSaveAdjustment(selectedAdjustment, formattedDateBn)
                            Toast.makeText(context, "হিজরি তারিখ সফলভাবে আপডেট হয়েছে!", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1.6f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = currentTheme.primary,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "সংরক্ষণ ও আপডেট",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }
    }
}
