package com.nabiul.namaztime.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nabiul.namaztime.data.model.AlarmMode
import com.nabiul.namaztime.data.model.DayPrayerSchedule
import com.nabiul.namaztime.data.repository.PrayerRepository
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
    private val clockFormat = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH)

    private val _scheduleState = MutableStateFlow<DayPrayerSchedule?>(null)
    val scheduleState: StateFlow<DayPrayerSchedule?> = _scheduleState.asStateFlow()

    private val _liveClockTime = MutableStateFlow(clockFormat.format(Date()))
    val liveClockTime: StateFlow<String> = _liveClockTime.asStateFlow()

    // Alarm toggles map: prayerId -> AlarmMode
    private val _alarmModes = MutableStateFlow<Map<String, AlarmMode>>(emptyMap())
    val alarmModes: StateFlow<Map<String, AlarmMode>> = _alarmModes.asStateFlow()

    init {
        startLiveTicker()
    }

    private fun startLiveTicker() {
        viewModelScope.launch {
            while (isActive) {
                val now = Date()
                _liveClockTime.value = clockFormat.format(now)
                val schedule = repository.getDaySchedule(now)

                // Overlay user customized alarm modes if any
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

    fun updateGpsLocation(lat: Double, lng: Double, name: String) {
        repository.currentLatitude = lat
        repository.currentLongitude = lng
        repository.locationName = name
        repository.locationStatus = "(GPS Fixed)"
        repository.useGpsCalculation = true
    }

    fun resetToDefaultTable() {
        repository.locationName = "Majlishpur, Shasan"
        repository.locationStatus = "(Offline Accurate Table)"
        repository.useGpsCalculation = false
    }
}
