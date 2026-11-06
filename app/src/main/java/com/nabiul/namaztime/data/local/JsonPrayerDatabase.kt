package com.nabiul.namaztime.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import java.io.InputStreamReader
import java.util.Calendar
import java.util.Date

class JsonPrayerDatabase(private val context: Context) {

    private var jsonObject: JsonObject? = null

    init {
        loadDatabase()
    }

    private fun loadDatabase() {
        try {
            context.assets.open("database.json").use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    jsonObject = Gson().fromJson(reader, JsonObject::class.java)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    data class RawPrayerEntry(
        val index: Int,
        val id: String,
        val nameBn: String,
        val nameEn: String,
        val periodBn: String,
        val rawTime: String,
        val date: Date,
        val isProhibited: Boolean = false
    )

    fun getScheduleForDate(calendar: Calendar): List<RawPrayerEntry>? {
        val root = jsonObject ?: return null
        val monthsObj = root.getAsJsonObject("months") ?: return null
        val monthKey = (calendar.get(Calendar.MONTH) + 1).toString()
        val monthData = monthsObj.getAsJsonObject(monthKey) ?: return null
        val daysObj = monthData.getAsJsonObject("days") ?: return null
        val dayKey = calendar.get(Calendar.DAY_OF_MONTH).toString()
        val dayArray = daysObj.getAsJsonArray(dayKey) ?: return null

        if (dayArray.size() < 11) return null

        // 11 Entries exactly tailored as requested:
        val items = listOf(
            RawPrayerEntry(
                index = 1,
                id = "fajr_start",
                nameBn = "ফযর আরম্ভ",
                nameEn = "Fajr Start",
                periodBn = "ভোর",
                rawTime = dayArray.get(0).asString,
                date = parseTimeToDate(calendar, dayArray.get(0).asString, isPm = false)
            ),
            RawPrayerEntry(
                index = 2,
                id = "fajr_end",
                nameBn = "ফযর শেষ",
                nameEn = "Fajr End",
                periodBn = "সকাল",
                rawTime = dayArray.get(1).asString,
                date = parseTimeToDate(calendar, dayArray.get(1).asString, isPm = false)
            ),
            RawPrayerEntry(
                index = 3,
                id = "ishraq_start",
                nameBn = "ইশরাক আরম্ভ",
                nameEn = "Ishraq Start",
                periodBn = "সকাল",
                rawTime = dayArray.get(2).asString,
                date = parseTimeToDate(calendar, dayArray.get(2).asString, isPm = false)
            ),
            RawPrayerEntry(
                index = 4,
                id = "chasht_start",
                nameBn = "চাশত আরম্ভ",
                nameEn = "Chasht Start",
                periodBn = "বেলা",
                rawTime = dayArray.get(3).asString,
                date = parseTimeToDate(calendar, dayArray.get(3).asString, isPm = false)
            ),
            RawPrayerEntry(
                index = 5,
                id = "zawal_start",
                nameBn = "জোয়াল আরম্ভ",
                nameEn = "Zawal (Makruh)",
                periodBn = "বেলা",
                rawTime = dayArray.get(4).asString,
                date = parseTimeToDate(calendar, dayArray.get(4).asString, isPm = false),
                isProhibited = true
            ),
            RawPrayerEntry(
                index = 6,
                id = "zuhr_start",
                nameBn = "জোহর আরম্ভ",
                nameEn = "Zuhr Start",
                periodBn = "দুপুর",
                rawTime = dayArray.get(5).asString,
                date = parseZuhrTimeToDate(calendar, dayArray.get(5).asString)
            ),
            RawPrayerEntry(
                index = 7,
                id = "asr_start",
                nameBn = "আসর আরম্ভ",
                nameEn = "Asr Start",
                periodBn = "বিকাল",
                rawTime = dayArray.get(6).asString,
                date = parseTimeToDate(calendar, dayArray.get(6).asString, isPm = true)
            ),
            RawPrayerEntry(
                index = 8,
                id = "asr_end",
                nameBn = "আসর শেষ",
                nameEn = "Asr End",
                periodBn = "বিকাল",
                rawTime = dayArray.get(7).asString,
                date = parseTimeToDate(calendar, dayArray.get(7).asString, isPm = true)
            ),
            RawPrayerEntry(
                index = 9,
                id = "maghrib_start",
                nameBn = "মাগরিব আরম্ভ",
                nameEn = "Maghrib Start",
                periodBn = "সন্ধ্যা",
                rawTime = dayArray.get(8).asString,
                date = parseTimeToDate(calendar, dayArray.get(8).asString, isPm = true)
            ),
            RawPrayerEntry(
                index = 10,
                id = "isha_start",
                nameBn = "ঈশা আরম্ভ",
                nameEn = "Isha Start",
                periodBn = "সন্ধ্যা",
                rawTime = dayArray.get(9).asString,
                date = parseTimeToDate(calendar, dayArray.get(9).asString, isPm = true)
            ),
            RawPrayerEntry(
                index = 11,
                id = "tahajjud_start",
                nameBn = "তাহাজ্জুদ আরম্ভ",
                nameEn = "Tahajjud Start",
                periodBn = "রাত",
                rawTime = dayArray.get(10).asString,
                date = parseTimeToDate(calendar, dayArray.get(10).asString, isPm = true)
            )
        )
        return items
    }

    private fun parseZuhrTimeToDate(baseCal: Calendar, timeStr: String): Date {
        val cal = baseCal.clone() as Calendar
        val parts = timeStr.trim().split("-")
        var hour = if (parts.isNotEmpty()) parts[0].toIntOrNull() ?: 12 else 12
        val min = if (parts.size > 1) parts[1].toIntOrNull() ?: 0 else 0

        if (hour in 1..10) {
            hour += 12
        }

        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, min)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }

    private fun parseTimeToDate(baseCal: Calendar, timeStr: String, isPm: Boolean): Date {
        val cal = baseCal.clone() as Calendar
        val parts = timeStr.trim().split("-")
        var hour = if (parts.isNotEmpty()) parts[0].toIntOrNull() ?: 12 else 12
        val min = if (parts.size > 1) parts[1].toIntOrNull() ?: 0 else 0

        if (isPm && hour < 12) {
            hour += 12
        } else if (!isPm && hour == 12) {
            hour = 0
        }

        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, min)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }
}
