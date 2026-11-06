package com.nabiul.namaztime.calculation

import java.util.Calendar
import java.util.Date
import kotlin.math.*

object AdhanCalculationEngine {

    enum class CalculationMethod(val fajrAngle: Double, val ishaAngle: Double) {
        KARACHI(18.0, 18.0),             // University of Islamic Sciences, Karachi (India/Pakistan/Bangladesh)
        MUSLIM_WORLD_LEAGUE(18.0, 17.0),
        ISNA(15.0, 15.0),
        UMM_AL_QURA(18.5, 90.0),         // 90 min after Maghrib for Isha
        EGYPT(19.5, 17.5)
    }

    enum class Madhab(val shadowFactor: Double) {
        SHAFI(1.0),
        HANAFI(2.0)
    }

    data class CalculatedTimes(
        val fajr: Date,
        val sunrise: Date,
        val zawal: Date,
        val dhuhr: Date,
        val asr: Date,
        val maghrib: Date,
        val isha: Date
    )

    fun calculate(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneOffsetHours: Double,
        method: CalculationMethod = CalculationMethod.KARACHI,
        madhab: Madhab = Madhab.HANAFI
    ): CalculatedTimes {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Julian Day
        val jd = julianDay(year, month, day) - longitude / (15.0 * 24.0)

        // Solar coordinates
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))

        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val declination = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        val eqt = q / 15.0 - fixHour(ra)

        // Noon / Transit (Dhuhr)
        val noon = fixHour(12.0 + timeZoneOffsetHours - longitude / 15.0 - eqt)

        // Sunrise & Sunset (elevation -0.8333 degrees)
        val sunAlt = -0.8333
        val sunriseDiff = sunAngleTime(sunAlt, latitude, declination) / 15.0
        val sunriseHour = noon - sunriseDiff
        val sunsetHour = noon + sunriseDiff

        // Fajr
        val fajrDiff = sunAngleTime(-method.fajrAngle, latitude, declination) / 15.0
        val fajrHour = noon - fajrDiff

        // Isha
        val ishaHour = if (method == CalculationMethod.UMM_AL_QURA) {
            sunsetHour + 1.5 // 90 mins
        } else {
            val ishaDiff = sunAngleTime(-method.ishaAngle, latitude, declination) / 15.0
            noon + ishaDiff
        }

        // Asr
        val asrAlt = -Math.toDegrees(atan(1.0 / (madhab.shadowFactor + tan(Math.toRadians(abs(latitude - declination))))))
        val asrDiff = sunAngleTime(asrAlt, latitude, declination) / 15.0
        val asrHour = noon + asrDiff

        // Zawal: 10 minutes before Dhuhr noon
        val zawalHour = noon - (10.0 / 60.0)

        return CalculatedTimes(
            fajr = hourToDate(calendar, fajrHour),
            sunrise = hourToDate(calendar, sunriseHour),
            zawal = hourToDate(calendar, zawalHour),
            dhuhr = hourToDate(calendar, noon),
            asr = hourToDate(calendar, asrHour),
            maghrib = hourToDate(calendar, sunsetHour),
            isha = hourToDate(calendar, ishaHour)
        )
    }

    private fun sunAngleTime(angle: Double, lat: Double, dec: Double): Double {
        val cosH = (sin(Math.toRadians(angle)) - sin(Math.toRadians(lat)) * sin(Math.toRadians(dec))) /
                (cos(Math.toRadians(lat)) * cos(Math.toRadians(dec)))
        return if (cosH > 1.0) 0.0 else if (cosH < -1.0) 180.0 else Math.toDegrees(acos(cosH))
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun fixAngle(a: Double): Double {
        var b = a - 360.0 * floor(a / 360.0)
        if (b < 0) b += 360.0
        return b
    }

    private fun fixHour(a: Double): Double {
        var b = a - 24.0 * floor(a / 24.0)
        if (b < 0) b += 24.0
        return b
    }

    private fun hourToDate(calendar: Calendar, hourFraction: Double): Date {
        val cal = calendar.clone() as Calendar
        val h = fixHour(hourFraction)
        val hours = h.toInt()
        val minutes = ((h - hours) * 60).toInt()
        val seconds = ((((h - hours) * 60) - minutes) * 60).toInt()
        cal.set(Calendar.HOUR_OF_DAY, hours)
        cal.set(Calendar.MINUTE, minutes)
        cal.set(Calendar.SECOND, seconds)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }
}
