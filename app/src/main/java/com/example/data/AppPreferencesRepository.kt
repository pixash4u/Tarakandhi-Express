package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.i18n.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "tarakandhi_express_prefs")

data class BusReminder(
    val id: String,
    val busId: String,
    val dateIso: String, // YYYY-MM-DD
    val createdAt: Long,
)

data class PersistedState(
    val favoriteIds: Set<String> = emptySet(),
    val reminders: List<BusReminder> = emptyList(),
    val userReviews: List<BusReview> = emptyList(),
    val language: AppLanguage = AppLanguage.EN,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorite_bus_ids")
        val REMINDERS_JSON = stringPreferencesKey("reminders_json")
        val REVIEWS_JSON = stringPreferencesKey("reviews_json")
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME = stringPreferencesKey("theme_preference")
    }

    val stateFlow: Flow<PersistedState> = context.dataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            PersistedState(
                favoriteIds = prefs[Keys.FAVORITES] ?: emptySet(),
                reminders = parseReminders(prefs[Keys.REMINDERS_JSON]),
                userReviews = parseReviews(prefs[Keys.REVIEWS_JSON]),
                language = AppLanguage.entries.firstOrNull { it.code == prefs[Keys.LANGUAGE] }
                    ?: AppLanguage.EN,
                themePreference = ThemePreference.entries.firstOrNull { it.key == prefs[Keys.THEME] }
                    ?: ThemePreference.SYSTEM,
            )
        }

    suspend fun toggleFavorite(busId: String): Boolean {
        var added = false
        try {
            context.dataStore.edit { prefs ->
                val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
                if (current.contains(busId)) {
                    current.remove(busId)
                    added = false
                } else {
                    current.add(busId)
                    added = true
                }
                prefs[Keys.FAVORITES] = current
            }
        } catch (_: Exception) {
        }
        return added
    }

    suspend fun setReminder(busId: String, dateIso: String) {
        try {
            context.dataStore.edit { prefs ->
                val list = parseReminders(prefs[Keys.REMINDERS_JSON]).toMutableList()
                val exists = list.any { it.busId == busId && it.dateIso == dateIso }
                if (!exists) {
                    list.add(
                        0,
                        BusReminder(
                            id = "${busId}_${dateIso}_${System.currentTimeMillis()}",
                            busId = busId,
                            dateIso = dateIso,
                            createdAt = System.currentTimeMillis(),
                        ),
                    )
                    prefs[Keys.REMINDERS_JSON] = encodeReminders(list)
                }
            }
        } catch (_: Exception) {
        }
    }

    suspend fun removeReminder(reminderId: String) {
        try {
            context.dataStore.edit { prefs ->
                val list = parseReminders(prefs[Keys.REMINDERS_JSON])
                    .filterNot { it.id == reminderId }
                prefs[Keys.REMINDERS_JSON] = encodeReminders(list)
            }
        } catch (_: Exception) {
        }
    }

    suspend fun addReview(review: BusReview) {
        try {
            context.dataStore.edit { prefs ->
                val list = parseReviews(prefs[Keys.REVIEWS_JSON]).toMutableList()
                list.add(0, review)
                prefs[Keys.REVIEWS_JSON] = encodeReviews(list)
            }
        } catch (_: Exception) {
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        try {
            context.dataStore.edit { prefs ->
                prefs[Keys.LANGUAGE] = language.code
            }
        } catch (_: Exception) {
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        try {
            context.dataStore.edit { prefs ->
                prefs[Keys.THEME] = theme.key
            }
        } catch (_: Exception) {
        }
    }

    private fun parseReminders(json: String?): List<BusReminder> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BusReminder(
                            id = obj.optString("id"),
                            busId = obj.optString("busId"),
                            dateIso = obj.optString("dateIso"),
                            createdAt = obj.optLong("createdAt"),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeReminders(list: List<BusReminder>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("busId", item.busId)
                    put("dateIso", item.dateIso)
                    put("createdAt", item.createdAt)
                },
            )
        }
        return arr.toString()
    }

    private fun parseReviews(json: String?): List<BusReview> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BusReview(
                            id = obj.optString("id"),
                            busId = obj.optString("busId"),
                            author = obj.optString("author"),
                            rating = obj.optInt("rating", 5),
                            comment = obj.optString("comment"),
                            dateLabel = obj.optString("dateLabel"),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeReviews(list: List<BusReview>): String {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("busId", r.busId)
                    put("author", r.author)
                    put("rating", r.rating)
                    put("comment", r.comment)
                    put("dateLabel", r.dateLabel)
                },
            )
        }
        return arr.toString()
    }
}
