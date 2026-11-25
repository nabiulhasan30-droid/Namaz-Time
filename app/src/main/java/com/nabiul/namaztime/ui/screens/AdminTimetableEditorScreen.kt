package com.nabiul.namaztime.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.data.local.PrayerSlotMeta
import com.nabiul.namaztime.data.local.PrayerTimetableOverrideManager
import com.nabiul.namaztime.ui.theme.*
import com.nabiul.namaztime.util.BengaliFormatter
import java.util.Calendar
import java.util.Locale

private enum class TimetableEditorMode {
    SINGLE_DAY,
    BULK_EDIT
}

private enum class BulkScope {
    ALL_YEAR,
    SELECTED_MONTH,
    DATE_RANGE
}

private val SLOT_COLORS = listOf(
    FajrColor,
    SunriseColor,
    Color(0xFF64B5F6),
    Color(0xFF81C784),
    ZawalColor,
    ZuhrColor,
    AsrColor,
    Color(0xFFFFB74D),
    MaghribColor,
    IshaColor,
    Color(0xFF9575CD)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTimetableEditorScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val manager = remember { PrayerTimetableOverrideManager.getInstance(context) }

    val version by manager.version.collectAsState()
    val canUndo by manager.canUndo.collectAsState()

    val modifiedDaysCount = remember(version) { manager.getModifiedDaysCount() }
    var editorMode by remember { mutableStateOf(TimetableEditorMode.SINGLE_DAY) }

    var showResetAllDialog by remember { mutableStateOf(false) }

    if (showResetAllDialog) {
        AlertDialog(
            onDismissRequest = { showResetAllDialog = false },
            title = { Text("Reset Entire Timetable?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "All $modifiedDaysCount modified day(s) will be restored to the original 365-day timetable (চিরস্থায়ী নামাজ পঞ্জিকা). You can still tap Undo right after if needed.",
                    color = Color(0xFFD1D5DB),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        manager.resetAllToDefault()
                        showResetAllDialog = false
                        Toast.makeText(context, "Restored default 365-day timetable", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Reset All", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetAllDialog = false }) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }
            },
            containerColor = DarkBackground
        )
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "365-Day Timetable",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (modifiedDaysCount > 0) {
                                "চিরস্থায়ী পঞ্জিকা • $modifiedDaysCount day(s) edited"
                            } else {
                                "চিরস্থায়ী নামাজ পঞ্জিকা • Default"
                            },
                            color = if (modifiedDaysCount > 0) currentTheme.primary else Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (manager.undo()) {
                                Toast.makeText(context, "Undid last change", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = canUndo
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo",
                            tint = if (canUndo) currentTheme.primary else Color(0xFF4B5563)
                        )
                    }

                    IconButton(
                        onClick = { showResetAllDialog = true },
                        enabled = modifiedDaysCount > 0
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset All",
                            tint = if (modifiedDaysCount > 0) Color(0xFFEF4444) else Color(0xFF4B5563)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xDD0D0E12)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Mode Switcher Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackground)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModePillTab(
                    title = "Single Day (দিনভিত্তিক)",
                    selected = editorMode == TimetableEditorMode.SINGLE_DAY,
                    primaryColor = currentTheme.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { editorMode = TimetableEditorMode.SINGLE_DAY }
                )
                ModePillTab(
                    title = "Bulk Edit (একসাথে)",
                    selected = editorMode == TimetableEditorMode.BULK_EDIT,
                    primaryColor = currentTheme.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { editorMode = TimetableEditorMode.BULK_EDIT }
                )
            }

            when (editorMode) {
                TimetableEditorMode.SINGLE_DAY -> SingleDayEditorContent(manager = manager, version = version)
                TimetableEditorMode.BULK_EDIT -> BulkEditorContent(manager = manager, version = version)
            }
        }
    }
}

