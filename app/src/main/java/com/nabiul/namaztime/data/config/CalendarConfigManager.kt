package com.nabiul.namaztime.data.config

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.nabiul.namaztime.data.remote.FirestoreSyncEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CalendarConfigManager private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val firestoreEngine = FirestoreSyncEngine()
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _configState = MutableStateFlow(loadLocalConfig())
    val configState: StateFlow<HijriConfig> = _configState.asStateFlow()

    companion object {
        private const val TAG = "CalendarConfigManager"
        private const val PREFS_NAME = "namaz_calendar_config_prefs"
        private const val KEY_HIJRI_ADJUSTMENT = "key_hijri_adjustment"
        private const val KEY_LAST_UPDATED = "key_last_updated"
        private const val KEY_UPDATED_BY = "key_updated_by"
        private const val KEY_DATE_FORMATTED_BN = "key_date_formatted_bn"

        @Volatile
        private var instance: CalendarConfigManager? = null

        fun getInstance(context: Context): CalendarConfigManager {
            return instance ?: synchronized(this) {
                instance ?: CalendarConfigManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private fun loadLocalConfig(): HijriConfig {
        val adjustment = prefs.getInt(KEY_HIJRI_ADJUSTMENT, 0)
        val lastUpdated = prefs.getLong(KEY_LAST_UPDATED, 0L)
        val updatedBy = prefs.getString(KEY_UPDATED_BY, "নবীউল হাসান") ?: "নবীউল হাসান"
        val dateBn = prefs.getString(KEY_DATE_FORMATTED_BN, "") ?: ""
        return HijriConfig(
            adjustmentDays = adjustment,
            lastUpdated = lastUpdated,
            updatedBy = updatedBy,
            dateFormattedBn = dateBn
        )
    }

    fun getHijriAdjustment(): Int {
        return _configState.value.adjustmentDays
    }

    fun getLastUpdated(): Long {
        return _configState.value.lastUpdated
    }

    /**
     * Applies cloud adjustment immediately to local state so UI updates within 1 second.
     */
    fun applyCloudAdjustment(adjustmentDays: Int, lastUpdated: Long = System.currentTimeMillis()) {
        if (_configState.value.adjustmentDays == adjustmentDays && _configState.value.lastUpdated >= lastUpdated) {
            return
        }
        val updatedConfig = _configState.value.copy(
            adjustmentDays = adjustmentDays,
            lastUpdated = lastUpdated
        )
        prefs.edit()
            .putInt(KEY_HIJRI_ADJUSTMENT, adjustmentDays)
            .putLong(KEY_LAST_UPDATED, lastUpdated)
            .apply()

        _configState.value = updatedConfig
    }

    suspend fun updateHijriAdjustment(
        adjustmentDays: Int,
        updatedBy: String = "নবীউল হাসান",
        dateFormattedBn: String = "",
        projectId: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        val newConfig = HijriConfig(
            adjustmentDays = adjustmentDays,
            lastUpdated = System.currentTimeMillis(),
            updatedBy = updatedBy,
            dateFormattedBn = dateFormattedBn
        )

        // Save locally immediately
        prefs.edit()
            .putInt(KEY_HIJRI_ADJUSTMENT, newConfig.adjustmentDays)
            .putLong(KEY_LAST_UPDATED, newConfig.lastUpdated)
            .putString(KEY_UPDATED_BY, newConfig.updatedBy)
            .putString(KEY_DATE_FORMATTED_BN, newConfig.dateFormattedBn)
            .apply()

        _configState.value = newConfig

        // Broadcast to Firebase Firestore in background so all users receive it!
        if (projectId.isNotBlank()) {
            scope.launch {
                try {
                    firestoreEngine.publishCalendarConfig(newConfig, projectId)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to broadcast calendar config to Firestore", e)
                }
            }
        }

        Result.success(true)
    }

    suspend fun syncFromCloud(projectId: String): Result<HijriConfig> = withContext(Dispatchers.IO) {
        if (projectId.isBlank()) {
            return@withContext Result.failure(Exception("Firebase Project ID not set"))
        }

        try {
            val result = firestoreEngine.fetchCalendarConfig(projectId)
            if (result.isSuccess) {
                val cloudConfig = result.getOrNull()
                if (cloudConfig != null) {
                    // Update local if cloud config is valid
                    prefs.edit()
                        .putInt(KEY_HIJRI_ADJUSTMENT, cloudConfig.adjustmentDays)
                        .putLong(KEY_LAST_UPDATED, cloudConfig.lastUpdated)
                        .putString(KEY_UPDATED_BY, cloudConfig.updatedBy)
                        .putString(KEY_DATE_FORMATTED_BN, cloudConfig.dateFormattedBn)
                        .apply()

                    _configState.value = cloudConfig
                    return@withContext Result.success(cloudConfig)
                }
            }
            Result.failure(result.exceptionOrNull() ?: Exception("Config not found in cloud"))
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing calendar config from Firestore", e)
            Result.failure(e)
        }
    }
}
