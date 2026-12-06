package com.nabiul.namaztime.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.InputStreamReader
import java.util.Locale

data class PrayerSlotMeta(
    val index: Int,
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val periodBn: String,
    val isProhibited: Boolean = false
)

data class BulkEditSample(
    val month: Int,
    val day: Int,
    val prayerIndex: Int,
    val beforeTime: String,
    val afterTime: String
)

data class BulkEditPreview(
    val affectedDaysCount: Int,
    val samples: List<BulkEditSample>
)

/**
 * Manages the 365/366-day perpetual prayer timetable (database.json) with local override
 * persistence, single-day edits, bulk/batch minute shifts, undo history, and reset-to-default.
 */
class PrayerTimetableOverrideManager private constructor(private val context: Context) {

    private val lock = Any()
    private val gson: Gson = GsonBuilder().create()
    private val overrideFile: File = File(context.filesDir, OVERRIDE_FILE_NAME)

    private var defaultRoot: JsonObject = loadAssetDatabase()
    private var currentRoot: JsonObject = loadInitialCurrentDatabase()
    private val undoStack = ArrayDeque<String>()

    private val _version = MutableStateFlow(System.currentTimeMillis())
    val version: StateFlow<Long> = _version.asStateFlow()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    companion object {
        private const val ASSET_FILE_NAME = "database.json"
        private const val OVERRIDE_FILE_NAME = "prayer_timetable_override.json"
        private const val MAX_UNDO_HISTORY = 25

        val PRAYER_SLOTS = listOf(
            PrayerSlotMeta(0, "fajr_start", "ফযর আরম্ভ", "Fajr Start", "ভোর"),
            PrayerSlotMeta(1, "fajr_end", "ফযর শেষ", "Fajr End", "সকাল"),
            PrayerSlotMeta(2, "ishraq_start", "ইশরাক আরম্ভ", "Ishraq Start", "সকাল"),
            PrayerSlotMeta(3, "chasht_start", "চাশত আরম্ভ", "Chasht Start", "বেলা"),
            PrayerSlotMeta(4, "zawal_start", "জোয়াল আরম্ভ", "Zawal (Makruh)", "বেলা", isProhibited = true),
            PrayerSlotMeta(5, "zuhr_start", "জোহর আরম্ভ", "Zuhr Start", "দুপুর"),
            PrayerSlotMeta(6, "asr_start", "আসর আরম্ভ", "Asr Start", "বিকাল"),
            PrayerSlotMeta(7, "asr_end", "আসর শেষ", "Asr End", "বিকাল"),
            PrayerSlotMeta(8, "maghrib_start", "মাগরিব আরম্ভ", "Maghrib Start", "সন্ধ্যা"),
            PrayerSlotMeta(9, "isha_start", "ঈশা আরম্ভ", "Isha Start", "সন্ধ্যা"),
            PrayerSlotMeta(10, "tahajjud_start", "তাহাজ্জুদ আরম্ভ", "Tahajjud Start", "রাত")
        )

        @Volatile
        private var instance: PrayerTimetableOverrideManager? = null

        fun getInstance(context: Context): PrayerTimetableOverrideManager {
            return instance ?: synchronized(this) {
                instance ?: PrayerTimetableOverrideManager(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }

    private fun loadAssetDatabase(): JsonObject {
        return try {
            context.assets.open(ASSET_FILE_NAME).use { inputStream ->
                InputStreamReader(inputStream, Charsets.UTF_8).use { reader ->
                    JsonParser.parseReader(reader).asJsonObject
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            JsonObject()
        }
    }

    private fun loadInitialCurrentDatabase(): JsonObject {
        if (overrideFile.exists()) {
            try {
                val text = overrideFile.readText(Charsets.UTF_8)
                val parsed = JsonParser.parseString(text).asJsonObject
                if (parsed.has("months")) {
                    return parsed
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return deepCopy(defaultRoot)
    }

    private fun deepCopy(obj: JsonObject): JsonObject {
        return JsonParser.parseString(gson.toJson(obj)).asJsonObject
    }

    fun getRootJson(): JsonObject {
        synchronized(lock) {
            return currentRoot
        }
    }

    fun getMonthNameBn(month: Int): String {
        synchronized(lock) {
            val monthObj = currentRoot.getAsJsonObject("months")
                ?.getAsJsonObject(month.toString())
            return monthObj?.get("name")?.asString ?: ""
        }
    }

    fun getDaysInMonth(month: Int): List<Int> {
        synchronized(lock) {
            val daysObj = currentRoot.getAsJsonObject("months")
                ?.getAsJsonObject(month.toString())
                ?.getAsJsonObject("days") ?: return emptyList()
            return daysObj.keySet().mapNotNull { it.toIntOrNull() }.sorted()
        }
    }

    fun getDayTimes(month: Int, day: Int): List<String> {
        synchronized(lock) {
            return getDayArray(currentRoot, month, day)?.map { it.asString } ?: emptyList()
        }
    }

    fun getDefaultDayTimes(month: Int, day: Int): List<String> {
        synchronized(lock) {
            return getDayArray(defaultRoot, month, day)?.map { it.asString } ?: emptyList()
        }
    }

    fun isDayModified(month: Int, day: Int): Boolean {
        synchronized(lock) {
            val current = getDayArray(currentRoot, month, day) ?: return false
            val def = getDayArray(defaultRoot, month, day) ?: return false
            if (current.size() != def.size()) return true
            for (i in 0 until current.size()) {
                if (current.get(i).asString != def.get(i).asString) return true
            }
            return false
        }
    }

    fun getModifiedDaysCount(): Int {
        synchronized(lock) {
            var count = 0
            val monthsObj = currentRoot.getAsJsonObject("months") ?: return 0
            for (mKey in monthsObj.keySet()) {
                val month = mKey.toIntOrNull() ?: continue
                val daysObj = monthsObj.getAsJsonObject(mKey)?.getAsJsonObject("days") ?: continue
                for (dKey in daysObj.keySet()) {
                    val day = dKey.toIntOrNull() ?: continue
                    if (isDayModified(month, day)) count++
                }
            }
            return count
        }
    }

    fun hasAnyOverride(): Boolean = getModifiedDaysCount() > 0

    fun updateEntryTime(month: Int, day: Int, prayerIndex: Int, newRawTime: String): Boolean {
        if (prayerIndex !in 0..10) return false
        val normalized = normalizeRawTime(newRawTime) ?: return false
        synchronized(lock) {
            val arr = getDayArray(currentRoot, month, day) ?: return false
            if (arr.size() <= prayerIndex) return false
            if (arr.get(prayerIndex).asString == normalized) return true

            pushUndoSnapshotLocked()
            arr.set(prayerIndex, com.google.gson.JsonPrimitive(normalized))
            persistAndNotifyLocked()
            return true
        }
    }

    fun shiftEntryTime(month: Int, day: Int, prayerIndex: Int, deltaMinutes: Int): Boolean {
        if (prayerIndex !in 0..10 || deltaMinutes == 0) return false
        synchronized(lock) {
            val arr = getDayArray(currentRoot, month, day) ?: return false
            if (arr.size() <= prayerIndex) return false
            val currentStr = arr.get(prayerIndex).asString
            val shifted = shiftRawTime(currentStr, prayerIndex, deltaMinutes) ?: return false
            if (shifted == currentStr) return true

            pushUndoSnapshotLocked()
            arr.set(prayerIndex, com.google.gson.JsonPrimitive(shifted))
            persistAndNotifyLocked()
            return true
        }
    }

    fun previewBulkShift(
        targetDays: List<Pair<Int, Int>>,
        prayerIndices: Set<Int>,
        deltaMinutes: Int
    ): BulkEditPreview {
        synchronized(lock) {
            val validIndices = prayerIndices.filter { it in 0..10 }.sorted()
            if (targetDays.isEmpty() || validIndices.isEmpty()) {
                return BulkEditPreview(0, emptyList())
            }
            val samples = mutableListOf<BulkEditSample>()
            val firstDay = targetDays.first()
            val lastDay = targetDays.last()
            val sampleDays = if (firstDay == lastDay) listOf(firstDay) else listOf(firstDay, lastDay)
            val firstPrayerIdx = validIndices.first()

            for ((m, d) in sampleDays) {
                val arr = getDayArray(currentRoot, m, d) ?: continue
                if (arr.size() > firstPrayerIdx) {
                    val before = arr.get(firstPrayerIdx).asString
                    val after = shiftRawTime(before, firstPrayerIdx, deltaMinutes) ?: before
                    samples.add(BulkEditSample(m, d, firstPrayerIdx, before, after))
                }
            }
            return BulkEditPreview(targetDays.size, samples)
        }
    }

    fun bulkShiftTimes(
        targetDays: List<Pair<Int, Int>>,
        prayerIndices: Set<Int>,
        deltaMinutes: Int
    ): Int {
        if (targetDays.isEmpty() || prayerIndices.isEmpty() || deltaMinutes == 0) return 0
        synchronized(lock) {
            val validIndices = prayerIndices.filter { it in 0..10 }
            if (validIndices.isEmpty()) return 0

            pushUndoSnapshotLocked()
            var updatedCount = 0
            for ((month, day) in targetDays) {
                val arr = getDayArray(currentRoot, month, day) ?: continue
                var dayChanged = false
                for (idx in validIndices) {
                    if (idx < arr.size()) {
                        val before = arr.get(idx).asString
                        val after = shiftRawTime(before, idx, deltaMinutes)
                        if (after != null && after != before) {
                            arr.set(idx, com.google.gson.JsonPrimitive(after))
                            dayChanged = true
                        }
                    }
                }
                if (dayChanged) updatedCount++
            }
            if (updatedCount > 0) {
                persistAndNotifyLocked()
            } else if (undoStack.isNotEmpty()) {
                undoStack.removeLast()
                _canUndo.value = undoStack.isNotEmpty()
            }
            return updatedCount
        }
    }

    fun resetDayToDefault(month: Int, day: Int): Boolean {
        synchronized(lock) {
            val currentArr = getDayArray(currentRoot, month, day) ?: return false
            val defaultArr = getDayArray(defaultRoot, month, day) ?: return false
            if (!isDayModified(month, day)) return false

            pushUndoSnapshotLocked()
            for (i in 0 until minOf(currentArr.size(), defaultArr.size())) {
                currentArr.set(i, com.google.gson.JsonPrimitive(defaultArr.get(i).asString))
            }
            persistAndNotifyLocked()
            return true
        }
    }

    fun resetAllToDefault(): Boolean {
        synchronized(lock) {
            if (!hasAnyOverride() && !overrideFile.exists()) return false
            pushUndoSnapshotLocked()
            currentRoot = deepCopy(defaultRoot)
            if (overrideFile.exists()) {
                overrideFile.delete()
            }
            _version.value = System.currentTimeMillis()
            return true
        }
    }

    fun undo(): Boolean {
        synchronized(lock) {
            if (undoStack.isEmpty()) return false
            val previousJson = undoStack.removeLast()
            currentRoot = JsonParser.parseString(previousJson).asJsonObject
            _canUndo.value = undoStack.isNotEmpty()
            persistAndNotifyLocked()
            return true
        }
    }

    private fun pushUndoSnapshotLocked() {
        val snapshot = gson.toJson(currentRoot)
        if (undoStack.size >= MAX_UNDO_HISTORY) {
            undoStack.removeFirst()
        }
        undoStack.addLast(snapshot)
        _canUndo.value = true
    }

    private fun persistAndNotifyLocked() {
        try {
            if (!hasAnyOverride()) {
                if (overrideFile.exists()) overrideFile.delete()
            } else {
                val tempFile = File(context.filesDir, "$OVERRIDE_FILE_NAME.tmp")
                tempFile.writeText(gson.toJson(currentRoot), Charsets.UTF_8)
                if (!tempFile.renameTo(overrideFile)) {
                    overrideFile.writeText(gson.toJson(currentRoot), Charsets.UTF_8)
                    tempFile.delete()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _version.value = System.currentTimeMillis()
        val jsonPayload = gson.toJson(currentRoot)
        val ts = _version.value
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                com.nabiul.namaztime.data.remote.FirestoreSyncEngine().uploadTimetableOverride(jsonPayload, ts, "promptedge-27e7a")
            } catch (_: Exception) {}
        }
    }

    fun applyCloudOverride(overrideJson: String) {
        if (overrideJson.isBlank()) return
        synchronized(lock) {
            try {
                val parsed = JsonParser.parseString(overrideJson).asJsonObject
                currentRoot = parsed
                overrideFile.writeText(overrideJson, Charsets.UTF_8)
                _version.value = System.currentTimeMillis()
            } catch (_: Exception) {}
        }
    }

    private fun getDayArray(root: JsonObject, month: Int, day: Int): JsonArray? {
        return root.getAsJsonObject("months")
            ?.getAsJsonObject(month.toString())
            ?.getAsJsonObject("days")
            ?.getAsJsonArray(day.toString())
    }

    /**
     * Parses a raw "H-MM" string into (hour12, minute), or null if invalid.
     */
    fun parseRawTimeParts(rawTime: String): Pair<Int, Int>? {
        val parts = rawTime.trim().split("-", ":")
        if (parts.size != 2) return null
        val h = parts[0].trim().toIntOrNull() ?: return null
        val m = parts[1].trim().toIntOrNull() ?: return null
        if (h !in 1..12 || m !in 0..59) return null
        return h to m
    }

    fun formatRawTime(hour12: Int, minute: Int): String {
        val h = if (hour12 in 1..12) hour12 else ((hour12 % 12).let { if (it <= 0) 12 else it })
        val m = minute.coerceIn(0, 59)
        return String.format(Locale.ENGLISH, "%d-%02d", h, m)
    }

    fun formatDisplayTime(rawTime: String): String {
        val parts = parseRawTimeParts(rawTime) ?: return rawTime
        return String.format(Locale.ENGLISH, "%02d:%02d", parts.first, parts.second)
    }

    private fun normalizeRawTime(rawTime: String): String? {
        val parts = parseRawTimeParts(rawTime) ?: return null
        return formatRawTime(parts.first, parts.second)
    }

    /**
     * Shifts a 12-hour "H-MM" time string by deltaMinutes using the exact AM/PM semantics
     * of the given prayerIndex (0..10) so 11:59 <-> 12:01 transitions work accurately.
     */
    private fun shiftRawTime(rawTime: String, prayerIndex: Int, deltaMinutes: Int): String? {
        val (h12, min) = parseRawTimeParts(rawTime) ?: return null
        val hour24 = when (prayerIndex) {
            in 0..4 -> if (h12 == 12) 0 else h12 // AM slots
            5 -> if (h12 in 1..10) h12 + 12 else h12 // Zuhr: 11->11, 12->12, 1..10->13..22
            else -> if (h12 < 12) h12 + 12 else 12 // PM slots (6..10)
        }
        val totalMinutes = ((hour24 * 60 + min + deltaMinutes) % 1440 + 1440) % 1440
        val newHour24 = totalMinutes / 60
        val newMin = totalMinutes % 60
        val newHour12 = if (newHour24 % 12 == 0) 12 else newHour24 % 12
        return formatRawTime(newHour12, newMin)
    }

    fun buildDayListForAllYear(): List<Pair<Int, Int>> {
        synchronized(lock) {
            val result = mutableListOf<Pair<Int, Int>>()
            for (m in 1..12) {
                for (d in getDaysInMonth(m)) {
                    result.add(m to d)
                }
            }
            return result
        }
    }

    fun buildDayListForMonth(month: Int): List<Pair<Int, Int>> {
        return getDaysInMonth(month).map { month to it }
    }

    fun buildDayListForRange(
        startMonth: Int,
        startDay: Int,
        endMonth: Int,
        endDay: Int
    ): List<Pair<Int, Int>> {
        val all = buildDayListForAllYear()
        val startKey = startMonth * 100 + startDay
        val endKey = endMonth * 100 + endDay
        return if (startKey <= endKey) {
            all.filter { (m, d) -> (m * 100 + d) in startKey..endKey }
        } else {
            // Wrap-around year range (e.g., Nov 15 -> Jan 15)
            all.filter { (m, d) ->
                val k = m * 100 + d
                k >= startKey || k <= endKey
            }
        }
    }
}