@Composable
private fun ModePillTab(
    title: String,
    selected: Boolean,
    primaryColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) primaryColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (selected) Color.Black else Color(0xFFD1D5DB),
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SingleDayEditorContent(
    manager: PrayerTimetableOverrideManager,
    version: Long
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val today = remember { Calendar.getInstance() }

    var selectedMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH) + 1) } // 1..12
    var selectedDay by remember { mutableIntStateOf(today.get(Calendar.DAY_OF_MONTH)) }

    val daysInMonth = remember(selectedMonth, version) {
        manager.getDaysInMonth(selectedMonth)
    }
    val clampedDay = remember(selectedDay, daysInMonth) {
        if (daysInMonth.isEmpty()) 1 else selectedDay.coerceIn(daysInMonth.first(), daysInMonth.last())
    }
    LaunchedEffect(clampedDay) {
        if (selectedDay != clampedDay) selectedDay = clampedDay
    }

    val currentTimes = remember(selectedMonth, clampedDay, version) {
        manager.getDayTimes(selectedMonth, clampedDay)
    }
    val defaultTimes = remember(selectedMonth, clampedDay) {
        manager.getDefaultDayTimes(selectedMonth, clampedDay)
    }
    val isCurrentDayModified = remember(selectedMonth, clampedDay, version) {
        manager.isDayModified(selectedMonth, clampedDay)
    }

    var editingSlot by remember { mutableStateOf<Pair<PrayerSlotMeta, String>?>(null) }

    if (editingSlot != null) {
        val (slotMeta, rawTime) = editingSlot!!
        DirectTimeInputDialog(
            slotMeta = slotMeta,
            initialRawTime = rawTime,
            manager = manager,
            primaryColor = currentTheme.primary,
            onDismiss = { editingSlot = null },
            onConfirm = { newRaw ->
                val ok = manager.updateEntryTime(selectedMonth, clampedDay, slotMeta.index, newRaw)
                if (ok) {
                    Toast.makeText(context, "${slotMeta.nameEn} updated", Toast.LENGTH_SHORT).show()
                }
                editingSlot = null
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Month Tabs
        ScrollableTabRow(
            selectedTabIndex = (selectedMonth - 1).coerceIn(0, 11),
            containerColor = Color.Transparent,
            contentColor = currentTheme.primary,
            edgePadding = 12.dp,
            indicator = {},
            divider = {}
        ) {
            BengaliFormatter.BN_MONTHS.forEachIndexed { idx, monthName ->
                val monthNum = idx + 1
                val isSelected = monthNum == selectedMonth
                Tab(
                    selected = isSelected,
                    onClick = { selectedMonth = monthNum },
                    modifier = Modifier
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) currentTheme.primary else CardBackground)
                        .border(
                            1.dp,
                            if (isSelected) currentTheme.primary else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$monthNum. $monthName",
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // Day Header + Quick Jump Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CardBackground)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${BengaliFormatter.toBn(clampedDay)} ${BengaliFormatter.BN_MONTHS[selectedMonth - 1]}",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isCurrentDayModified) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(currentTheme.primary.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Edited",
                                color = currentTheme.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isCurrentDayModified) {
                        TextButton(
                            onClick = {
                                manager.resetDayToDefault(selectedMonth, clampedDay)
                                Toast.makeText(context, "Day reset to default", Toast.LENGTH_SHORT).show()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text("Reset Day", color = Color(0xFFEF4444), fontSize = 11.sp)
                        }
                    }
                    SmallNavButton("Prev") {
                        if (clampedDay > 1) {
                            selectedDay = clampedDay - 1
                        } else {
                            val prevMonth = if (selectedMonth == 1) 12 else selectedMonth - 1
                            selectedMonth = prevMonth
                            selectedDay = manager.getDaysInMonth(prevMonth).lastOrNull() ?: 28
                        }
                    }
                    SmallNavButton("Today", accentColor = currentTheme.primary) {
                        selectedMonth = today.get(Calendar.MONTH) + 1
                        selectedDay = today.get(Calendar.DAY_OF_MONTH)
                    }
                    SmallNavButton("Next") {
                        val maxDay = daysInMonth.lastOrNull() ?: 31
                        if (clampedDay < maxDay) {
                            selectedDay = clampedDay + 1
                        } else {
                            val nextMonth = if (selectedMonth == 12) 1 else selectedMonth + 1
                            selectedMonth = nextMonth
                            selectedDay = 1
                        }
                    }
                }
            }

            // Quick Day Strip (1..31)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(daysInMonth) { dayNum ->
                    val isSelected = dayNum == clampedDay
                    val dayModified = remember(selectedMonth, dayNum, version) {
                        manager.isDayModified(selectedMonth, dayNum)
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    isSelected -> currentTheme.primary
                                    dayModified -> currentTheme.primary.copy(alpha = 0.18f)
                                    else -> Color(0xFF1E2330)
                                }
                            )
                            .border(
                                1.dp,
                                when {
                                    isSelected -> currentTheme.primary
                                    dayModified -> currentTheme.primary.copy(alpha = 0.5f)
                                    else -> Color.White.copy(alpha = 0.08f)
                                },
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedDay = dayNum },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = BengaliFormatter.toBn(dayNum),
                                color = if (isSelected) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (dayModified && !isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(currentTheme.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 11 Prayer Entries List
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(PrayerTimetableOverrideManager.PRAYER_SLOTS) { idx, slot ->
                val rawTime = currentTimes.getOrElse(idx) { "12-00" }
                val defaultRaw = defaultTimes.getOrElse(idx) { rawTime }
                val isModified = rawTime != defaultRaw
                val stripeColor = SLOT_COLORS.getOrElse(idx) { GoldAccent }
                val displayEn = manager.formatDisplayTime(rawTime)
                val displayBn = BengaliFormatter.toBn(displayEn)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (slot.isProhibited) Color(0x1EEF5350) else CardBackground
                        )
                        .border(
                            1.dp,
                            when {
                                isModified -> currentTheme.primary.copy(alpha = 0.55f)
                                slot.isProhibited -> Color(0x44EF5350)
                                else -> Color.White.copy(alpha = 0.08f)
                            },
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Stripe + Prayer Name
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(stripeColor)
                        )
                        Column {
                            Text(
                                text = slot.nameBn,
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isModified) {
                                    "${slot.periodBn} • Default: ${BengaliFormatter.toBn(manager.formatDisplayTime(defaultRaw))}"
                                } else {
                                    "${slot.nameEn} (${slot.periodBn})"
                                },
                                color = if (isModified) currentTheme.primary else Color(0xFF9CA3AF),
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Right: -5, -1, [Time], +1, +5
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MinuteStepChip("-5") {
                            manager.shiftEntryTime(selectedMonth, clampedDay, idx, -5)
                        }
                        MinuteStepChip("-1") {
                            manager.shiftEntryTime(selectedMonth, clampedDay, idx, -1)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isModified) currentTheme.primary.copy(alpha = 0.22f)
                                    else Color(0xFF232836)
                                )
                                .border(
                                    1.dp,
                                    if (isModified) currentTheme.primary else Color.White.copy(alpha = 0.15f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { editingSlot = slot to rawTime }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayBn,
                                color = if (isModified) currentTheme.primary else Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        MinuteStepChip("+1") {
                            manager.shiftEntryTime(selectedMonth, clampedDay, idx, 1)
                        }
                        MinuteStepChip("+5") {
                            manager.shiftEntryTime(selectedMonth, clampedDay, idx, 5)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallNavButton(
    label: String,
    accentColor: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF232836))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = accentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MinuteStepChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF1E2330))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color(0xFFE5E7EB),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DirectTimeInputDialog(
    slotMeta: PrayerSlotMeta,
    initialRawTime: String,
    manager: PrayerTimetableOverrideManager,
    primaryColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val initialParts = remember(initialRawTime) {
        manager.parseRawTimeParts(initialRawTime) ?: (12 to 0)
    }
    var hourText by remember { mutableStateOf(initialParts.first.toString()) }
    var minuteText by remember { mutableStateOf(String.format(Locale.ENGLISH, "%02d", initialParts.second)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(slotMeta.nameBn, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("${slotMeta.nameEn} • ${slotMeta.periodBn} (12-hour format)", color = Color(0xFF9CA3AF), fontSize = 12.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = { v ->
                            if (v.length <= 2 && v.all { it.isDigit() }) {
                                hourText = v
                                errorMsg = null
                            }
                        },
                        label = { Text("Hour (1-12)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Text(":", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { v ->
                            if (v.length <= 2 && v.all { it.isDigit() }) {
                                minuteText = v
                                errorMsg = null
                            }
                        },
                        label = { Text("Min (00-59)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = Color(0xFFEF4444), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = hourText.toIntOrNull()
                    val m = minuteText.toIntOrNull()
                    if (h == null || h !in 1..12) {
                        errorMsg = "Hour must be between 1 and 12"
                        return@Button
                    }
                    if (m == null || m !in 0..59) {
                        errorMsg = "Minute must be between 00 and 59"
                        return@Button
                    }
                    onConfirm(manager.formatRawTime(h, m))
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF9CA3AF))
            }
        },
        containerColor = DarkBackground
    )
}

@Composable
private fun BulkEditorContent(
    manager: PrayerTimetableOverrideManager,
    version: Long
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val today = remember { Calendar.getInstance() }

    var scope by remember { mutableStateOf(BulkScope.SELECTED_MONTH) }
    var selectedMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH) + 1) }

    var rangeStartMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH) + 1) }
    var rangeStartDay by remember { mutableIntStateOf(1) }
    var rangeEndMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH) + 1) }
    var rangeEndDay by remember { mutableIntStateOf(manager.getDaysInMonth(today.get(Calendar.MONTH) + 1).lastOrNull() ?: 28) }

    var selectedPrayers by remember { mutableStateOf(setOf(8)) } // Default: Maghrib or any
    var deltaMinutes by remember { mutableIntStateOf(0) }
    var deltaInputText by remember { mutableStateOf("0") }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val targetDays = remember(scope, selectedMonth, rangeStartMonth, rangeStartDay, rangeEndMonth, rangeEndDay, version) {
        when (scope) {
            BulkScope.ALL_YEAR -> manager.buildDayListForAllYear()
            BulkScope.SELECTED_MONTH -> manager.buildDayListForMonth(selectedMonth)
            BulkScope.DATE_RANGE -> manager.buildDayListForRange(rangeStartMonth, rangeStartDay, rangeEndMonth, rangeEndDay)
        }
    }

    val preview = remember(targetDays, selectedPrayers, deltaMinutes, version) {
        manager.previewBulkShift(targetDays, selectedPrayers, deltaMinutes)
    }

    fun updateDelta(newVal: Int) {
        val clamped = newVal.coerceIn(-180, 180)
        deltaMinutes = clamped
        deltaInputText = clamped.toString()
    }

    if (showConfirmDialog) {
        val sign = if (deltaMinutes > 0) "+$deltaMinutes" else "$deltaMinutes"
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Bulk Edit", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Shift ${selectedPrayers.size} prayer(s) by $sign minute(s) across ${targetDays.size} day(s)?\n\nYou can tap Undo in the top bar anytime if you need to revert.",
                    color = Color(0xFFD1D5DB),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = manager.bulkShiftTimes(targetDays, selectedPrayers, deltaMinutes)
                        showConfirmDialog = false
                        Toast.makeText(
                            context,
                            "Updated $updated day(s) successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                ) {
                    Text("Apply", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }
            },
            containerColor = DarkBackground
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Step 1: Target Scope
        item {
            SectionCard(title = "1. Select Days (কোন দিনগুলোতে?)") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScopeChip("All 365 Days", scope == BulkScope.ALL_YEAR, currentTheme.primary, Modifier.weight(1f)) {
                        scope = BulkScope.ALL_YEAR
                    }
                    ScopeChip("1 Month", scope == BulkScope.SELECTED_MONTH, currentTheme.primary, Modifier.weight(1f)) {
                        scope = BulkScope.SELECTED_MONTH
                    }
                    ScopeChip("Date Range", scope == BulkScope.DATE_RANGE, currentTheme.primary, Modifier.weight(1f)) {
                        scope = BulkScope.DATE_RANGE
                    }
                }

                when (scope) {
                    BulkScope.ALL_YEAR -> {
                        Text(
                            text = "Applies to all ${targetDays.size} days of the perpetual timetable.",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp
                        )
                    }
                    BulkScope.SELECTED_MONTH -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            itemsIndexed(BengaliFormatter.BN_MONTHS) { idx, name ->
                                val m = idx + 1
                                val isSel = m == selectedMonth
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) currentTheme.primary else Color(0xFF1E2330))
                                        .clickable { selectedMonth = m }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "$m. $name",
                                        color = if (isSel) Color.Black else Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                    BulkScope.DATE_RANGE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DateStepperRow(
                                label = "From",
                                month = rangeStartMonth,
                                day = rangeStartDay,
                                maxDayInMonth = manager.getDaysInMonth(rangeStartMonth).lastOrNull() ?: 31,
                                primaryColor = currentTheme.primary,
                                onMonthChange = { m ->
                                    rangeStartMonth = m
                                    val maxD = manager.getDaysInMonth(m).lastOrNull() ?: 28
                                    if (rangeStartDay > maxD) rangeStartDay = maxD
                                },
                                onDayChange = { d -> rangeStartDay = d }
                            )
                            DateStepperRow(
                                label = "To",
                                month = rangeEndMonth,
                                day = rangeEndDay,
                                maxDayInMonth = manager.getDaysInMonth(rangeEndMonth).lastOrNull() ?: 31,
                                primaryColor = currentTheme.primary,
                                onMonthChange = { m ->
                                    rangeEndMonth = m
                                    val maxD = manager.getDaysInMonth(m).lastOrNull() ?: 28
                                    if (rangeEndDay > maxD) rangeEndDay = maxD
                                },
                                onDayChange = { d -> rangeEndDay = d }
                            )
                        }
                    }
                }
            }
        }

        // Step 2: Select Prayers
        item {
            SectionCard(title = "2. Select Prayer(s) (কোন ওয়াক্ত?)") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallNavButton("Select All (সবগুলো)", accentColor = currentTheme.primary) {
                        selectedPrayers = PrayerTimetableOverrideManager.PRAYER_SLOTS.map { it.index }.toSet()
                    }
                    SmallNavButton("Clear") {
                        selectedPrayers = emptySet()
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PrayerTimetableOverrideManager.PRAYER_SLOTS.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach { slot ->
                                val isSelected = selectedPrayers.contains(slot.index)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (isSelected) currentTheme.primary.copy(alpha = 0.22f)
                                            else Color(0xFF1E2330)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) currentTheme.primary else Color.White.copy(alpha = 0.08f),
                                            RoundedCornerShape(9.dp)
                                        )
                                        .clickable {
                                            selectedPrayers = if (isSelected) {
                                                selectedPrayers - slot.index
                                            } else {
                                                selectedPrayers + slot.index
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(SLOT_COLORS.getOrElse(slot.index) { GoldAccent })
                                        )
                                        Text(
                                            text = slot.nameBn,
                                            color = if (isSelected) currentTheme.primary else Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Step 3: Minute Shift
        item {
            SectionCard(title = "3. Shift Minutes (কত মিনিট পরিবর্তন?)") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MinuteStepChip("-1") { updateDelta(deltaMinutes - 1) }
                    OutlinedTextField(
                        value = deltaInputText,
                        onValueChange = { v ->
                            if (v.isEmpty() || v == "-" || v.toIntOrNull() != null) {
                                deltaInputText = v
                                v.toIntOrNull()?.let { deltaMinutes = it.coerceIn(-180, 180) }
                            }
                        },
                        label = { Text("Minutes (±)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    MinuteStepChip("+1") { updateDelta(deltaMinutes + 1) }
                }

                // Quick presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf(-10, -5, -2, -1, 1, 2, 5, 10).forEach { preset ->
                        val label = if (preset > 0) "+$preset" else "$preset"
                        val isSel = deltaMinutes == preset
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (isSel) currentTheme.primary else Color(0xFF1E2330))
                                .clickable { updateDelta(preset) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSel) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Step 4: Preview & Apply
        item {
            SectionCard(title = "4. Preview & Apply") {
                val sign = if (deltaMinutes > 0) "+$deltaMinutes" else "$deltaMinutes"
                Text(
                    text = "Affected: ${preview.affectedDaysCount} day(s) • ${selectedPrayers.size} prayer(s) • Shift: $sign min",
                    color = currentTheme.primary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )

                if (preview.samples.isNotEmpty() && deltaMinutes != 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF131A26))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        preview.samples.forEach { s ->
                            val slotName = PrayerTimetableOverrideManager.PRAYER_SLOTS
                                .getOrNull(s.prayerIndex)?.nameBn ?: ""
                            val mName = BengaliFormatter.BN_MONTHS.getOrElse(s.month - 1) { "" }
                            Text(
                                text = "${BengaliFormatter.toBn(s.day)} $mName ($slotName): ${BengaliFormatter.toBn(manager.formatDisplayTime(s.beforeTime))} → ${BengaliFormatter.toBn(manager.formatDisplayTime(s.afterTime))}",
                                color = Color(0xFFD1D5DB),
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                val canApply = targetDays.isNotEmpty() && selectedPrayers.isNotEmpty() && deltaMinutes != 0
                Button(
                    onClick = { showConfirmDialog = true },
                    enabled = canApply,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = currentTheme.primary,
                        disabledContainerColor = Color(0xFF374151)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = null,
                        tint = if (canApply) Color.Black else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Apply Bulk Edit",
                        color = if (canApply) Color.Black else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBackground)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
private fun ScopeChip(
    label: String,
    selected: Boolean,
    primaryColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) primaryColor else Color(0xFF1E2330))
            .border(
                1.dp,
                if (selected) primaryColor else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(9.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.White,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DateStepperRow(
    label: String,
    month: Int,
    day: Int,
    maxDayInMonth: Int,
    primaryColor: Color,
    onMonthChange: (Int) -> Unit,
    onDayChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF131A26))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = primaryColor, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MinuteStepChip("◀") { onMonthChange(if (month == 1) 12 else month - 1) }
            Text(
                text = BengaliFormatter.BN_MONTHS[month - 1],
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(68.dp),
                textAlign = TextAlign.Center
            )
            MinuteStepChip("▶") { onMonthChange(if (month == 12) 1 else month + 1) }

            Spacer(modifier = Modifier.width(4.dp))

            MinuteStepChip("-") { onDayChange(if (day <= 1) maxDayInMonth else day - 1) }
            Text(
                text = BengaliFormatter.toBn(day),
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(24.dp),
                textAlign = TextAlign.Center
            )
            MinuteStepChip("+") { onDayChange(if (day >= maxDayInMonth) 1 else day + 1) }
        }
    }
}
