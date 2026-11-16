package com.nabiul.namaztime.data.model

enum class TeachingCategory(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val badgeColorHex: Long
) {
    ALL("all", "সকল শিক্ষা", "All Teachings", 0xFF6366F1),
    HADITH("hadith", "হাদিস শরীফ", "Hadith Shareef", 0xFF10B981),
    QURAN("quran", "কুরআন ও তাফসির", "Quran & Tafseer", 0xFF06B6D4),
    NAMAZ("namaz", "নামাজ ও ইবাদত", "Prayer & Worship", 0xFFF59E0B),
    MASALA("masala", "মাসআলা-মাসায়েল", "Islamic Rulings", 0xFFEC4899),
    DUA("dua", "দু'আ ও মোনাজাত", "Dua & Zikr", 0xFF8B5CF6),
    CHARACTER("character", "চরিত্র ও শিষ্টাচার", "Akhlaq & Manners", 0xFF3B82F6),
    GENERAL("general", "সাধারণ শিক্ষা", "General Knowledge", 0xFF14B8A6);

    companion object {
        fun fromId(id: String): TeachingCategory {
            return entries.firstOrNull { 
                it.id.equals(id, ignoreCase = true) || 
                it.titleBn.equals(id, ignoreCase = true) ||
                it.titleEn.equals(id, ignoreCase = true)
            } ?: GENERAL
        }
    }
}
