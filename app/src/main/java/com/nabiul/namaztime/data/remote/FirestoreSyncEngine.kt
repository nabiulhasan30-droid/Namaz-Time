package com.nabiul.namaztime.data.remote

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.nabiul.namaztime.data.config.HijriConfig
import com.nabiul.namaztime.data.model.DailyTeachingPost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class FirestoreSyncEngine(
    private val defaultProjectId: String = "promptedge-27e7a"
) {

    private val gson = Gson()

    companion object {
        private const val TAG = "FirestoreSyncEngine"
        private const val COLLECTION_NAME = "daily_teachings"
    }

    private fun resolveProjectId(projectId: String): String {
        val pid = projectId.trim()
        if (pid.isBlank() || pid.equals("namaz-time-app", ignoreCase = true)) {
            return defaultProjectId
        }
        return pid
    }

    private fun getBaseUrl(projectId: String): String {
        val pid = resolveProjectId(projectId)
        return "https://firestore.googleapis.com/v1/projects/$pid/databases/(default)/documents/$COLLECTION_NAME"
    }

    suspend fun fetchPostsFromFirestore(projectId: String): Result<List<DailyTeachingPost>> =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(getBaseUrl(projectId))
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Accept", "application/json")
                }

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val responseText = reader.use { it.readText() }
                    val jsonRoot = JsonParser.parseString(responseText).asJsonObject
                    val posts = mutableListOf<DailyTeachingPost>()

                    if (jsonRoot.has("documents")) {
                        val docs = jsonRoot.getAsJsonArray("documents")
                        for (element in docs) {
                            try {
                                val doc = element.asJsonObject
                                val fields = doc.getAsJsonObject("fields") ?: continue
                                val post = parseDocumentFields(fields)
                                posts.add(post)
                            } catch (e: Exception) {
                                Log.e(TAG, "Error parsing firestore document", e)
                            }
                        }
                    }
                    Result.success(posts)
                } else {
                    val errorMsg = "Firestore HTTP $responseCode: ${connection.responseMessage}"
                    Log.w(TAG, errorMsg)
                    Result.failure(Exception(errorMsg))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Network exception fetching from Firestore", e)
                Result.failure(e)
            } finally {
                connection?.disconnect()
            }
        }

    suspend fun publishPostToFirestore(
        post: DailyTeachingPost,
        projectId: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val docId = post.id.ifBlank { "post_${post.timestamp}" }
            val url = URL("${getBaseUrl(projectId)}/$docId")

            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            val docJson = JsonObject()
            val fields = JsonObject()

            fields.add("id", createStringField(post.id))
            fields.add("title", createStringField(post.title))
            fields.add("categoryId", createStringField(post.categoryId))
            fields.add("arabicText", createStringField(post.arabicText))
            fields.add("bengaliText", createStringField(post.bengaliText))
            fields.add("explanation", createStringField(post.explanation))
            fields.add("reference", createStringField(post.reference))
            fields.add("authorName", createStringField(post.authorName))
            fields.add("authorRole", createStringField(post.authorRole))
            fields.add("dateBn", createStringField(post.dateBn))
            fields.add("timestamp", createIntegerField(post.timestamp))
            fields.add("isFeatured", createBooleanField(post.isFeatured))
            fields.add("isPublished", createBooleanField(post.isPublished))

            docJson.add("fields", fields)

            val payload = gson.toJson(docJson)
            OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                writer.write(payload)
                writer.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                Result.success(true)
            } else {
                val error = "Firestore write HTTP $responseCode: ${connection.responseMessage}"
                Log.e(TAG, error)
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception publishing post to Firestore", e)
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun deletePostFromFirestore(
        postId: String,
        projectId: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("${getBaseUrl(projectId)}/$postId")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                connectTimeout = 8000
                readTimeout = 8000
            }

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                Result.success(true)
            } else {
                Result.failure(Exception("HTTP $responseCode: ${connection.responseMessage}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception deleting post from Firestore", e)
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun fetchCalendarConfig(projectId: String): Result<HijriConfig> =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val pid = resolveProjectId(projectId)
                val url = URL("https://firestore.googleapis.com/v1/projects/$pid/databases/(default)/documents/app_config/calendar_settings")
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Accept", "application/json")
                }

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val responseText = reader.use { it.readText() }
                    val jsonRoot = JsonParser.parseString(responseText).asJsonObject
                    val fields = jsonRoot.getAsJsonObject("fields") ?: return@withContext Result.failure(Exception("নো ডাটা"))

                    val adjustment = fields.getAsJsonObject("adjustmentDays")?.get("integerValue")?.asInt ?: 0
                    val lastUpdated = fields.getAsJsonObject("lastUpdated")?.get("integerValue")?.asLong ?: 0L
                    val updatedBy = fields.getAsJsonObject("updatedBy")?.get("stringValue")?.asString ?: "নবীউল হাসান"
                    val dateBn = fields.getAsJsonObject("dateFormattedBn")?.get("stringValue")?.asString ?: ""

                    Result.success(
                        HijriConfig(
                            adjustmentDays = adjustment,
                            lastUpdated = lastUpdated,
                            updatedBy = updatedBy,
                            dateFormattedBn = dateBn
                        )
                    )
                } else {
                    Result.failure(Exception("Calendar config HTTP $responseCode: ${connection.responseMessage}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception fetching calendar config from Firestore", e)
                Result.failure(e)
            } finally {
                connection?.disconnect()
            }
        }

    suspend fun publishCalendarConfig(
        config: HijriConfig,
        projectId: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val pid = resolveProjectId(projectId)
            val url = URL("https://firestore.googleapis.com/v1/projects/$pid/databases/(default)/documents/app_config/calendar_settings")

            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            val docJson = JsonObject()
            val fields = JsonObject()

            fields.add("adjustmentDays", createIntegerField(config.adjustmentDays.toLong()))
            fields.add("lastUpdated", createIntegerField(config.lastUpdated))
            fields.add("updatedBy", createStringField(config.updatedBy))
            fields.add("dateFormattedBn", createStringField(config.dateFormattedBn))

            docJson.add("fields", fields)

            val payload = gson.toJson(docJson)
            OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                writer.write(payload)
                writer.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                Result.success(true)
            } else {
                val error = "Calendar write HTTP $responseCode: ${connection.responseMessage}"
                Log.e(TAG, error)
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception publishing calendar config to Firestore", e)
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseDocumentFields(fields: JsonObject): DailyTeachingPost {
        fun getString(key: String, default: String = ""): String {
            return fields.getAsJsonObject(key)?.get("stringValue")?.asString ?: default
        }
        fun getLong(key: String, default: Long = 0L): Long {
            return fields.getAsJsonObject(key)?.get("integerValue")?.asLong ?: default
        }
        fun getBoolean(key: String, default: Boolean = false): Boolean {
            return fields.getAsJsonObject(key)?.get("booleanValue")?.asBoolean ?: default
        }

        return DailyTeachingPost(
            id = getString("id"),
            title = getString("title"),
            categoryId = getString("categoryId", "hadith"),
            arabicText = getString("arabicText"),
            bengaliText = getString("bengaliText"),
            explanation = getString("explanation"),
            reference = getString("reference"),
            authorName = getString("authorName", "নবীউল হাসান"),
            authorRole = getString("authorRole", "অ্যাডমিন"),
            dateBn = getString("dateBn"),
            timestamp = getLong("timestamp", System.currentTimeMillis()),
            isFeatured = getBoolean("isFeatured"),
            isPublished = getBoolean("isPublished", true)
        )
    }

    private fun createStringField(value: String): JsonObject {
        val obj = JsonObject()
        obj.addProperty("stringValue", value)
        return obj
    }

    private fun createIntegerField(value: Long): JsonObject {
        val obj = JsonObject()
        obj.addProperty("integerValue", value.toString())
        return obj
    }

    private fun createBooleanField(value: Boolean): JsonObject {
        val obj = JsonObject()
        obj.addProperty("booleanValue", value)
        return obj
    }
}
