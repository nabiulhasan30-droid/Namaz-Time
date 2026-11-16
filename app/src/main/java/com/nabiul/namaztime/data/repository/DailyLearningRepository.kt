package com.nabiul.namaztime.data.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.remote.FirestoreSyncEngine
import com.nabiul.namaztime.util.BengaliFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class DailyLearningRepository private constructor(private val context: Context) {

    private val gson = Gson()
    private val firestoreEngine = FirestoreSyncEngine()
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _postsState = MutableStateFlow<List<DailyTeachingPost>>(emptyList())
    val postsState: StateFlow<List<DailyTeachingPost>> = _postsState.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    @Volatile
    private var lastSyncedPostsTimestamp: Long = 0L

    fun getLastSyncedPostsTimestamp(): Long = lastSyncedPostsTimestamp

    fun setLastSyncedPostsTimestamp(ts: Long) {
        lastSyncedPostsTimestamp = ts
    }

    init {
        loadFavorites()
        loadLocalPosts()
    }

    companion object {
        private const val TAG = "DailyLearningRepo"
        private const val POSTS_FILE_NAME = "daily_teachings_v1.json"
        private const val FAVORITES_FILE_NAME = "daily_favorites.json"

        @Volatile
        private var instance: DailyLearningRepository? = null

        fun getInstance(context: Context): DailyLearningRepository {
            return instance ?: synchronized(this) {
                instance ?: DailyLearningRepository(context.applicationContext).also { instance = it }
            }
        }

        fun formatTimestampToBn(timestamp: Long): String {
            val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
            val day = BengaliFormatter.toBn(cal.get(Calendar.DAY_OF_MONTH))
            val monthIndex = cal.get(Calendar.MONTH)
            val month = BengaliFormatter.BN_MONTHS.getOrElse(monthIndex) { "" }
            val year = BengaliFormatter.toBn(cal.get(Calendar.YEAR))
            return "$day $month, $year"
        }
    }

    private fun loadLocalPosts() {
        val file = File(context.filesDir, POSTS_FILE_NAME)
        if (file.exists()) {
            try {
                val json = file.readText()
                val type = object : TypeToken<List<DailyTeachingPost>>() {}.type
                val list: List<DailyTeachingPost> = gson.fromJson(json, type) ?: emptyList()
                if (list.isNotEmpty()) {
                    _postsState.value = list.sortedByDescending { it.timestamp }
                    return
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading local posts, seeding defaults", e)
            }
        }
        // First launch or empty: Seed with beautiful authentic default Islamic teachings
        val defaultList = getDefaultIslamicTeachings()
        _postsState.value = defaultList
        persistPostsLocally(defaultList)
    }

    private fun persistPostsLocally(posts: List<DailyTeachingPost>) {
        try {
            val file = File(context.filesDir, POSTS_FILE_NAME)
            val json = gson.toJson(posts)
            file.writeText(json)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving posts to file", e)
        }
    }

    private fun loadFavorites() {
        val file = File(context.filesDir, FAVORITES_FILE_NAME)
        if (file.exists()) {
            try {
                val json = file.readText()
                val type = object : TypeToken<Set<String>>() {}.type
                val set: Set<String> = gson.fromJson(json, type) ?: emptySet()
                _favoriteIds.value = set
            } catch (e: Exception) {
                Log.e(TAG, "Error loading favorites", e)
            }
        }
    }

    private fun persistFavorites(favs: Set<String>) {
        try {
            val file = File(context.filesDir, FAVORITES_FILE_NAME)
            file.writeText(gson.toJson(favs))
        } catch (e: Exception) {
            Log.e(TAG, "Error saving favorites", e)
        }
    }

    fun toggleFavorite(postId: String) {
        val current = _favoriteIds.value.toMutableSet()
        if (current.contains(postId)) {
            current.remove(postId)
        } else {
            current.add(postId)
        }
        _favoriteIds.value = current
        persistFavorites(current)
    }

    suspend fun saveOrUpdatePost(
        post: DailyTeachingPost,
        projectId: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        val currentList = _postsState.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.id == post.id }

        if (existingIndex >= 0) {
            currentList[existingIndex] = post
        } else {
            currentList.add(0, post)
        }

        val sorted = currentList.sortedByDescending { it.timestamp }
        _postsState.value = sorted
        persistPostsLocally(sorted)

        // Sync with Firebase in background
        if (projectId.isNotBlank()) {
            scope.launch {
                try {
                    firestoreEngine.publishPostToFirestore(post, projectId)
                } catch (e: Exception) {
                    Log.w(TAG, "Background sync to Firestore failed", e)
                }
            }
        }

        Result.success(true)
    }

    suspend fun deletePost(
        postId: String,
        projectId: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        val currentList = _postsState.value.toMutableList()
        currentList.removeAll { it.id == postId }
        _postsState.value = currentList
        persistPostsLocally(currentList)

        // Remove from favorites if present
        if (_favoriteIds.value.contains(postId)) {
            val favs = _favoriteIds.value.toMutableSet()
            favs.remove(postId)
            _favoriteIds.value = favs
            persistFavorites(favs)
        }

        if (projectId.isNotBlank()) {
            scope.launch {
                try {
                    firestoreEngine.deletePostFromFirestore(postId, projectId)
                } catch (e: Exception) {
                    Log.w(TAG, "Background delete from Firestore failed", e)
                }
            }
        }

        Result.success(true)
    }

    suspend fun syncFromCloud(projectId: String): Result<Int> = withContext(Dispatchers.IO) {
        if (projectId.isBlank()) {
            return@withContext Result.failure(Exception("Firebase Project ID নির্ধারিত নয়"))
        }

        _isSyncing.value = true
        try {
            val result = firestoreEngine.fetchPostsFromFirestore(projectId)
            if (result.isSuccess) {
                val cloudPosts = result.getOrNull() ?: emptyList()
                if (cloudPosts.isNotEmpty()) {
                    val sortedList = cloudPosts.sortedByDescending { it.timestamp }
                    _postsState.value = sortedList
                    persistPostsLocally(sortedList)
                    lastSyncedPostsTimestamp = System.currentTimeMillis()
                    Result.success(cloudPosts.size)
                } else {
                    lastSyncedPostsTimestamp = System.currentTimeMillis()
                    Result.success(0)
                }
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("ক্লাউড থেকে ডেটা আনা সম্ভব হয়নি"))
            }
        } finally {
            _isSyncing.value = false
        }
    }

    private fun getDefaultIslamicTeachings(): List<DailyTeachingPost> {
        val now = System.currentTimeMillis()
        val oneDay = 86400000L

        return listOf(
            DailyTeachingPost(
                id = "seed_1",
                title = "তোমাদের মধ্যে সর্বোত্তম ব্যক্তি কে?",
                categoryId = "hadith",
                arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
                bengaliText = "তোমাদের মধ্যে সেই ব্যক্তি সর্বোত্তম, যে কুরআন শিক্ষা করে এবং অপরকে তা শিক্ষা দেয়।",
                explanation = "পবিত্র কুরআন তিলাওয়াত, এর মর্মার্থ উপলব্ধি ও জীবনের প্রতিটি ক্ষেত্রে কুরআনের বিধান বাস্তবায়ন করা প্রতিটি মুমিনের শ্রেষ্ঠ কাজ। কুরআন নিজে শেখা এবং অন্যকে শিক্ষা দেওয়ার মধ্যেই মানব জীবনের শ্রেষ্ঠ মর্যাদা নিহিত।",
                reference = "সহীহ বুখারী, হাদিস নং: ৫০২৭",
                authorName = "নবীউল হাসান",
                authorRole = "অ্যাডমিন",
                timestamp = now,
                dateBn = formatTimestampToBn(now),
                isFeatured = true,
                isPublished = true
            ),
            DailyTeachingPost(
                id = "seed_2",
                title = "পাঁচ ওয়াক্ত নামাজের গুরুত্ব ও হিসাব",
                categoryId = "namaz",
                arabicText = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا",
                bengaliText = "নিশ্চয়ই নামাজ বিশ্বাসীদের ওপর নির্দিষ্ট সময়ে নির্ধারিত ফরজ বিধান।",
                explanation = "কেয়ামতের কঠিন ময়দানে বান্দার আমলের মধ্যে সর্বপ্রথম নামাজের হিসাব নেওয়া হবে। যদি নামাজ সঠিক ও ত্রুটিমুক্ত হয়, তবে বান্দা সফলকাম হবে। তাই জীবনের প্রতিটি পরিস্থিতিতে সঠিক সময়ে জামাআতের সাথে পাঁচ ওয়াক্ত নামাজ আদায় করা ঈমানের মূল স্তম্ভ।",
                reference = "সূরা আন-নিসা, আয়াত: ১০৩ / তিরমিযী: ৪১৩",
                authorName = "নবীউল হাসান",
                authorRole = "অ্যাডমিন",
                timestamp = now - oneDay,
                dateBn = formatTimestampToBn(now - oneDay),
                isFeatured = false,
                isPublished = true
            ),
            DailyTeachingPost(
                id = "seed_3",
                title = "আয়াতুল কুরসির অনন্য মর্যাদা ও ফজিলত",
                categoryId = "quran",
                arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
                bengaliText = "আল্লাহ, তিনি ছাড়া কোনো সত্য উপাস্য নেই; তিনি চিরঞ্জীব, সর্বসত্তার ধারক। তাঁকে তন্দ্রা অথবা নিদ্রা স্পর্শ করতে পারে না।",
                explanation = "রাসূলুল্লাহ (সা.) ইরশাদ করেছেন: যে ব্যক্তি প্রত্যেক ফরজ নামাজের পর আয়াতুল কুরসি পাঠ করবে, তার জান্নাতে প্রবেশের পথে একমাত্র মৃত্যু ব্যতীত আর কোনো বাধা থাকবে না। এটি কুরআনের সর্বশ্রেষ্ঠ আয়াত।",
                reference = "সূরা আল-বাকারা, আয়াত: ২৫৫ / সহীহ নাসায়ী: ৯৯২৮",
                authorName = "নবীউল হাসান",
                authorRole = "অ্যাডমিন",
                timestamp = now - (2 * oneDay),
                dateBn = formatTimestampToBn(now - (2 * oneDay)),
                isFeatured = false,
                isPublished = true
            ),
            DailyTeachingPost(
                id = "seed_4",
                title = "দুনিয়া ও আখিরাতের পরম কল্যাণ লাভের দোয়া",
                categoryId = "dua",
                arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
                bengaliText = "হে আমাদের রব! আমাদেরকে দুনিয়াতেও কল্যাণ দান করুন এবং আখিরাতেও পরম কল্যাণ দান করুন, আর আমাদেরকে জাহান্নামের ভয়াবহ শাস্তি থেকে রক্ষা করুন।",
                explanation = "এই দোয়াটি বিশ্বনবী হযরত মুহাম্মদ (সা.) সবচেয়ে বেশি পাঠ করতেন। এতে একজন মুমিনের ইহকালীন সুস্থতা, শান্তি ও হালাল রিজিক এবং পরকালীন মুক্তি ও জান্নাত লাভের আকুতি একত্রিত হয়েছে।",
                reference = "সূরা আল-বাকারা, আয়াত: ২০১ / সহীহ বুখারী: ৬৩৮৯",
                authorName = "নবীউল হাসান",
                authorRole = "অ্যাডমিন",
                timestamp = now - (3 * oneDay),
                dateBn = formatTimestampToBn(now - (3 * oneDay)),
                isFeatured = false,
                isPublished = true
            ),
            DailyTeachingPost(
                id = "seed_5",
                title = "হাসিমুখে কথা বলাও একটি সদকা",
                categoryId = "character",
                arabicText = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
                bengaliText = "তোমার মুসলিম ভাইয়ের মুখের দিকে তাকিয়ে মুচকি হাসাও তোমার জন্য একটি সদকা।",
                explanation = "ইসলাম কেবল আচার-অনুষ্ঠানের নাম নয়, এটি উত্তম চরিত্রের ধর্ম। মানুষের সাথে সদয় ও প্রফুল্ল চিত্তে কথা বলা, কোমল ব্যবহার করা এবং সমাজে শান্তি ও ভালোবাসার পরিবেশ সৃষ্টি করা মহান ইবাদতের শামিল।",
                reference = "জামে আত-তিরমিযী, হাদিস নং: ১৯৫৬",
                authorName = "নবীউল হাসান",
                authorRole = "অ্যাডমিন",
                timestamp = now - (4 * oneDay),
                dateBn = formatTimestampToBn(now - (4 * oneDay)),
                isFeatured = false,
                isPublished = true
            ),
            DailyTeachingPost(
                id = "seed_6",
                title = "নামাজে খুশু-খুযু (একাগ্রতা) ধরে রাখার নিয়ম",
                categoryId = "masala",
                arabicText = "قَدْ أَفْلَحَ الْمُؤْمِنُونَ الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ",
                bengaliText = "নিশ্চয়ই মুমিনগণ সফলকাম হয়েছে, যারা তাদের নামাজে বিনম্র ও একাগ্র।",
                explanation = "নামাজে পূর্ণ মনোযোগ ও বিনয় বজায় রাখতে দাঁড়িয়ে সিজদার স্থানে দৃষ্টি রাখা, রুকুতে পায়ের পাতার দিকে দৃষ্টি রাখা এবং পঠিত আয়াতের অর্থের দিকে খেয়াল রাখা একান্ত কাম্য। অপ্রয়োজনীয় নড়াচড়া নামাজে মাকরূহ।",
                reference = "সূরা আল-মুমিনুন, আয়াত: ১-২",
                authorName = "নবীউল হাসান",
                authorRole = "অ্যাডমিন",
                timestamp = now - (5 * oneDay),
                dateBn = formatTimestampToBn(now - (5 * oneDay)),
                isFeatured = false,
                isPublished = true
            )
        )
    }
}
