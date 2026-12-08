package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import com.example.ui.theme.ThemeAppearance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "basel_arabic_prefs")

data class UserSettings(
    val language: AppLanguage = AppLanguage.AR,
    val appearance: ThemeAppearance = ThemeAppearance.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val wifiOnlyDownloads: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val APPEARANCE = stringPreferencesKey("theme_appearance")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            appearance = runCatching {
                ThemeAppearance.valueOf(prefs[Keys.APPEARANCE] ?: ThemeAppearance.SYSTEM.name)
            }.getOrDefault(ThemeAppearance.SYSTEM),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: false
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setAppearance(appearance: ThemeAppearance) {
        context.dataStore.edit { it[Keys.APPEARANCE] = appearance.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setWifiOnlyDownloads(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }
}
