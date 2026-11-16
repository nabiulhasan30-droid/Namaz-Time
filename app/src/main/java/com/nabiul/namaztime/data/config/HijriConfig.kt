package com.nabiul.namaztime.data.config

data class HijriConfig(
    val adjustmentDays: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis(),
    val updatedBy: String = "নবীউল হাসান",
    val dateFormattedBn: String = ""
)
