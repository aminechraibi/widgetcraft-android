package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "widgetcraft_settings"
)

enum class AppThemeMode(val label: String, val description: String) {
    LIGHT("Light", "Clean bright studio look (Default)"),
    DARK("Dark", "Low-glare slate obsidian theme"),
    SYSTEM("System", "Follow device appearance")
}

enum class TimeFormatMode(val label: String, val pattern: String) {
    HOUR_12("12-hour", "h:mm a"),
    HOUR_24("24-hour", "HH:mm")
}

enum class DateFormatMode(val label: String, val pattern: String) {
    SHORT_DAY("Mon, Dec 20", "EEE, MMM d"),
    ISO("2026-12-20", "yyyy-MM-dd"),
    FULL_MONTH("December 20", "MMMM d")
}

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val timeFormat: TimeFormatMode = TimeFormatMode.HOUR_12,
    val dateFormat: DateFormatMode = DateFormatMode.SHORT_DAY,
    val defaultRefreshMinutes: Int = 30
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TIME_FORMAT = stringPreferencesKey("time_format")
        val DATE_FORMAT = stringPreferencesKey("date_format")
        val DEFAULT_REFRESH_MINUTES = intPreferencesKey("default_refresh_minutes")
    }

    val settings: Flow<AppSettings> = context.appSettingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { enumOrDefault(it, AppThemeMode.LIGHT) }
                ?: AppThemeMode.LIGHT,
            timeFormat = prefs[Keys.TIME_FORMAT]?.let { enumOrDefault(it, TimeFormatMode.HOUR_12) }
                ?: TimeFormatMode.HOUR_12,
            dateFormat = prefs[Keys.DATE_FORMAT]?.let { enumOrDefault(it, DateFormatMode.SHORT_DAY) }
                ?: DateFormatMode.SHORT_DAY,
            defaultRefreshMinutes = prefs[Keys.DEFAULT_REFRESH_MINUTES] ?: 30
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.appSettingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setTimeFormat(format: TimeFormatMode) {
        context.appSettingsDataStore.edit { it[Keys.TIME_FORMAT] = format.name }
    }

    suspend fun setDateFormat(format: DateFormatMode) {
        context.appSettingsDataStore.edit { it[Keys.DATE_FORMAT] = format.name }
    }

    suspend fun setDefaultRefreshMinutes(minutes: Int) {
        val clamped = if (minutes <= 0) 0 else minutes.coerceAtLeast(15)
        context.appSettingsDataStore.edit { it[Keys.DEFAULT_REFRESH_MINUTES] = clamped }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T {
        return try {
            enumValueOf<T>(raw)
        } catch (_: IllegalArgumentException) {
            fallback
        }
    }
}
