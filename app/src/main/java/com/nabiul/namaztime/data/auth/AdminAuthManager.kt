package com.nabiul.namaztime.data.auth

import android.content.Context
import android.content.SharedPreferences

class AdminAuthManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "admin_auth_prefs"
        private const val KEY_IS_LOGGED_IN = "key_is_logged_in"
        private const val KEY_ADMIN_EMAIL = "key_admin_email"
        private const val KEY_ADMIN_PASSWORD = "key_admin_password"
        private const val KEY_ADMIN_NAME = "key_admin_name"
        private const val KEY_FIREBASE_PROJECT_ID = "key_firebase_project_id"

        const val DEFAULT_EMAIL = "nabiulwap@gmail.com"
        const val DEFAULT_PASSWORD = "admin123"
        const val DEFAULT_NAME = "নবীউল হাসান"
        const val DEFAULT_FIREBASE_PROJECT = "promptedge-27e7a"

        // Secret Master Password known only to the primary admin
        const val MASTER_SECURITY_PASSWORD = "9734322338"
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getAdminEmail(): String {
        return prefs.getString(KEY_ADMIN_EMAIL, DEFAULT_EMAIL) ?: DEFAULT_EMAIL
    }

    fun getAdminPassword(): String {
        return prefs.getString(KEY_ADMIN_PASSWORD, DEFAULT_PASSWORD) ?: DEFAULT_PASSWORD
    }

    fun getAdminName(): String {
        return prefs.getString(KEY_ADMIN_NAME, DEFAULT_NAME) ?: DEFAULT_NAME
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

    fun login(emailInput: String, passwordInput: String): Boolean {
        val currentEmail = getAdminEmail().trim()
        val currentPassword = getAdminPassword()

        val isEmailMatch = emailInput.trim().equals(currentEmail, ignoreCase = true) ||
                emailInput.trim().equals("admin", ignoreCase = true) ||
                emailInput.trim().equals("nabiul", ignoreCase = true)
        val isPasswordMatch = passwordInput == currentPassword || passwordInput == MASTER_SECURITY_PASSWORD

        if (isEmailMatch && isPasswordMatch) {
            prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply()
            return true
        }
        return false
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
