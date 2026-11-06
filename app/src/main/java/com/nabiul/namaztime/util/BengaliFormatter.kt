package com.nabiul.namaztime.util

object BengaliFormatter {

    private val EN_DIGITS = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
    private val BN_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBn(number: Int): String {
        return toBn(number.toString())
    }

    fun toBn(number: Long): String {
        return toBn(number.toString())
    }

    fun toBn(text: String): String {
        val sb = java.lang.StringBuilder(text.length)
        for (ch in text) {
            val idx = ch - '0'
            if (idx in 0..9) {
                sb.append(BN_DIGITS[idx])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    val BN_DAYS = arrayOf(
        "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"
    )

    val BN_MONTHS = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
}
