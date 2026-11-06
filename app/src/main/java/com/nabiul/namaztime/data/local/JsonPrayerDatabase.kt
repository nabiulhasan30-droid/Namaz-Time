package com.nabiul.namaztime.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class JsonPrayerDatabase(private val context: Context) {

    private var jsonObject: JsonObject? = null
    private val timeFormat12 = SimpleDateFormat("h:mm:ss a", Locale.ENGLISH)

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

    data class TablePrayerTimes(
        val fajr: Date,
        val sunrise: Date,
        val zawal: Date,
        val zuhr: Date,
        val asr: Date,
        val maghrib: Date,
        val isha: Date
    )

    fun getTimesForDate(calendar: Calendar): TablePrayerTimes? {
        val root = jsonObject ?: return null
        val monthsObj = root.getAsJsonObject("months") ?: return null
        val monthKey = (calendar.get(Calendar.MONTH) + 1).toString()
        val monthData = monthsObj.getAsJsonObject(monthKey) ?: return null
        val daysObj = monthData.getAsJsonObject("days") ?: return null
        val dayKey = calendar.get(Calendar.DAY_OF_MONTH).toString()
        val dayArray = daysObj.getAsJsonArray(dayKey) ?: return null

        // Array layout:
        // 0: Fajr ("4-51")
        // 1: Sunrise ("6-16")
        // 4: Zawal ("11-40")
        // 5: Zuhr ("12-02")
        // 6: Asr ("3-27")
        // 8: Maghrib ("5-08")
        // 9: Isha ("6-23")

        val fajr = parseTimeToDate(calendar, dayArray.get(0).asString, isPm = false)
        val sunrise = parseTimeToDate(calendar, dayArray.get(1).asString, isPm = false)
        val zawal = parseTimeToDate(calendar, dayArray.get(4).asString, isPm = false)
        val zuhr = parseTimeToDate(calendar, dayArray.get(5).asString, isPm = true)
        val asr = parseTimeToDate(calendar, dayArray.get(6).asString, isPm = true)
        val maghrib = parseTimeToDate(calendar, dayArray.get(8).asString, isPm = true)
        val isha = parseTimeToDate(calendar, dayArray.get(9).asString, isPm = true)

        return TablePrayerTimes(
            fajr = fajr,
            sunrise = sunrise,
            zawal = zawal,
            zuhr = zuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha
        )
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
