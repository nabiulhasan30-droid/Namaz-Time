package com.nabiul.namaztime.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nabiul.namaztime.data.auth.AdminAuthManager
import com.nabiul.namaztime.data.config.CalendarConfigManager
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.remote.FirestoreSyncEngine
import com.nabiul.namaztime.data.remote.UserAnalyticsReport
import com.nabiul.namaztime.data.repository.DailyLearningRepository
import com.nabiul.namaztime.ui.theme.IslamicTheme
import com.nabiul.namaztime.ui.theme.ThemeManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DailyLearningViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DailyLearningRepository.getInstance(application)
    private val authManager = AdminAuthManager(application)
    private val calendarConfigManager = CalendarConfigManager.getInstance(application)
    private val firestoreEngine = FirestoreSyncEngine()

    val posts = repository.postsState
    val favoriteIds = repository.favoriteIds
    val isSyncing = repository.isSyncing
    val calendarConfig = calendarConfigManager.configState

    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isFavoritesOnly = MutableStateFlow(false)
    val isFavoritesOnly: StateFlow<Boolean> = _isFavoritesOnly.asStateFlow()

    private val _isAdminLoggedIn = MutableStateFlow(authManager.isLoggedIn())
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    // Filtered posts based on category, search query and favorites toggle
    val filteredPosts: StateFlow<List<DailyTeachingPost>> = combine(
        posts,
        selectedCategory,
        searchQuery,
        isFavoritesOnly,
        favoriteIds
    ) { postList, category, query, favOnly, favSet ->
        postList.filter { post ->
            val matchesCategory = category == "all" || post.categoryId.equals(category, ignoreCase = true)
            val matchesFav = !favOnly || favSet.contains(post.id)
            val matchesQuery = query.isBlank() ||
                    post.title.contains(query, ignoreCase = true) ||
                    post.bengaliText.contains(query, ignoreCase = true) ||
                    post.explanation.contains(query, ignoreCase = true) ||
                    post.arabicText.contains(query, ignoreCase = true) ||
                    post.reference.contains(query, ignoreCase = true)

            matchesCategory && matchesFav && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Featured Post for today (first featured or latest)
    val featuredPost: StateFlow<DailyTeachingPost?> = posts.map { list ->
        list.firstOrNull { it.isFeatured } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectCategory(categoryId: String) {
        _selectedCategory.value = categoryId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavoritesOnly() {
        _isFavoritesOnly.value = !_isFavoritesOnly.value
    }

    fun toggleFavorite(postId: String) {
        repository.toggleFavorite(postId)
    }

    // Admin Auth Actions
    fun loginAdmin(email: String, pass: String): Boolean {
        val success = authManager.login(email, pass)
        _isAdminLoggedIn.value = success
        return success
    }

    suspend fun loginAdminSuspend(email: String, pass: String): Boolean {
        val projectId = authManager.getFirebaseProjectId()
        val success = authManager.verifyAndLoginOnline(email, pass, projectId)
        _isAdminLoggedIn.value = success
        return success
    }

    fun syncAdminCredentials(onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val projectId = authManager.getFirebaseProjectId()
            val result = authManager.syncFromCloud(projectId)
            onComplete(result.isSuccess)
        }
    }

    fun logoutAdmin() {
        authManager.logout()
        _isAdminLoggedIn.value = false
    }

    fun changeAdminPassword(newPass: String) {
        authManager.changePassword(newPass)
    }

    suspend fun changeAdminPasswordWithMaster(masterPass: String, newPass: String): Boolean {
        val projectId = authManager.getFirebaseProjectId()
        return authManager.changePasswordWithMasterAsync(masterPass, newPass, projectId)
    }

    fun updateFirebaseProjectId(projectId: String) {
        authManager.updateFirebaseProjectId(projectId)
    }

    fun getFirebaseProjectId(): String {
        return authManager.getFirebaseProjectId()
    }

    fun getAdminEmail(): String {
        return authManager.getAdminEmail()
    }

    fun getAdminName(): String {
        return authManager.getAdminName()
    }

    fun savePost(
        post: DailyTeachingPost,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val projectId = authManager.getFirebaseProjectId()
            val result = repository.saveOrUpdatePost(post, projectId)
            onComplete(result.isSuccess)
        }
    }

    fun deletePost(
        postId: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val projectId = authManager.getFirebaseProjectId()
            val result = repository.deletePost(postId, projectId)
            onComplete(result.isSuccess)
        }
    }

    fun updateHijriAdjustment(
        adjustmentDays: Int,
        dateFormattedBn: String = "",
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val projectId = authManager.getFirebaseProjectId()
            val result = calendarConfigManager.updateHijriAdjustment(
                adjustmentDays = adjustmentDays,
                updatedBy = authManager.getAdminName(),
                dateFormattedBn = dateFormattedBn,
                projectId = projectId
            )
            onComplete(result.isSuccess)
        }
    }

    fun syncCalendarConfig(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val projectId = authManager.getFirebaseProjectId()
            val result = calendarConfigManager.syncFromCloud(projectId)
            if (result.isSuccess) {
                onResult(true, "হিজরি ক্যালেন্ডার কনফিগ সিঙ্ক সম্পন্ন!")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "সিঙ্ক ব্যর্থ হয়েছে")
            }
        }
    }

    fun syncWithCloud(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val projectId = authManager.getFirebaseProjectId()
            val result = repository.syncFromCloud(projectId)
            if (result.isSuccess) {
                val count = result.getOrNull() ?: 0
                onResult(true, "ক্লাউড থেকে $count টি পোস্ট সিঙ্ক হয়েছে")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "সিঙ্ক ব্যর্থ হয়েছে")
            }
        }
    }

    fun updateGlobalTheme(theme: IslamicTheme, onResult: (Boolean) -> Unit = {}) {
        val nowMs = System.currentTimeMillis()
        ThemeManager.setTheme(getApplication(), theme, nowMs)
        viewModelScope.launch {
            val projectId = authManager.getFirebaseProjectId()
            val result = firestoreEngine.updateSyncStateThemeOnly(
                themeId = theme.id,
                lastUpdated = nowMs,
                projectId = projectId
            )
            onResult(result.isSuccess)
        }
    }

    fun fetchUserAnalytics(onResult: (Result<UserAnalyticsReport>) -> Unit) {
        viewModelScope.launch {
            val projectId = authManager.getFirebaseProjectId()
            val result = firestoreEngine.fetchUserAnalytics(projectId)
            onResult(result)
        }
    }
}
