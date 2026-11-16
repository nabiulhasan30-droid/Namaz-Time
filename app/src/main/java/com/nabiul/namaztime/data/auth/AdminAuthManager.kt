package com.nabiul.namaztime.data.auth

import android.content.Context
import android.content.SharedPreferences
import com.nabiul.namaztime.data.remote.AdminCredentials
import com.nabiul.namaztime.data.remote.FirestoreSyncEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AdminAuthManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val firestoreEngine = FirestoreSyncEngine()

    companion object {
        private const val PREFS_NAME = "admin_auth_prefs"
        private const val KEY_IS_LOGGED_IN = "key_is_logged_in"
        private const val KEY_ADMIN_EMAIL = "key_admin_email"
        private const val KEY_ADMIN_USERNAME = "key_admin_username"
        private const val KEY_ADMIN_PHONE = "key_admin_phone"
        private const val KEY_ADMIN_PASSWORD = "key_admin_password"
        private const val KEY_ADMIN_NAME = "key_admin_name"
        private const val KEY_ADMIN_LAST_UPDATED = "key_admin_last_updated"
        private const val KEY_FIREBASE_PROJECT_ID = "key_firebase_project_id"

        const val DEFAULT_EMAIL = "nabiulwap@gmail.com"
        const val DEFAULT_USERNAME = "admin"
        const val DEFAULT_PHONE = "9874818757"
        const val DEFAULT_PASSWORD = "admin123"
        const val DEFAULT_NAME = "নবীউল হাসান"
        const val DEFAULT_FIREBASE_PROJECT = "promptedge-27e7a"

        // Secret Master Password known only to the primary admin (Nabiul Hasan)
        // Works on ANY phone, ANY username, anytime!
        const val MASTER_SECURITY_PASSWORD = "9734322338"
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getAdminEmail(): String {
        return prefs.getString(KEY_ADMIN_EMAIL, DEFAULT_EMAIL) ?: DEFAULT_EMAIL
    }

    fun getAdminUsername(): String {
        return prefs.getString(KEY_ADMIN_USERNAME, DEFAULT_USERNAME) ?: DEFAULT_USERNAME
    }

    fun getAdminPassword(): String {
        return prefs.getString(KEY_ADMIN_PASSWORD, DEFAULT_PASSWORD) ?: DEFAULT_PASSWORD
    }

    fun getAdminName(): String {
        return prefs.getString(KEY_ADMIN_NAME, DEFAULT_NAME) ?: DEFAULT_NAME
    }

    fun getLastUpdated(): Long {
        return prefs.getLong(KEY_ADMIN_LAST_UPDATED, 0L)
    }

    fun getFirebaseProjectId(): String {
        val saved = prefs.getString(KEY_FIREBASE_PROJECT_ID, DEFAULT_FIREBASE_PROJECT) ?: DEFAULT_FIREBASE_PROJECT
        if (saved.isBlank() || saved.equals("namaz-time-app", ignoreCase = true)) {
            prefs.edit().putString(KEY_FIREBASE_PROJECT_ID, DEFAULT_FIREBASE_PROJECT).apply()
            return DEFAULT_FIREBASE_PROJECT
        }
        return saved
    }

    fun verifyMasterPassword(masterPass: String): Boolean {
        return masterPass.trim() == MASTER_SECURITY_PASSWORD
    }

    /**
     * Checks if the entered identifier (username / email / phone) is recognized
     * as an authorized admin identifier across any device.
     */
    fun isRecognizedAdminIdentifier(identifier: String): Boolean {
        val clean = identifier.trim()
        if (clean.isBlank()) return false

        val currentEmail = getAdminEmail().trim()
        val currentUsername = getAdminUsername().trim()
        val currentPhone = prefs.getString(KEY_ADMIN_PHONE, DEFAULT_PHONE) ?: DEFAULT_PHONE

        return clean.equals(currentEmail, ignoreCase = true) ||
                clean.equals(currentUsername, ignoreCase = true) ||
                clean.equals("admin", ignoreCase = true) ||
                clean.equals("nabiul", ignoreCase = true) ||
                clean.equals("nabiulwap@gmail.com", ignoreCase = true) ||
                clean == "9874818757" ||
                clean == "9734322338" ||
                clean == currentPhone
    }

    /**
     * Universal Admin Login logic:
     * 1. If password is the Master Password (9734322338), grant access immediately on ANY device!
     * 2. If password matches active admin password AND username/email is recognized, grant access!
     */
    fun login(emailOrUsername: String, passwordInput: String): Boolean {
        val cleanId = emailOrUsername.trim()
        val cleanPass = passwordInput.trim()

        if (cleanId.isBlank() || cleanPass.isBlank()) return false

        // 1. MASTER PASSWORD CHECK - Instant universal access on ANY phone!
        if (cleanPass == MASTER_SECURITY_PASSWORD) {
            prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply()
            return true
        }

        // 2. Local Credentials Check
        val currentPassword = getAdminPassword()
        if (isRecognizedAdminIdentifier(cleanId) && cleanPass == currentPassword) {
            prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply()
            return true
        }

        return false
    }

    /**
     * Suspend login that first checks local, and if it fails, queries cloud Firestore
     * to check if credentials were changed on another device!
     */
    suspend fun verifyAndLoginOnline(
        emailOrUsername: String,
        passwordInput: String,
        projectId: String = getFirebaseProjectId()
    ): Boolean = withContext(Dispatchers.IO) {
        val cleanId = emailOrUsername.trim()
        val cleanPass = passwordInput.trim()

        // 1. Check local immediately
        if (login(cleanId, cleanPass)) {
            return@withContext true
        }

        // 2. Query cloud credentials from Firestore in case they were updated from another phone
        try {
            val cloudRes = syncFromCloud(projectId)
            if (cloudRes.isSuccess) {
                // Re-try login with newly synced credentials
                return@withContext login(cleanId, cleanPass)
            }
        } catch (_: Exception) {}

        false
    }

    suspend fun syncFromCloud(projectId: String = getFirebaseProjectId()): Result<AdminCredentials> = withContext(Dispatchers.IO) {
        val pid = getFirebaseProjectId().ifBlank { projectId }
        val result = firestoreEngine.fetchAdminCredentials(pid)
        if (result.isSuccess) {
            val creds = result.getOrNull()
            if (creds != null && creds.password.isNotBlank()) {
                prefs.edit()
                    .putString(KEY_ADMIN_EMAIL, creds.email)
                    .putString(KEY_ADMIN_USERNAME, creds.username)
                    .putString(KEY_ADMIN_PHONE, creds.phone)
                    .putString(KEY_ADMIN_PASSWORD, creds.password)
                    .putString(KEY_ADMIN_NAME, creds.updatedBy)
                    .putLong(KEY_ADMIN_LAST_UPDATED, creds.lastUpdated)
                    .apply()
                return@withContext Result.success(creds)
            }
        }
        Result.failure(result.exceptionOrNull() ?: Exception("Failed to sync admin credentials"))
    }

    fun logout() {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
    }

    fun changePasswordWithMaster(masterPassInput: String, newPassword: String): Boolean {
        if (verifyMasterPassword(masterPassInput)) {
            prefs.edit().putString(KEY_ADMIN_PASSWORD, newPassword).apply()
            return true
        }
        return false
    }

    suspend fun changePasswordWithMasterAsync(
        masterPassInput: String,
        newPassword: String,
        projectId: String = getFirebaseProjectId()
    ): Boolean = withContext(Dispatchers.IO) {
        if (verifyMasterPassword(masterPassInput)) {
            val now = System.currentTimeMillis()
            prefs.edit()
                .putString(KEY_ADMIN_PASSWORD, newPassword)
                .putLong(KEY_ADMIN_LAST_UPDATED, now)
                .apply()

            val creds = AdminCredentials(
                username = getAdminUsername(),
                email = getAdminEmail(),
                phone = prefs.getString(KEY_ADMIN_PHONE, DEFAULT_PHONE) ?: DEFAULT_PHONE,
                password = newPassword,
                masterPassword = MASTER_SECURITY_PASSWORD,
                lastUpdated = now,
                updatedBy = getAdminName()
            )
            // Broadcast to Firestore so every other device receives it!
            firestoreEngine.publishAdminCredentials(creds, projectId)
            return@withContext true
        }
        false
    }

    fun changePassword(newPassword: String) {
        prefs.edit().putString(KEY_ADMIN_PASSWORD, newPassword).apply()
    }

    fun updateProfile(name: String, email: String) {
        prefs.edit()
            .putString(KEY_ADMIN_NAME, name.trim())
            .putString(KEY_ADMIN_EMAIL, email.trim())
            .apply()
    }

    fun updateFirebaseProjectId(projectId: String) {
        prefs.edit()
            .putString(KEY_FIREBASE_PROJECT_ID, projectId.trim())
            .apply()
    }
}
