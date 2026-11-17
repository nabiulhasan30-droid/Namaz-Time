package com.nabiul.namaztime.data.model

data class DailyTeachingPost(
    val id: String = "",
    val title: String = "",
    val categoryId: String = "general",
    val arabicText: String = "",
    val bengaliText: String = "",
    val explanation: String = "",
    val reference: String = "",
    val authorName: String = "Admin",
    val authorRole: String = "Admin",
    val timestamp: Long = System.currentTimeMillis(),
    val dateBn: String = "",
    val isFeatured: Boolean = false,
    val isPublished: Boolean = true,
    val backgroundStyle: String = "none"
)
