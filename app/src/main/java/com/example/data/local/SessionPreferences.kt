package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "medicare_prefs")

data class AppPreferences(
    val activeUserId: String? = null,
    val mlBackendUrl: String = "",
    val demoModeEnabled: Boolean = false,
    val splashSeen: Boolean = false
)

class SessionPreferences(private val context: Context) {

    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val ML_BACKEND_URL = stringPreferencesKey("ml_backend_url")
        val DEMO_MODE_ENABLED = booleanPreferencesKey("demo_mode_enabled")
        val SPLASH_SEEN = booleanPreferencesKey("splash_seen")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            activeUserId = prefs[Keys.ACTIVE_USER_ID]?.takeIf { it.isNotBlank() },
            mlBackendUrl = prefs[Keys.ML_BACKEND_URL] ?: "",
            demoModeEnabled = prefs[Keys.DEMO_MODE_ENABLED] ?: false,
            splashSeen = prefs[Keys.SPLASH_SEEN] ?: false
        )
    }

    suspend fun setActiveUserId(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(Keys.ACTIVE_USER_ID)
            } else {
                prefs[Keys.ACTIVE_USER_ID] = userId
            }
        }
    }

    suspend fun setMlBackendUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ML_BACKEND_URL] = url.trim()
        }
    }

    suspend fun setDemoModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEMO_MODE_ENABLED] = enabled
        }
    }

    suspend fun setSplashSeen(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SPLASH_SEEN] = seen
        }
    }

    suspend fun clearUserSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ACTIVE_USER_ID)
        }
    }
}
