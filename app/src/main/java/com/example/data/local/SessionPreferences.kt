package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AspectMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shreyankDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shreyank_tv_prefs"
)

data class SessionPrefsSnapshot(
    val activeUserId: String? = null,
    val isGuest: Boolean = false,
    val hdOnly: Boolean = false,
    val hideGeoBlocked: Boolean = true,
    val aspectMode: AspectMode = AspectMode.FIT,
    val lastSyncedAt: Long = 0L,
    val catalogVersion: Int = 0
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val IS_GUEST = booleanPreferencesKey("is_guest")
        val HD_ONLY = booleanPreferencesKey("hd_only")
        val HIDE_GEO_BLOCKED = booleanPreferencesKey("hide_geo_blocked")
        val ASPECT_MODE = stringPreferencesKey("aspect_mode")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")
        val CATALOG_VERSION = intPreferencesKey("catalog_version")
    }

    val snapshot: Flow<SessionPrefsSnapshot> = context.shreyankDataStore.data.map { prefs ->
        val rawAspect = prefs[Keys.ASPECT_MODE]
        val aspect = AspectMode.entries.firstOrNull { it.name == rawAspect } ?: AspectMode.FIT
        SessionPrefsSnapshot(
            activeUserId = prefs[Keys.ACTIVE_USER_ID],
            isGuest = prefs[Keys.IS_GUEST] ?: false,
            hdOnly = prefs[Keys.HD_ONLY] ?: false,
            hideGeoBlocked = prefs[Keys.HIDE_GEO_BLOCKED] ?: true,
            aspectMode = aspect,
            lastSyncedAt = prefs[Keys.LAST_SYNCED_AT] ?: 0L,
            catalogVersion = prefs[Keys.CATALOG_VERSION] ?: 0
        )
    }

    suspend fun setActiveUser(userId: String, isGuest: Boolean) {
        context.shreyankDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_USER_ID] = userId
            prefs[Keys.IS_GUEST] = isGuest
        }
    }

    suspend fun clearSession() {
        context.shreyankDataStore.edit { prefs ->
            prefs.remove(Keys.ACTIVE_USER_ID)
            prefs[Keys.IS_GUEST] = false
        }
    }

    suspend fun setHdOnly(enabled: Boolean) {
        context.shreyankDataStore.edit { prefs ->
            prefs[Keys.HD_ONLY] = enabled
        }
    }

    suspend fun setHideGeoBlocked(enabled: Boolean) {
        context.shreyankDataStore.edit { prefs ->
            prefs[Keys.HIDE_GEO_BLOCKED] = enabled
        }
    }

    suspend fun setAspectMode(mode: AspectMode) {
        context.shreyankDataStore.edit { prefs ->
            prefs[Keys.ASPECT_MODE] = mode.name
        }
    }

    suspend fun setLastSyncedAt(timestamp: Long) {
        context.shreyankDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNCED_AT] = timestamp
        }
    }

    suspend fun setCatalogVersion(version: Int) {
        context.shreyankDataStore.edit { prefs ->
            prefs[Keys.CATALOG_VERSION] = version
        }
    }
}
