package com.nabiul.namaztime.data.repository

import android.content.Context
import com.nabiul.namaztime.calculation.AdhanCalculationEngine
import com.nabiul.namaztime.calculation.HijriCalendarHelper
import com.nabiul.namaztime.data.local.JsonPrayerDatabase
import com.nabiul.namaztime.data.model.AlarmMode
import com.nabiul.namaztime.data.model.DayPrayerSchedule
import com.nabiul.namaztime.data.model.PrayerTimeItem
import com.nabiul.namaztime.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PrayerRepository(private val context: Context) {

    private val jsonDatabase = JsonPrayerDatabase(context)
    private val timeFormat12 = SimpleDateFormat("h:mm:ss a", Locale.ENGLISH)
    private val gregorianFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH)

    var currentLatitude: Double = 22.72     // Majlishpur / Shasan / Kolkata default
    var currentLongitude: Double = 88.54
    var locationName: String = "Majlishpur, Shasan"
    var locationStatus: String = "(Offline Accurate Table)"
    var useGpsCalculation: Boolean = false

    fun getDaySchedule(now: Date = Date()): DayPrayerSchedule {
        val calendar = Calendar.getInstance().apply { time = now }
        val currentTimeMillis = now.time

        // Dates
        val hijri = HijriCalendarHelper.getHijriDate(calendar)
        val hijriFormatted = hijri.formatEn()
        val gregorianFormatted = gregorianFormat.format(now)

        val tableTimes = jsonDatabase.getTimesForDate(calendar)

        val prayerTimes: List<PrayerTimeItem> = if (!useGpsCalculation && tableTimes != null) {
            listOf(
                PrayerTimeItem("fajr", "Fajr", "ফজর", timeFormat12.format(tableTimes.fajr), tableTimes.fajr.time, FajrColor),
                PrayerTimeItem("sunrise", "Sunrise", "সূর্যোদয়", timeFormat12.format(tableTimes.sunrise), tableTimes.sunrise.time, SunriseColor),
                PrayerTimeItem("zawal", "Zawal", "যাওয়াল", timeFormat12.format(tableTimes.zawal), tableTimes.zawal.time, ZawalColor, isProhibited = true, alarmMode = AlarmMode.MUTE),
                PrayerTimeItem("zuhr", "Zuhr", "যোহর", timeFormat12.format(tableTimes.zuhr), tableTimes.zuhr.time, ZuhrColor),
                PrayerTimeItem("asr", "Asr", "আসর", timeFormat12.format(tableTimes.asr), tableTimes.asr.time, AsrColor),
                PrayerTimeItem("maghrib", "Maghrib", "মাগরিব", timeFormat12.format(tableTimes.maghrib), tableTimes.maghrib.time, MaghribColor),
                PrayerTimeItem("isha", "Isha", "ইশা", timeFormat12.format(tableTimes.isha), tableTimes.isha.time, IshaColor)
            )
        } else {
            val calc = AdhanCalculationEngine.calculate(
                calendar = calendar,
                latitude = currentLatitude,
                longitude = currentLongitude,
                timeZoneOffsetHours = 5.5, // IST
                method = AdhanCalculationEngine.CalculationMethod.KARACHI,
                madhab = AdhanCalculationEngine.Madhab.HANAFI
            )
            listOf(
                PrayerTimeItem("fajr", "Fajr", "ফজর", timeFormat12.format(calc.fajr), calc.fajr.time, FajrColor),
                PrayerTimeItem("sunrise", "Sunrise", "সূর্যোদয়", timeFormat12.format(calc.sunrise), calc.sunrise.time, SunriseColor),
                PrayerTimeItem("zawal", "Zawal", "যাওয়াল", timeFormat12.format(calc.zawal), calc.zawal.time, ZawalColor, isProhibited = true, alarmMode = AlarmMode.MUTE),
                PrayerTimeItem("zuhr", "Zuhr", "যোহর", timeFormat12.format(calc.dhuhr), calc.dhuhr.time, ZuhrColor),
                PrayerTimeItem("asr", "Asr", "আসর", timeFormat12.format(calc.asr), calc.asr.time, AsrColor),
                PrayerTimeItem("maghrib", "Maghrib", "মাগরিব", timeFormat12.format(calc.maghrib), calc.maghrib.time, MaghribColor),
                PrayerTimeItem("isha", "Isha", "ইশা", timeFormat12.format(calc.isha), calc.isha.time, IshaColor)
            )
        }

        // Determine active waqt and next prayer
        var active: PrayerTimeItem? = null
        var next: PrayerTimeItem? = null

        // Ignore Sunrise and Zawal for waqt intervals (or treat them according to prayer rules)
        val validPrayerIntervals = prayerTimes.filter { !it.isProhibited && it.id != "sunrise" }

        for (i in prayerTimes.indices) {
            val p = prayerTimes[i]
            if (p.timeMillis <= currentTimeMillis) {
                active = p
            } else if (next == null && p.timeMillis > currentTimeMillis) {
                next = p
            }
        }

        // If after Isha, active is Isha and next is tomorrow's Fajr
        if (active == null) {
            active = prayerTimes.last()
        }
        if (next == null) {
            val tomorrowFajrMillis = prayerTimes.first().timeMillis + 24 * 60 * 60 * 1000L
            next = prayerTimes.first().copy(timeMillis = tomorrowFajrMillis)
        }

        val remainingMillis = (next.timeMillis - currentTimeMillis).coerceAtLeast(0L)
        val activeStart = active.timeMillis
        val nextEnd = next.timeMillis
        val totalSpan = (nextEnd - activeStart).coerceAtLeast(1L)
        val elapsed = (currentTimeMillis - activeStart).coerceIn(0L, totalSpan)
        val progressFraction = (elapsed.toFloat() / totalSpan.toFloat()).coerceIn(0f, 1f)

        // Mark items with isActive
        val updatedPrayers = prayerTimes.map { item ->
            item.copy(isActive = (item.id == active.id))
        }

        return DayPrayerSchedule(
            hijriDate = hijriFormatted,
            gregorianDate = gregorianFormatted,
            locationName = locationName,
            locationStatus = locationStatus,
            prayers = updatedPrayers,
            activePrayer = active,
            nextPrayer = next,
            remainingMillisToNext = remainingMillis,
            elapsedFractionOfActive = progressFraction
        )
    }
}
