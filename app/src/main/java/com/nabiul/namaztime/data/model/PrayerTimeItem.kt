package com.nabiul.namaztime.data.model

import androidx.compose.ui.graphics.Color

enum class AlarmMode {
    AZAN,
    BEEP,
    MUTE
}

data class PrayerTimeItem(
    val index: Int,                  // 1 .. 11
    val indexBn: String,             // "১", "২", ... "১১"
    val id: String,                  // Unique identifier
    val nameBn: String,              // e.g. "সেহরী শেষ ফযর আরম্ভ"
    val nameEn: String,              // e.g. "Sehri End / Fajr Start"
    val periodBn: String,            // "ভোর", "সকাল", "বেলা", "দুপুর", "বিকাল", "সন্ধ্যা", "রাত"
    val timeFormattedBn: String,     // e.g. "০৪:২১:০০"
    val timeFormattedEn: String,     // e.g. "4:21:00 AM"
    val timeMillis: Long,
    val stripeColor: Color,
    val isProhibited: Boolean = false, // True for Zawal
    val isActive: Boolean = false,
    val alarmMode: AlarmMode = AlarmMode.AZAN
)

data class DayPrayerSchedule(
    val hijriDateBn: String,         // e.g. "৬ সফর, ১৪৪৬ হিজরি"
    val gregorianDateBn: String,     // e.g. "শুক্রবার, ৬ নভেম্বর ২০২৬"
    val locationNameBn: String,      // e.g. "মজলিশপুর, শাশন (উত্তর ২৪ পরগনা)"
    val locationStatusBn: String,    // e.g. "(অফলাইন নির্ভুল বাৎসরিক তালিকা)"
    val prayers: List<PrayerTimeItem>,
    val activePrayer: PrayerTimeItem?,
    val nextPrayer: PrayerTimeItem?,
    val remainingMillisToNext: Long,
    val elapsedFractionOfActive: Float // 0.0f .. 1.0f for circular ring
)
