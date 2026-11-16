package com.nabiul.namaztime.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class IslamicTheme(
    val id: String,
    val nameBn: String,
    val descriptionBn: String,
    val nameEn: String,
    val descriptionEn: String,
    val primary: Color,
    val secondary: Color,
    val cardBorder: Color,
    val glowColor: Color,
    val overlayTint: Color,
    val backgroundBase: Color
) {
    ROYAL_GOLD(
        id = "royal_gold",
        nameBn = "মসজিদুল হারাম গোল্ড",
        descriptionBn = "সোনালী আভা ও ক্লাসিক ডার্ক মার্বেল",
        nameEn = "Masjid al-Haram Gold",
        descriptionEn = "Golden glow & classic dark marble",
        primary = Color(0xFFE5A93C),
        secondary = Color(0xFF00E5FF),
        cardBorder = Color(0x44E5A93C),
        glowColor = Color(0xFF00BFA5),
        overlayTint = Color(0x33B8860B),
        backgroundBase = Color(0xFF0C0D11)
    ),
    EMERALD_GREEN(
        id = "emerald_green",
        nameBn = "মসজিদে নববী এমেরাল্ড",
        descriptionBn = "সবুজ গম্বুজ ও ইসলামিক পান্না আভা",
        nameEn = "Masjid an-Nabawi Emerald",
        descriptionEn = "Green dome & Islamic emerald glow",
        primary = Color(0xFF2ECC71),
        secondary = Color(0xFFF1C40F),
        cardBorder = Color(0x442ECC71),
        glowColor = Color(0xFF27AE60),
        overlayTint = Color(0x331B5E20),
        backgroundBase = Color(0xFF06150D)
    ),
    MIDNIGHT_BLUE(
        id = "midnight_blue",
        nameBn = "মিডনাইট নেভি ও ক্রিসেন্ট",
        descriptionBn = "নীল আকাশ ও উজ্জ্বল চাঁদনী রাত",
        nameEn = "Midnight Navy & Crescent",
        descriptionEn = "Deep night sky & brilliant moonlight",
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFFA78BFA),
        cardBorder = Color(0x4438BDF8),
        glowColor = Color(0xFF0284C7),
        overlayTint = Color(0x330C2340),
        backgroundBase = Color(0xFF070D18)
    ),
    SUNSET_AMBER(
        id = "sunset_amber",
        nameBn = "ইস্তানবুল সানসেট",
        descriptionBn = "গোধূলি লাল ও উষ্ণ ইসলামিক প্রদীপ",
        nameEn = "Istanbul Sunset Amber",
        descriptionEn = "Twilight amber & warm minaret glow",
        primary = Color(0xFFFB923C),
        secondary = Color(0xFFF43F5E),
        cardBorder = Color(0x44FB923C),
        glowColor = Color(0xFFE11D48),
        overlayTint = Color(0x334A151B),
        backgroundBase = Color(0xFF13090C)
    ),
    ROYAL_PURPLE(
        id = "royal_purple",
        nameBn = "রয়্যাল অমেথিস্ট",
        descriptionBn = "রাজকীয় বেগুনী ও সিলভার গ্লো",
        nameEn = "Royal Amethyst",
        descriptionEn = "Regal purple & celestial silver radiance",
        primary = Color(0xFFC084FC),
        secondary = Color(0xFF67E8F9),
        cardBorder = Color(0x44C084FC),
        glowColor = Color(0xFF9333EA),
        overlayTint = Color(0x332E1065),
        backgroundBase = Color(0xFF0E0717)
    )
}

object ThemeManager {
    private const val PREFS_NAME = "namaz_time_theme_prefs"
    private const val KEY_THEME = "selected_islamic_theme"

    var currentTheme by mutableStateOf(IslamicTheme.ROYAL_GOLD)
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedId = prefs.getString(KEY_THEME, IslamicTheme.ROYAL_GOLD.id)
        currentTheme = IslamicTheme.values().find { it.id == savedId } ?: IslamicTheme.ROYAL_GOLD
    }

    fun setTheme(context: Context, theme: IslamicTheme) {
        currentTheme = theme
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME, theme.id).apply()
    }
}
