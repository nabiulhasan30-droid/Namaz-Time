package com.nabiul.namaztime.data.model

import androidx.compose.ui.graphics.Color

enum class AlarmMode {
    AZAN,
    BEEP,
    MUTE
}

data class PrayerTimeItem(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val timeFormatted: String, // e.g., "5:09:17 AM"
    val timeMillis: Long,
    val stripeColor: Color,
    val isProhibited: Boolean = false, // True for Zawal
    val isActive: Boolean = false,
    val alarmMode: AlarmMode = AlarmMode.AZAN
)

data class DayPrayerSchedule(
    val hijriDate: String,       // e.g. "6 Safar, 1446"
    val gregorianDate: String,   // e.g. "Sun, Jul 12, 2026"
    val locationName: String,    // e.g. "Madinah, Saudi Arabia"
    val locationStatus: String,  // e.g. "(GPS Auto)" or "(Offline Table)"
    val prayers: List<PrayerTimeItem>,
    val activePrayer: PrayerTimeItem?,
    val nextPrayer: PrayerTimeItem?,
    val remainingMillisToNext: Long,
    val elapsedFractionOfActive: Float // 0.0f .. 1.0f for circular ring
)
