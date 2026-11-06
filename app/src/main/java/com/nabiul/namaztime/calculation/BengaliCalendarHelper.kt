package com.nabiul.namaztime.calculation

import com.nabiul.namaztime.util.BengaliFormatter
import java.util.Calendar

/**
 * Accurate West Bengal (পশ্চিমবঙ্গ) Bengali Solar Calendar (বঙ্গাব্দ / বাংলা পঞ্জিকা) Converter.
 * Follows the traditional sidereal Bengal Panjika (Surya Siddhanta) system where:
 * - New Year (পহেলা বৈশাখ) starts on April 15 (Bengali Year = Gregorian Year - 593).
 * - Month transitions occur around the 14th - 18th of each Gregorian month.
 */
object BengaliCalendarHelper {

    val BENGALI_MONTHS = arrayOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )

    data class BengaliDate(
        val day: Int,
        val monthNameBn: String,
        val year: Int,
        val seasonBn: String
    ) {
        fun formatBn(): String {
            val dayBn = BengaliFormatter.toBn(day)
            val yearBn = BengaliFormatter.toBn(year)
            return "$dayBn $monthNameBn, $yearBn বঙ্গাব্দ"
        }
    }

    /**
     * Converts a Gregorian Calendar instance to West Bengal Bengali date.
     */
    fun getBengaliDate(calendar: Calendar): BengaliDate {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) // 0-based: 0 = Jan, 11 = Dec
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Determine Bengali Year (বঙ্গাব্দ)
        // Before April 15 -> year - 594, April 15 onwards -> year - 593
        val bengaliYear = if (month > 3 || (month == 3 && day >= 15)) {
            year - 593
        } else {
            year - 594
        }

        // West Bengal Month start thresholds for Gregorian months:
        // Jan: Magh starts on Jan 15 (Jan 1-14 is Poush)
        // Feb: Falgun starts on Feb 14 (Feb 1-13 is Magh)
        // Mar: Chaitra starts on Mar 15 (Mar 1-14 is Falgun)
        // Apr: Boishakh starts on Apr 15 (Apr 1-14 is Chaitra)
        // May: Jaishtha starts on May 16 (May 1-15 is Boishakh)
        // Jun: Asharh starts on Jun 16 (Jun 1-15 is Jaishtha)
        // Jul: Shrabon starts on Jul 17 (Jul 1-16 is Asharh)
        // Aug: Bhadro starts on Aug 18 (Aug 1-17 is Shrabon)
        // Sep: Ashwin starts on Sep 18 (Sep 1-17 is Bhadro)
        // Oct: Kartik starts on Oct 18 (Oct 1-17 is Ashwin)
        // Nov: Agrahayan starts on Nov 17 (Nov 1-16 is Kartik)
        // Dec: Poush starts on Dec 17 (Dec 1-16 is Agrahayan)

        val bDay: Int
        val bMonthName: String
        val season: String

        when (month) {
            Calendar.JANUARY -> {
                if (day < 15) {
                    bDay = day + 14 + 1 // Poush: Dec has 31 days. Dec 17-31 = 15 days. + day.
                    bMonthName = "পৌষ"
                    season = "শীত"
                } else {
                    bDay = day - 15 + 1
                    bMonthName = "মাঘ"
                    season = "শীত"
                }
            }
            Calendar.FEBRUARY -> {
                if (day < 14) {
                    bDay = day + 17 // Jan 15-31 = 17 days
                    bMonthName = "মাঘ"
                    season = "শীত"
                } else {
                    bDay = day - 14 + 1
                    bMonthName = "ফাল্গুন"
                    season = "বসন্ত"
                }
            }
            Calendar.MARCH -> {
                val isLeap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
                val febDays = if (isLeap) 29 else 28
                val falgunDaysInFeb = febDays - 14 + 1

                if (day < 15) {
                    bDay = falgunDaysInFeb + day
                    bMonthName = "ফাল্গুন"
                    season = "বসন্ত"
                } else {
                    bDay = day - 15 + 1
                    bMonthName = "চৈত্র"
                    season = "বসন্ত"
                }
            }
            Calendar.APRIL -> {
                if (day < 15) {
                    bDay = (31 - 15 + 1) + day // Mar 15-31 = 17 days
                    bMonthName = "চৈত্র"
                    season = "বসন্ত"
                } else {
                    bDay = day - 15 + 1
                    bMonthName = "বৈশাখ"
                    season = "গ্রীষ্ম"
                }
            }
            Calendar.MAY -> {
                if (day < 16) {
                    bDay = (30 - 15 + 1) + day // Apr 15-30 = 16 days
                    bMonthName = "বৈশাখ"
                    season = "গ্রীষ্ম"
                } else {
                    bDay = day - 16 + 1
                    bMonthName = "জ্যৈষ্ঠ"
                    season = "গ্রীষ্ম"
                }
            }
            Calendar.JUNE -> {
                if (day < 16) {
                    bDay = (31 - 16 + 1) + day // May 16-31 = 16 days
                    bMonthName = "জ্যৈষ্ঠ"
                    season = "গ্রীষ্ম"
                } else {
                    bDay = day - 16 + 1
                    bMonthName = "আষাঢ়"
                    season = "বর্ষা"
                }
            }
            Calendar.JULY -> {
                if (day < 17) {
                    bDay = (30 - 16 + 1) + day // Jun 16-30 = 15 days
                    bMonthName = "আষাঢ়"
                    season = "বর্ষা"
                } else {
                    bDay = day - 17 + 1
                    bMonthName = "শ্রাবণ"
                    season = "বর্ষা"
                }
            }
            Calendar.AUGUST -> {
                if (day < 18) {
                    bDay = (31 - 17 + 1) + day // Jul 17-31 = 15 days
                    bMonthName = "শ্রাবণ"
                    season = "বর্ষা"
                } else {
                    bDay = day - 18 + 1
                    bMonthName = "ভাদ্র"
                    season = "শরৎ"
                }
            }
            Calendar.SEPTEMBER -> {
                if (day < 18) {
                    bDay = (31 - 18 + 1) + day // Aug 18-31 = 14 days
                    bMonthName = "ভাদ্র"
                    season = "শরৎ"
                } else {
                    bDay = day - 18 + 1
                    bMonthName = "আশ্বিন"
                    season = "শরৎ"
                }
            }
            Calendar.OCTOBER -> {
                if (day < 18) {
                    bDay = (30 - 18 + 1) + day // Sep 18-30 = 13 days
                    bMonthName = "আশ্বিন"
                    season = "শরৎ"
                } else {
                    bDay = day - 18 + 1
                    bMonthName = "কার্তিক"
                    season = "হেমন্ত"
                }
            }
            Calendar.NOVEMBER -> {
                if (day < 17) {
                    bDay = (31 - 18 + 1) + day // Oct 18-31 = 14 days
                    bMonthName = "কার্তিক"
                    season = "হেমন্ত"
                } else {
                    bDay = day - 17 + 1
                    bMonthName = "অগ্রহায়ণ"
                    season = "হেমন্ত"
                }
            }
            Calendar.DECEMBER -> {
                if (day < 17) {
                    bDay = (30 - 17 + 1) + day // Nov 17-30 = 14 days
                    bMonthName = "অগ্রহায়ণ"
                    season = "হেমন্ত"
                } else {
                    bDay = day - 17 + 1
                    bMonthName = "পৌষ"
                    season = "শীত"
                }
            }
            else -> {
                bDay = day
                bMonthName = "বৈশাখ"
                season = "গ্রীষ্ম"
            }
        }

        return BengaliDate(
            day = bDay,
            monthNameBn = bMonthName,
            year = bengaliYear,
            seasonBn = season
        )
    }
}
