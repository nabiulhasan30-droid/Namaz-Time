package com.nabiul.namaztime.ui.theme

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class IslamicTheme(
    val id: String,
    val nameBn: String,
    val descriptionBn: String,
    val nameEn: String,
    val descriptionEn: String,
    val icon: ImageVector,
    val primary: Color,
    val secondary: Color,
    val cardBorder: Color,
    val glowColor: Color,
    val overlayTint: Color,
    val backgroundBase: Color,
    val posterDomeTop: Color,
    val posterDomeBottom: Color,
    val posterDateBg: Color,
    val posterTableBg: Color,
    val posterActiveRowBg: Color,
    val posterFooterBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val archOuterBorder: Color,
    val archInnerBorder: Color
) {
    ROYAL_GOLD(
        id = "royal_gold",
        nameBn = "১. মসজিদুল হারাম গোল্ড",
        descriptionBn = "সোনালী আভা, সবুজ গম্বুজ ও রয়্যাল নীল",
        nameEn = "Masjid al-Haram Gold",
        descriptionEn = "Golden glow, emerald dome & royal navy",
        icon = Icons.Default.Mosque,
        primary = Color(0xFFFFD600),
        secondary = Color(0xFF00E5FF),
        cardBorder = Color(0x66FFD600),
        glowColor = Color(0xFF00E676),
        overlayTint = Color(0x33B8860B),
        backgroundBase = Color(0xFF07090F),
        posterDomeTop = Color(0xFF002E10),
        posterDomeBottom = Color(0xFF004D1C),
        posterDateBg = Color(0xFF001489),
        posterTableBg = Color(0xFF000A6E),
        posterActiveRowBg = Color(0xFF0B3B8C),
        posterFooterBg = Color(0xFF0014D6),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFFFE082),
        archOuterBorder = Color(0xFFD50000),
        archInnerBorder = Color(0xFFFFD600)
    ),
    EMERALD_GREEN(
        id = "emerald_green",
        nameBn = "২. মসজিদে নববী এমেরাল্ড",
        descriptionBn = "সবুজ গম্বুজ ও উজ্জ্বল পান্না আভা",
        nameEn = "Masjid an-Nabawi Emerald",
        descriptionEn = "Green dome & luminous emerald glow",
        icon = Icons.Default.Eco,
        primary = Color(0xFF34D399),
        secondary = Color(0xFFFDE047),
        cardBorder = Color(0x6634D399),
        glowColor = Color(0xFF10B981),
        overlayTint = Color(0x331B5E20),
        backgroundBase = Color(0xFF03110A),
        posterDomeTop = Color(0xFF064E3B),
        posterDomeBottom = Color(0xFF047857),
        posterDateBg = Color(0xFF063B27),
        posterTableBg = Color(0xFF052E1D),
        posterActiveRowBg = Color(0xFF0D5C3B),
        posterFooterBg = Color(0xFF045D3A),
        textPrimary = Color(0xFFECFDF5),
        textSecondary = Color(0xFFA7F3D0),
        archOuterBorder = Color(0xFF10B981),
        archInnerBorder = Color(0xFFFDE047)
    ),
    MIDNIGHT_SAPPHIRE(
        id = "midnight_blue",
        nameBn = "৩. মদিনা মুনলাইট সাফায়ার",
        descriptionBn = "নীল আকাশ ও রুপালি চাঁদনী রাত",
        nameEn = "Madinah Moonlight Sapphire",
        descriptionEn = "Deep night sky & brilliant silver moon",
        icon = Icons.Default.NightsStay,
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFFA78BFA),
        cardBorder = Color(0x6638BDF8),
        glowColor = Color(0xFF0284C7),
        overlayTint = Color(0x330C2340),
        backgroundBase = Color(0xFF050A18),
        posterDomeTop = Color(0xFF0F172A),
        posterDomeBottom = Color(0xFF1E3A8A),
        posterDateBg = Color(0xFF0F2657),
        posterTableBg = Color(0xFF09163B),
        posterActiveRowBg = Color(0xFF1D4ED8),
        posterFooterBg = Color(0xFF1E3A8A),
        textPrimary = Color(0xFFF0F9FF),
        textSecondary = Color(0xFFBAE6FD),
        archOuterBorder = Color(0xFF0284C7),
        archInnerBorder = Color(0xFFE0F2FE)
    ),
    ISTANBUL_RUBY(
        id = "sunset_amber",
        nameBn = "৪. ইস্তানবুল সুলতান রুবি",
        descriptionBn = "রাজকীয় রক্তিম লাল ও উষ্ণ সোনালী",
        nameEn = "Istanbul Sultan Ruby",
        descriptionEn = "Ottoman crimson & warm amber lantern",
        icon = Icons.Default.LocalFireDepartment,
        primary = Color(0xFFFB923C),
        secondary = Color(0xFFF43F5E),
        cardBorder = Color(0x66FB923C),
        glowColor = Color(0xFFE11D48),
        overlayTint = Color(0x334A151B),
        backgroundBase = Color(0xFF13060A),
        posterDomeTop = Color(0xFF4C0519),
        posterDomeBottom = Color(0xFF881337),
        posterDateBg = Color(0xFF430A1C),
        posterTableBg = Color(0xFF2B0712),
        posterActiveRowBg = Color(0xFF7F1D1D),
        posterFooterBg = Color(0xFF6B0F2B),
        textPrimary = Color(0xFFFFF1F2),
        textSecondary = Color(0xFFFDBA74),
        archOuterBorder = Color(0xFFE11D48),
        archInnerBorder = Color(0xFFFBBF24)
    ),
    ROYAL_AMETHYST(
        id = "royal_purple",
        nameBn = "৫. রয়্যাল অ্যামেথিস্ট",
        descriptionBn = "রাজকীয় বেগুনি ও সিলভার দ্যুতি",
        nameEn = "Royal Amethyst",
        descriptionEn = "Regal purple & celestial silver glow",
        icon = Icons.Default.AutoAwesome,
        primary = Color(0xFFC084FC),
        secondary = Color(0xFF67E8F9),
        cardBorder = Color(0x66C084FC),
        glowColor = Color(0xFF9333EA),
        overlayTint = Color(0x332E1065),
        backgroundBase = Color(0xFF0D0618),
        posterDomeTop = Color(0xFF2E1065),
        posterDomeBottom = Color(0xFF581C87),
        posterDateBg = Color(0xFF2A0F54),
        posterTableBg = Color(0xFF1B0938),
        posterActiveRowBg = Color(0xFF6B21A8),
        posterFooterBg = Color(0xFF4C1D95),
        textPrimary = Color(0xFFFAF5FF),
        textSecondary = Color(0xFFE9D5FF),
        archOuterBorder = Color(0xFF9333EA),
        archInnerBorder = Color(0xFF67E8F9)
    ),
    AL_QUDS_TEAL(
        id = "al_quds_teal",
        nameBn = "৬. আল-কুদস জেসমিন টিল",
        descriptionBn = "গভীর ফিরোজা ও মুক্তা-সাদা আভা",
        nameEn = "Al-Quds Jasmine Teal",
        descriptionEn = "Deep turquoise & pearl white serenity",
        icon = Icons.Default.WaterDrop,
        primary = Color(0xFF2DD4BF),
        secondary = Color(0xFFFDE68A),
        cardBorder = Color(0x662DD4BF),
        glowColor = Color(0xFF14B8A6),
        overlayTint = Color(0x33115E59),
        backgroundBase = Color(0xFF041214),
        posterDomeTop = Color(0xFF134E4A),
        posterDomeBottom = Color(0xFF0F766E),
        posterDateBg = Color(0xFF0D3D3F),
        posterTableBg = Color(0xFF07292D),
        posterActiveRowBg = Color(0xFF0F766E),
        posterFooterBg = Color(0xFF0D5C57),
        textPrimary = Color(0xFFF0FDFA),
        textSecondary = Color(0xFF99F6E4),
        archOuterBorder = Color(0xFF0D9488),
        archInnerBorder = Color(0xFFFDE68A)
    ),
    MAKKAH_BRONZE(
        id = "makkah_bronze",
        nameBn = "৭. মক্কা ডেজার্ট ব্রোঞ্জ",
        descriptionBn = "উষ্ণ তামাটে ও শ্যাম্পেন গোল্ড",
        nameEn = "Makkah Desert Bronze",
        descriptionEn = "Warm desert bronze & champagne gold",
        icon = Icons.Default.WbSunny,
        primary = Color(0xFFFBBF24),
        secondary = Color(0xFFFDE68A),
        cardBorder = Color(0x66FBBF24),
        glowColor = Color(0xFFD97706),
        overlayTint = Color(0x3378350F),
        backgroundBase = Color(0xFF120C06),
        posterDomeTop = Color(0xFF451A03),
        posterDomeBottom = Color(0xFF78350F),
        posterDateBg = Color(0xFF3B1B08),
        posterTableBg = Color(0xFF241105),
        posterActiveRowBg = Color(0xFF92400E),
        posterFooterBg = Color(0xFF78350F),
        textPrimary = Color(0xFFFFFBEB),
        textSecondary = Color(0xFFFDE68A),
        archOuterBorder = Color(0xFFD97706),
        archInnerBorder = Color(0xFFFFFBEB)
    ),
    ANDALUSIA_ROSE(
        id = "andalusia_rose",
        nameBn = "৮. আন্দালুসিয়া রোজ গোল্ড",
        descriptionBn = "গোলাপি-সোনালী ও মখমলি বেরি আভা",
        nameEn = "Andalusia Rose Gold",
        descriptionEn = "Velvet berry & luminous rose gold",
        icon = Icons.Default.Favorite,
        primary = Color(0xFFF472B6),
        secondary = Color(0xFFFDE047),
        cardBorder = Color(0x66F472B6),
        glowColor = Color(0xFFDB2777),
        overlayTint = Color(0x33831843),
        backgroundBase = Color(0xFF130711),
        posterDomeTop = Color(0xFF500724),
        posterDomeBottom = Color(0xFF831843),
        posterDateBg = Color(0xFF420A26),
        posterTableBg = Color(0xFF290618),
        posterActiveRowBg = Color(0xFF9D174D),
        posterFooterBg = Color(0xFF701A45),
        textPrimary = Color(0xFFFDF2F8),
        textSecondary = Color(0xFFFBCFE8),
        archOuterBorder = Color(0xFFDB2777),
        archInnerBorder = Color(0xFFFDE047)
    ),
    FIRDAUS_AQUA(
        id = "firdaus_aqua",
        nameBn = "৯. জান্নাতুল ফিরদাউস অ্যাকুয়া",
        descriptionBn = "ঝলমলে অ্যাকুয়া নীল ও হীরক দ্যুতি",
        nameEn = "Firdaus Aqua Diamond",
        descriptionEn = "Radiant aqua cyan & crystal diamond",
        icon = Icons.Default.Diamond,
        primary = Color(0xFF22D3EE),
        secondary = Color(0xFF34D399),
        cardBorder = Color(0x6622D3EE),
        glowColor = Color(0xFF06B6D4),
        overlayTint = Color(0x330369A1),
        backgroundBase = Color(0xFF040E17),
        posterDomeTop = Color(0xFF0C4A6E),
        posterDomeBottom = Color(0xFF0369A1),
        posterDateBg = Color(0xFF0A2E4F),
        posterTableBg = Color(0xFF061B33),
        posterActiveRowBg = Color(0xFF0284C7),
        posterFooterBg = Color(0xFF075985),
        textPrimary = Color(0xFFECFEFF),
        textSecondary = Color(0xFFA5F3FC),
        archOuterBorder = Color(0xFF06B6D4),
        archInnerBorder = Color(0xFFFFFFFF)
    ),
    SAHARA_OLIVE(
        id = "sahara_olive",
        nameBn = "১০. সাহারা পার্ল ও অলিভ",
        descriptionBn = "সতেজ জলপাই সবুজ ও লাইম গোল্ড",
        nameEn = "Sahara Pearl & Olive",
        descriptionEn = "Fresh olive garden & lime gold glow",
        icon = Icons.Default.Spa,
        primary = Color(0xFFA3E635),
        secondary = Color(0xFFFACC15),
        cardBorder = Color(0x66A3E635),
        glowColor = Color(0xFF65A30D),
        overlayTint = Color(0x33365314),
        backgroundBase = Color(0xFF0A0F05),
        posterDomeTop = Color(0xFF365314),
        posterDomeBottom = Color(0xFF3F6212),
        posterDateBg = Color(0xFF253B0C),
        posterTableBg = Color(0xFF172606),
        posterActiveRowBg = Color(0xFF4D7C0F),
        posterFooterBg = Color(0xFF365314),
        textPrimary = Color(0xFFF7FEE7),
        textSecondary = Color(0xFFD9F99D),
        archOuterBorder = Color(0xFF84CC16),
        archInnerBorder = Color(0xFFFACC15)
    )
}

object ThemeManager {
    private const val PREFS_NAME = "namaz_time_theme_prefs"
    private const val KEY_THEME = "selected_islamic_theme"
    private const val KEY_THEME_LAST_UPDATED = "selected_islamic_theme_updated"

    var currentTheme by mutableStateOf(IslamicTheme.ROYAL_GOLD)
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedId = prefs.getString(KEY_THEME, IslamicTheme.ROYAL_GOLD.id)
        currentTheme = IslamicTheme.values().find { it.id == savedId } ?: IslamicTheme.ROYAL_GOLD
    }

    fun getLastUpdated(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_THEME_LAST_UPDATED, 0L)
    }

    fun setTheme(context: Context, theme: IslamicTheme, updatedAt: Long = System.currentTimeMillis()) {
        currentTheme = theme
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_THEME, theme.id)
            .putLong(KEY_THEME_LAST_UPDATED, updatedAt)
            .apply()
    }

    fun applyCloudTheme(context: Context, themeId: String, updatedAt: Long) {
        val matched = IslamicTheme.values().find { it.id == themeId } ?: return
        currentTheme = matched
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_THEME, matched.id)
            .putLong(KEY_THEME_LAST_UPDATED, updatedAt)
            .apply()
    }
}
