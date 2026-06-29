package com.hyperflow.operator.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hyperflow.operator.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

data class ConnectionSettings(
    val baseUrl: String,
    val apiToken: String,
) {
    val isConfigured: Boolean get() = baseUrl.isNotBlank()
}

/**
 * Persists the server base URL and Bearer token the same way the existing
 * React operator panel's AuthGate requires the operator to provide their own
 * trusted server + token — this app does not ship a hardcoded backend.
 *
 * Unlike the web AuthGate (which deliberately keeps the token in-memory only
 * because a browser tab is exposed to XSS risk from arbitrary web content),
 * a native Android app under the OS's per-app sandbox does not share that
 * threat model, so persisting across app restarts via DataStore is the
 * correct production choice here — the equivalent risk in this context is
 * device-level (lost/stolen phone), which DataStore + Android's full-disk
 * encryption already covers reasonably; backup_rules.xml additionally
 * excludes this store from cloud/device-transfer backups (see that file).
 */
class SettingsRepository(private val context: Context) {

    private val baseUrlKey = stringPreferencesKey("base_url")
    private val tokenKey = stringPreferencesKey("api_token")

    val settings: Flow<ConnectionSettings> = context.settingsDataStore.data.map { prefs ->
        ConnectionSettings(
            baseUrl = prefs[baseUrlKey] ?: BuildConfig.DEFAULT_BASE_URL,
            apiToken = prefs[tokenKey] ?: "",
        )
    }

    suspend fun save(baseUrl: String, apiToken: String) {
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        context.settingsDataStore.edit { prefs ->
            prefs[baseUrlKey] = normalized
            prefs[tokenKey] = apiToken
        }
    }

    suspend fun clear() {
        context.settingsDataStore.edit { prefs ->
            prefs[baseUrlKey] = BuildConfig.DEFAULT_BASE_URL
            prefs[tokenKey] = ""
        }
    }
}
