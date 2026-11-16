package com.nabiul.namaztime.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nabiul.namaztime.data.auth.AdminAuthManager
import com.nabiul.namaztime.data.config.CalendarConfigManager
import com.nabiul.namaztime.data.model.AlarmMode
import com.nabiul.namaztime.data.model.DayPrayerSchedule
import com.nabiul.namaztime.data.repository.PrayerRepository
import com.nabiul.namaztime.util.BengaliFormatter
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
    private val adminAuthManager = AdminAuthManager(application)

    init {
        startLiveTicker()
        syncCalendarConfigFromCloud()
    }

    private fun syncCalendarConfigFromCloud() {
        viewModelScope.launch {
            try {
                val projectId = adminAuthManager.getFirebaseProjectId()
                calendarConfigManager.syncFromCloud(projectId)
            } catch (e: Exception) {
                // Silently fallback to cached local config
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
