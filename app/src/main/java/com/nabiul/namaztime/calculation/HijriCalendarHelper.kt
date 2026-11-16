package com.nabiul.namaztime.calculation

import java.util.Calendar
import kotlin.math.floor

object HijriCalendarHelper {

    val HIJRI_MONTHS_EN = arrayOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    val HIJRI_MONTHS_BN = arrayOf(
        "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জুমাদাল উলা", "জুমাদাস সানি", "রজব", "শাবান",
        "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ্জ"
    )

    data class HijriDate(
        val day: Int,
        val month: Int, // 1..12
        val year: Int,
        val monthNameEn: String,
        val monthNameBn: String
    ) {
        fun formatEn(): String = "$day $monthNameEn, $year"
        fun formatBn(): String = "$day $monthNameBn, $year"
    }

    /**
     * Converts Gregorian Calendar date to Hijri date using accurate astronomical Julian day calculation.
     * Islamic date changes at Maghrib (sunset/evening), NOT at midnight 12:00 AM.
     * If the current time is before Maghrib on the given calendar date, it remains on the Islamic
     * date that began at Maghrib yesterday (cal - 1 day).
     * Once Maghrib arrives, it advances to the new Islamic day.
     */
    fun getHijriDate(
        calendar: Calendar,
        maghribDate: java.util.Date? = null,
        adjustmentDays: Int = 0
    ): HijriDate {
        val cal = calendar.clone() as Calendar

        val isAfterMaghrib = if (maghribDate != null) {
            cal.timeInMillis >= maghribDate.time
        } else {
            // Default Maghrib threshold in West Bengal: ~17:15 (5:15 PM)
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            val min = cal.get(Calendar.MINUTE)
            (hour * 60 + min) >= (17 * 60 + 15)
        }

        // Before Maghrib: date belongs to the Islamic day that began yesterday at Maghrib
        if (!isAfterMaghrib) {
            cal.add(Calendar.DAY_OF_MONTH, -1)
        }

        if (adjustmentDays != 0) {
            cal.add(Calendar.DAY_OF_YEAR, adjustmentDays)
        }

        var year = cal.get(Calendar.YEAR)
        var month = cal.get(Calendar.MONTH) + 1 // 1-12
        val day = cal.get(Calendar.DAY_OF_MONTH)

        if (month < 3) {
            year -= 1
            month += 12
        }

        val a = floor(year / 100.0)
        val b = 2 - a + floor(a / 4.0)

        val jd = floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + day + b - 1524.5

        val z = jd - 1948439.5
        val cyc = floor(z / 10631.0)
        val rem = z - 10631.0 * cyc
        val j = floor((rem - 0.1335) / 354.36667)
        val hYear = (30 * cyc + j).toInt() + 1
        val daysInYear = rem - floor(j * 354.36667 + 0.1335)
        val hMonth = (floor((daysInYear + 0.85) / 29.5)).toInt() + 1
        val hDay = (daysInYear - floor((hMonth - 1) * 29.5) + 1).toInt()

        val clampedMonth = hMonth.coerceIn(1, 12)
        val clampedDay = hDay.coerceIn(1, 30)

        return HijriDate(
            day = clampedDay,
            month = clampedMonth,
            year = hYear,
            monthNameEn = HIJRI_MONTHS_EN[clampedMonth - 1],
            monthNameBn = HIJRI_MONTHS_BN[clampedMonth - 1]
        )
    }

    /**
     * Finds the day adjustment offset needed to match the given target Hijri date on the provided calendar day.
     */
    fun findAdjustmentForTargetDate(
        calendar: Calendar,
        targetDay: Int,
        targetMonth: Int,
        targetYear: Int,
        maghribDate: java.util.Date? = null
    ): Int {
        // Search in range -30..30
        for (k in -30..30) {
            val h = getHijriDate(calendar, maghribDate = maghribDate, adjustmentDays = k)
            if (h.day == targetDay && h.month == targetMonth && h.year == targetYear) {
                return k
            }
        }
        // If year didn't match (e.g. edge cases), check day and month
        for (k in -30..30) {
            val h = getHijriDate(calendar, maghribDate = maghribDate, adjustmentDays = k)
            if (h.day == targetDay && h.month == targetMonth) {
                return k
            }
        }
        // Fallback to day diff
        val base = getHijriDate(calendar, maghribDate = maghribDate, adjustmentDays = 0)
        return targetDay - base.day
    }
}
