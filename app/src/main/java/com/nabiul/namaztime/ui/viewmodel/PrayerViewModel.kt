package com.nabiul.namaztime.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nabiul.namaztime.data.auth.AdminAuthManager
import com.nabiul.namaztime.data.config.CalendarConfigManager
import com.nabiul.namaztime.data.model.AlarmMode
import com.nabiul.namaztime.data.model.DayPrayerSchedule
import com.nabiul.namaztime.data.remote.FirestoreSyncEngine
import com.nabiul.namaztime.data.repository.DailyLearningRepository
import com.nabiul.namaztime.data.repository.PrayerRepository
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.util.BengaliFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PrayerRepository(application)
    private val clockFormat = SimpleDateFormat("hh:mm:ss a", Locale.ENGLISH)

    private val _scheduleState = MutableStateFlow<DayPrayerSchedule?>(null)
    val scheduleState: StateFlow<DayPrayerSchedule?> = _scheduleState.asStateFlow()

    private val _liveClockTimeBn = MutableStateFlow(BengaliFormatter.toBn(clockFormat.format(Date())))
    val liveClockTimeBn: StateFlow<String> = _liveClockTimeBn.asStateFlow()

    private val _alarmModes = MutableStateFlow<Map<String, AlarmMode>>(emptyMap())
    val alarmModes: StateFlow<Map<String, AlarmMode>> = _alarmModes.asStateFlow()

    private val calendarConfigManager = CalendarConfigManager.getInstance(application)
    private val dailyLearningRepository = DailyLearningRepository.getInstance(application)
    private val adminAuthManager = AdminAuthManager(application)
    private val firestoreEngine = FirestoreSyncEngine()
    private var lastSyncedTimetableTime = 0L

    init {
        startLiveTicker()
        startRealtimeCloudSync()
        startDevicePresenceHeartbeat()
    }

    /**
     * Continuous 1-second background sync loop:
     * Listens to Firestore sync_state heartbeat every 1 second.
     * When any other phone adjusts the date or publishes/edits a post,
     * this phone automatically updates its local state and UI within 1 second.
     */
    private fun startRealtimeCloudSync() {
        viewModelScope.launch(Dispatchers.IO) {
            var lastSyncedCalendarTime = calendarConfigManager.getLastUpdated()
            var lastSyncedPostsTime = dailyLearningRepository.getLastSyncedPostsTimestamp()
            var lastSyncedAdminTime = adminAuthManager.getLastUpdated()
            var lastSyncedThemeTime = ThemeManager.getLastUpdated(getApplication())

            // Initial immediate cloud synchronization on launch
            try {
                val projectId = adminAuthManager.getFirebaseProjectId()
                calendarConfigManager.syncFromCloud(projectId)
                dailyLearningRepository.syncFromCloud(projectId)
                adminAuthManager.syncFromCloud(projectId)
            } catch (_: Exception) {}

            while (isActive) {
                try {
                    val projectId = adminAuthManager.getFirebaseProjectId()
                    val result = firestoreEngine.fetchSyncState(projectId)
                    if (result.isSuccess) {
                        val state = result.getOrNull()
                        if (state != null) {
                            // 1. Instant Hijri Date Adjustment (within 1 second)
                            if (state.calendarLastUpdated > lastSyncedCalendarTime ||
                                state.calendarAdjustment != calendarConfigManager.getHijriAdjustment()) {
                                lastSyncedCalendarTime = state.calendarLastUpdated
                                calendarConfigManager.applyCloudAdjustment(
                                    adjustmentDays = state.calendarAdjustment,
                                    lastUpdated = state.calendarLastUpdated
                                )
                            }

                            // 2. Instant Daily Learning Posts Sync (within 1 second)
                            if (state.postsLastUpdated > lastSyncedPostsTime) {
                                lastSyncedPostsTime = state.postsLastUpdated
                                dailyLearningRepository.syncFromCloud(projectId)
                            }

                            // 3. Instant Universal Admin Auth Sync (within 1 second)
                            if (state.adminLastUpdated > lastSyncedAdminTime) {
                                lastSyncedAdminTime = state.adminLastUpdated
                                adminAuthManager.syncFromCloud(projectId)
                            }

                            // 4. Instant Global Theme Sync (within 1 second)
                            if (state.themeLastUpdated > lastSyncedThemeTime ||
                                (state.themeLastUpdated > 0L && state.activeThemeId != ThemeManager.currentTheme.id)) {
                                lastSyncedThemeTime = state.themeLastUpdated
                                val appCtx = getApplication<Application>()
                                withContext(Dispatchers.Main) {
                                    ThemeManager.applyCloudTheme(appCtx, state.activeThemeId, state.themeLastUpdated)
                                }
                            }

                            // 5. Instant Global Timetable Override Sync (within 1 second)
                            if (state.timetableLastUpdated > lastSyncedTimetableTime) {
                                lastSyncedTimetableTime = state.timetableLastUpdated
                                val ttRes = FirestoreSyncEngine.fetchTimetableOverride(projectId)
                                val json = ttRes.getOrNull()?.first.orEmpty()
                                if (json.isNotBlank()) {
                                    com.nabiul.namaztime.data.local.PrayerTimetableOverrideManager
                                        .getInstance(getApplication())
                                        .applyCloudOverride(json)
                                }
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Ignore transient network dips and continue real-time heartbeat
                }
                delay(1000) // 1-second interval
            }
        }
    }

    private fun startDevicePresenceHeartbeat() {
        viewModelScope.launch(Dispatchers.IO) {
            val appCtx = getApplication<Application>()
            val prefs = appCtx.getSharedPreferences("app_presence_prefs", android.content.Context.MODE_PRIVATE)
            var deviceId = prefs.getString("anonymous_device_id", null)
            if (deviceId.isNullOrBlank()) {
                deviceId = java.util.UUID.randomUUID().toString()
                prefs.edit().putString("anonymous_device_id", deviceId).apply()
            }
            val versionName = try {
                appCtx.packageManager.getPackageInfo(appCtx.packageName, 0).versionName ?: "v73"
            } catch (_: Exception) {
                "v73"
            }

            while (isActive) {
                try {
                    val projectId = adminAuthManager.getFirebaseProjectId()
                    firestoreEngine.reportDevicePresence(deviceId, versionName, projectId)
                } catch (_: Exception) {
                }
                delay(45_000L) // Heartbeat every 45 seconds
            }
        }
    }

    private fun startLiveTicker() {
        viewModelScope.launch {
            while (isActive) {
                val now = Date()
                val rawClock = clockFormat.format(now)
                _liveClockTimeBn.value = BengaliFormatter.toBn(rawClock)
                val schedule = repository.getDaySchedule(now)

                val customizedPrayers = schedule.prayers.map { prayer ->
                    val customMode = _alarmModes.value[prayer.id]
                    if (customMode != null) prayer.copy(alarmMode = customMode) else prayer
                }

                _scheduleState.value = schedule.copy(prayers = customizedPrayers)
                delay(1000)
            }
        }
    }

    fun toggleAlarmMode(prayerId: String) {
        val currentModes = _alarmModes.value.toMutableMap()
        val current = currentModes[prayerId] ?: AlarmMode.AZAN
        val nextMode = when (current) {
            AlarmMode.AZAN -> AlarmMode.BEEP
            AlarmMode.BEEP -> AlarmMode.MUTE
            AlarmMode.MUTE -> AlarmMode.AZAN
        }
        currentModes[prayerId] = nextMode
        _alarmModes.value = currentModes
    }
}
