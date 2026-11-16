package com.nabiul.namaztime.data.model

import androidx.compose.ui.graphics.Color

enum class TeachingCategory(
    val id: String,
    val titleBn: String,
    val badgeColorHex: Long
) {
    ALL("all", "সকল শিক্ষা", 0xFF6366F1),
    HADITH("hadith", "হাদিস শরীফ", 0xFF10B981),
    QURAN("quran", "কুরআন ও তাফসির", 0xFF06B6D4),
    NAMAZ("namaz", "নামাজ ও ইবাদত", 0xFFF59E0B),
    MASALA("masala", "মাসআলা-মাসায়েল", 0xFFEC4899),
    DUA("dua", "দু'আ ও মোনাজাত", 0xFF8B5CF6),
    CHARACTER("character", "চরিত্র ও শিষ্টাচার", 0xFF3B82F6),
    GENERAL("general", "সাধারণ শিক্ষা", 0xFF14B8A6);

    companion object {
        fun fromId(id: String): TeachingCategory {
            return entries.firstOrNull { 
                it.id.equals(id, ignoreCase = true) || it.titleBn.equals(id, ignoreCase = true) 
            } ?: GENERAL
        }
    }
}
