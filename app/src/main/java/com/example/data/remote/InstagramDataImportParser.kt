package com.example.data.remote

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

data class ParsedInstagramUser(
    val username: String,
    val href: String = "https://www.instagram.com/$username",
    val timestamp: Long = 0L,
    val fullName: String = ""
)

data class ParsedInstagramDataset(
    val followers: List<ParsedInstagramUser> = emptyList(),
    val following: List<ParsedInstagramUser> = emptyList(),
    val exportAccountUsername: String? = null
)

class InstagramDataImportParser {

    /**
     * Parses from an Android Content Uri (can be a .json file or a .zip file)
     */
    suspend fun parseFromUri(context: Context, uri: Uri): Result<ParsedInstagramDataset> = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val type = contentResolver.getType(uri)
            val fileName = uri.lastPathSegment?.lowercase() ?: ""

            val inputStream = contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Dosya açılamadı."))

            if (fileName.endsWith(".zip") || type?.contains("zip") == true) {
                parseZipStream(inputStream)
            } else {
                val jsonString = inputStream.bufferedReader().use { it.readText() }
                parseJsonString(jsonString, fileName)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Dosya okunamadı veya biçim desteklenmiyor: ${e.message}"))
        }
    }

    /**
     * Parses a raw JSON string directly (e.g. from pasted text or single file)
     */
    fun parseJsonString(jsonContent: String, hintFileName: String = ""): Result<ParsedInstagramDataset> {
        return try {
            val trimmed = jsonContent.trim()
            if (trimmed.isEmpty()) {
                return Result.failure(Exception("Dosya içeriği boş."))
            }

            var followers = mutableListOf<ParsedInstagramUser>()
            var following = mutableListOf<ParsedInstagramUser>()

            if (trimmed.startsWith("{")) {
                val rootObj = JSONObject(trimmed)
                
                // Format: {"relationships_following": [...]}
                if (rootObj.has("relationships_following")) {
                    following.addAll(extractUsersFromArray(rootObj.getJSONArray("relationships_following")))
                }
                // Format: {"relationships_followers": [...]}
                if (rootObj.has("relationships_followers")) {
                    followers.addAll(extractUsersFromArray(rootObj.getJSONArray("relationships_followers")))
                }
                // Format: {"followers": [...], "following": [...]}
                if (rootObj.has("followers")) {
                    followers.addAll(extractUsersFromArray(rootObj.getJSONArray("followers")))
                }
                if (rootObj.has("following")) {
                    following.addAll(extractUsersFromArray(rootObj.getJSONArray("following")))
                }

                // If single object has string_list_data
                if (followers.isEmpty() && following.isEmpty() && rootObj.has("string_list_data")) {
                    val parsed = extractSingleUser(rootObj)
                    if (parsed != null) {
                        if (hintFileName.contains("following")) {
                            following.add(parsed)
                        } else {
                            followers.add(parsed)
                        }
                    }
                }
            } else if (trimmed.startsWith("[")) {
                val rootArray = JSONArray(trimmed)
                val users = extractUsersFromArray(rootArray)
                
                if (hintFileName.contains("following")) {
                    following.addAll(users)
                } else if (hintFileName.contains("follower")) {
                    followers.addAll(users)
                } else {
                    // Try to deduce or treat as followers
                    followers.addAll(users)
                }
            } else {
                return Result.failure(Exception("Geçersiz JSON formatı."))
            }

            if (followers.isEmpty() && following.isEmpty()) {
                return Result.failure(Exception("Dosyada geçerli Instagram takipçi/takip edilen verisi bulunamadı. Lütfen Instagram'dan indirdiğiniz 'followers_1.json' veya 'following.json' dosyasını yükleyin."))
            }

            Result.success(ParsedInstagramDataset(followers = followers, following = following))
        } catch (e: Exception) {
            Result.failure(Exception("JSON çözümleme hatası: ${e.localizedMessage ?: "Dosya okunamadı."}"))
        }
    }

    /**
     * Parses official Instagram ZIP export containing followers_and_following folder
     */
    fun parseZipStream(inputStream: InputStream): Result<ParsedInstagramDataset> {
        return try {
            val zipInputStream = ZipInputStream(inputStream)
            var entry = zipInputStream.nextEntry

            val followers = mutableListOf<ParsedInstagramUser>()
            val following = mutableListOf<ParsedInstagramUser>()

            while (entry != null) {
                val name = entry.name.lowercase()
                if (!entry.isDirectory && (name.endsWith(".json"))) {
                    if (name.contains("followers_") || name.endsWith("followers.json")) {
                        val jsonText = BufferedReader(InputStreamReader(zipInputStream)).readText()
                        val res = parseJsonString(jsonText, "followers")
                        if (res.isSuccess) {
                            followers.addAll(res.getOrNull()?.followers ?: emptyList())
                        }
                    } else if (name.contains("following")) {
                        val jsonText = BufferedReader(InputStreamReader(zipInputStream)).readText()
                        val res = parseJsonString(jsonText, "following")
                        if (res.isSuccess) {
                            following.addAll(res.getOrNull()?.following ?: emptyList())
                        }
                    }
                }
                zipInputStream.closeEntry()
                entry = zipInputStream.nextEntry
            }

            if (followers.isEmpty() && following.isEmpty()) {
                return Result.failure(Exception("ZIP dosyasında 'followers_1.json' veya 'following.json' bulunamadı."))
            }

            Result.success(ParsedInstagramDataset(followers = followers, following = following))
        } catch (e: Exception) {
            Result.failure(Exception("ZIP arşivi okunamadı: ${e.message}"))
        }
    }

    private fun extractUsersFromArray(jsonArray: JSONArray): List<ParsedInstagramUser> {
        val list = mutableListOf<ParsedInstagramUser>()
        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.opt(i)
            if (item is JSONObject) {
                val user = extractSingleUser(item)
                if (user != null) {
                    list.add(user)
                }
            } else if (item is String && item.isNotBlank()) {
                list.add(ParsedInstagramUser(username = item.trim().removePrefix("@")))
            }
        }
        return list
    }

    private fun extractSingleUser(obj: JSONObject): ParsedInstagramUser? {
        // Standard Instagram format has "string_list_data": [ { "href": "...", "value": "username", "timestamp": 1234567 } ]
        if (obj.has("string_list_data")) {
            val stringList = obj.optJSONArray("string_list_data")
            if (stringList != null && stringList.length() > 0) {
                val first = stringList.optJSONObject(0)
                if (first != null) {
                    val rawVal = first.optString("value", "")
                    val username = if (rawVal.isNotBlank()) rawVal else obj.optString("title", "")
                    val href = first.optString("href", "https://www.instagram.com/$username")
                    val timestamp = first.optLong("timestamp", 0L) * 1000L // convert seconds to ms if needed
                    val cleanUsername = username.trim().removePrefix("@")
                    if (cleanUsername.isNotBlank()) {
                        return ParsedInstagramUser(
                            username = cleanUsername,
                            href = href,
                            timestamp = if (timestamp > 0) timestamp else System.currentTimeMillis()
                        )
                    }
                }
            }
        }

        // Direct username field
        val username = obj.optString("username", obj.optString("title", obj.optString("value", ""))).trim().removePrefix("@")
        if (username.isNotBlank()) {
            val href = obj.optString("href", "https://www.instagram.com/$username")
            val timestamp = obj.optLong("timestamp", 0L) * 1000L
            val fullName = obj.optString("full_name", obj.optString("name", ""))
            return ParsedInstagramUser(
                username = username,
                href = href,
                timestamp = if (timestamp > 0) timestamp else System.currentTimeMillis(),
                fullName = fullName
            )
        }

        return null
    }
}
