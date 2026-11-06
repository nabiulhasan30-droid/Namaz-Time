package com.nabiul.namaztime.data.repository

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.nabiul.namaztime.calculation.HijriCalendarHelper
import com.nabiul.namaztime.data.local.JsonPrayerDatabase
import com.nabiul.namaztime.data.model.AlarmMode
import com.nabiul.namaztime.data.model.DayPrayerSchedule
import com.nabiul.namaztime.data.model.PrayerTimeItem
import com.nabiul.namaztime.ui.theme.*
import com.nabiul.namaztime.util.BengaliFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PrayerRepository(private val context: Context) {

    private val jsonDatabase = JsonPrayerDatabase(context)
    private val timeFormat12En = SimpleDateFormat("h:mm:ss a", Locale.ENGLISH)
    private val timeFormat24En = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH)

    private val STRIPE_COLORS = listOf(
        FajrColor,               // 1. সেহরী শেষ ফযর আরম্ভ
        SunriseColor,            // 2. ফযর শেষ
        Color(0xFF64B5F6),       // 3. ইশরাক আরম্ভ
        Color(0xFF81C784),       // 4. চাশত আরম্ভ
        ZawalColor,              // 5. জোয়াল আরম্ভ
        ZuhrColor,               // 6. জোহর বা জুমা আরম্ভ
        AsrColor,                // 7. আসর আরম্ভ
        Color(0xFFFFB74D),       // 8. আসর শেষ
        MaghribColor,            // 9. ইফতার বা মাগরিব আরম্ভ
        IshaColor,               // 10. আওয়াবিন শেষ ইশা আরম্ভ
        Color(0xFF9575CD)        // 11. মধ্যরাত্রি বা তাহাজ্জুদ আরম্ভ
    )

    fun getDaySchedule(now: Date = Date()): DayPrayerSchedule {
        val calendar = Calendar.getInstance().apply { time = now }
        val currentTimeMillis = now.time

        // Full Bengali Gregorian Date
        val dayOfWeekIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sunday
        val dayBn = BengaliFormatter.BN_DAYS[dayOfWeekIndex.coerceIn(0, 6)]
        val dayNumBn = BengaliFormatter.toBn(calendar.get(Calendar.DAY_OF_MONTH))
        val monthBn = BengaliFormatter.BN_MONTHS[calendar.get(Calendar.MONTH)]
        val yearBn = BengaliFormatter.toBn(calendar.get(Calendar.YEAR))
        val gregorianDateBn = "$dayBn, $dayNumBn $monthBn $yearBn"

        // Full Bengali Hijri Date
        val hijri = HijriCalendarHelper.getHijriDate(calendar)
        val hijriDayBn = BengaliFormatter.toBn(hijri.day)
        val hijriYearBn = BengaliFormatter.toBn(hijri.year)
        val hijriDateBn = "$hijriDayBn ${hijri.monthNameBn}, $hijriYearBn হিজরি"

        val rawEntries = jsonDatabase.getScheduleForDate(calendar) ?: emptyList()

        val prayerItems = rawEntries.mapIndexed { idx, entry ->
            val color = STRIPE_COLORS.getOrElse(idx) { GoldAccent }
            val time12 = timeFormat12En.format(entry.date)
            val time24 = timeFormat24En.format(entry.date)
            val timeBn = BengaliFormatter.toBn(time12)

            PrayerTimeItem(
                index = entry.index,
                indexBn = BengaliFormatter.toBn(entry.index),
                id = entry.id,
                nameBn = entry.nameBn,
                nameEn = entry.nameEn,
                periodBn = entry.periodBn,
                timeFormattedBn = timeBn,
                timeFormattedEn = time12,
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

        // If time is before the first entry (before Fajr/Sehri)
        if (active == null && prayerItems.isNotEmpty()) {
            active = prayerItems.last() // yesterday midnight/tahajjud
            next = prayerItems.first()
        }

        // If time is after the last entry (after 11 PM Tahajjud)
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

        // Mark isActive on the current active item
        val updatedPrayers = prayerItems.map { item ->
            item.copy(isActive = (active != null && item.id == active.id))
        }

        return DayPrayerSchedule(
            hijriDateBn = hijriDateBn,
            gregorianDateBn = gregorianDateBn,
            locationNameBn = "মজলিশপুর, শাশন (উত্তর ২৪ পরগনা)",
            locationStatusBn = "(অফলাইন নির্ভুল বাৎসরিক তালিকা)",
            prayers = updatedPrayers,
            activePrayer = active,
            nextPrayer = next,
            remainingMillisToNext = remainingMillis,
            elapsedFractionOfActive = progressFraction
        )
    }
}
