package com.nabiul.namaztime.data.repository

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.nabiul.namaztime.calculation.BengaliCalendarHelper
import com.nabiul.namaztime.calculation.HijriCalendarHelper
import com.nabiul.namaztime.data.config.CalendarConfigManager
import com.nabiul.namaztime.data.local.JsonPrayerDatabase
import com.nabiul.namaztime.data.model.AlarmMode
import com.nabiul.namaztime.data.model.DayPrayerSchedule
import com.nabiul.namaztime.data.model.PrayerTimeItem
import com.nabiul.namaztime.ui.theme.*
import com.nabiul.namaztime.util.BengaliFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PrayerRepository(private val context: Context) {

    private val jsonDatabase = JsonPrayerDatabase(context)

    private val STRIPE_COLORS = listOf(
        FajrColor,               // 1. ফযর আরম্ভ
        SunriseColor,            // 2. ফযর শেষ
        Color(0xFF64B5F6),       // 3. ইশরাক আরম্ভ
        Color(0xFF81C784),       // 4. চাশত আরম্ভ
        ZawalColor,              // 5. জোয়াল আরম্ভ
        ZuhrColor,               // 6. জোহর আরম্ভ
        AsrColor,                // 7. আসর আরম্ভ
        Color(0xFFFFB74D),       // 8. আসর শেষ
        MaghribColor,            // 9. মাগরিব আরম্ভ
        IshaColor,               // 10. ঈশা আরম্ভ
        Color(0xFF9575CD)        // 11. তাহাজ্জুদ আরম্ভ
    )

    fun getDaySchedule(now: Date = Date()): DayPrayerSchedule {
        val calendar = Calendar.getInstance().apply { time = now }
        val currentTimeMillis = now.time

        // Full Bengali Gregorian Date
        val dayOfWeekIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1
        val dayBn = BengaliFormatter.BN_DAYS[dayOfWeekIndex.coerceIn(0, 6)]
        val dayNumBn = BengaliFormatter.toBn(calendar.get(Calendar.DAY_OF_MONTH))
        val monthBn = BengaliFormatter.BN_MONTHS[calendar.get(Calendar.MONTH)]
        val yearBn = BengaliFormatter.toBn(calendar.get(Calendar.YEAR))
        val gregorianDateBn = "$dayBn, $dayNumBn $monthBn $yearBn"

        val rawEntries = jsonDatabase.getScheduleForDate(calendar) ?: emptyList()

        // Maghrib prayer starts at sunset (মাগরিব আরম্ভ / সন্ধ্যা)
        val maghribEntry = rawEntries.find { it.id == "maghrib_start" }

        // Full Bengali Hijri Date:
        // Islamic date transitions after Maghrib (sunset / সন্ধ্যার পর), NOT at midnight.
        // Before Maghrib: remains on the previous Islamic day.
        // After Maghrib: transitions to the new Islamic day.
        val hijriAdjustment = CalendarConfigManager.getInstance(context).getHijriAdjustment()
        val hijri = HijriCalendarHelper.getHijriDate(
            calendar = calendar,
            maghribDate = maghribEntry?.date,
            adjustmentDays = hijriAdjustment
        )
        val hijriDayBn = BengaliFormatter.toBn(hijri.day)
        val hijriYearBn = BengaliFormatter.toBn(hijri.year)
        val hijriDateBn = "$hijriDayBn ${hijri.monthNameBn}, $hijriYearBn হিজরি"

        // Accurate West Bengal Bengali Calendar Date (বঙ্গাব্দ)
        val wbBengali = BengaliCalendarHelper.getBengaliDate(calendar)
        val bengaliDateBn = wbBengali.formatBn()

        val prayerItems = rawEntries.mapIndexed { idx, entry ->
            val color = STRIPE_COLORS.getOrElse(idx) { GoldAccent }

            // Extract 12-hour format without seconds (hours and minutes only: "hh:mm")
            val entryCal = Calendar.getInstance().apply { time = entry.date }
            var hour12 = entryCal.get(Calendar.HOUR)
            if (hour12 == 0) hour12 = 12
            val min = entryCal.get(Calendar.MINUTE)

            val timeRawFormatted = String.format(Locale.ENGLISH, "%02d:%02d", hour12, min)
            val timeBn = BengaliFormatter.toBn(timeRawFormatted)

            // Combined with period, e.g. "ভোর ০৪:২১"
            val fullTimeBn = "${entry.periodBn} $timeBn"

            PrayerTimeItem(
                index = entry.index,
                indexBn = BengaliFormatter.toBn(entry.index),
                id = entry.id,
                nameBn = entry.nameBn,
                nameEn = entry.nameEn,
                periodBn = entry.periodBn,
                timeFormattedBn = fullTimeBn,
                timeFormattedEn = timeRawFormatted,
                timeMillis = entry.date.time,
                stripeColor = color,
                isProhibited = entry.isProhibited,
                alarmMode = if (entry.isProhibited) AlarmMode.MUTE else AlarmMode.AZAN
            )
        }

        // Determine active entry and next entry
        var active: PrayerTimeItem? = null
        var next: PrayerTimeItem? = null

        for (item in prayerItems) {
            if (item.timeMillis <= currentTimeMillis) {
                active = item
            } else if (next == null && item.timeMillis > currentTimeMillis) {
                next = item
            }
        }

        if (active == null && prayerItems.isNotEmpty()) {
            active = prayerItems.last()
            next = prayerItems.first()
        }

        if (next == null && prayerItems.isNotEmpty()) {
            val tomorrowCal = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val tomorrowRaw = jsonDatabase.getScheduleForDate(tomorrowCal)
            val tomorrowFirstMillis = tomorrowRaw?.firstOrNull()?.date?.time
                ?: (prayerItems.first().timeMillis + 24 * 60 * 60 * 1000L)

            next = prayerItems.first().copy(timeMillis = tomorrowFirstMillis)
        }

        val remainingMillis = if (next != null) (next.timeMillis - currentTimeMillis).coerceAtLeast(0L) else 0L
        val activeStart = active?.timeMillis ?: currentTimeMillis
        val nextEnd = next?.timeMillis ?: (currentTimeMillis + 1L)
        val totalSpan = (nextEnd - activeStart).coerceAtLeast(1L)
        val elapsed = (currentTimeMillis - activeStart).coerceIn(0L, totalSpan)
        val progressFraction = (elapsed.toFloat() / totalSpan.toFloat()).coerceIn(0f, 1f)

        val updatedPrayers = prayerItems.map { item ->
            item.copy(isActive = (active != null && item.id == active.id))
        }

        return DayPrayerSchedule(
            hijriDateBn = hijriDateBn,
            bengaliDateBn = bengaliDateBn,
            gregorianDateBn = gregorianDateBn,
            locationNameBn = "",
            locationStatusBn = "",
            prayers = updatedPrayers,
            activePrayer = active,
            nextPrayer = next,
            remainingMillisToNext = remainingMillis,
            elapsedFractionOfActive = progressFraction
        )
    }
}
