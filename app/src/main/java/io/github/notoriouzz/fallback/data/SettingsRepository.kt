package io.github.notoriouzz.fallback.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** In-app theme choice. SYSTEM follows the device's light/dark setting. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Stores non-personal app state: first-launch flag and the theme choice. */
class SettingsRepository(private val context: Context) {

    private val disclaimerShown = booleanPreferencesKey("disclaimer_shown")
    private val themeModeKey = stringPreferencesKey("theme_mode")

    val hasShownDisclaimer: Flow<Boolean> =
        context.settingsDataStore.data.map { it[disclaimerShown] ?: false }

    val themeMode: Flow<ThemeMode> = context.settingsDataStore.data.map { prefs ->
        runCatching { ThemeMode.valueOf(prefs[themeModeKey] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }

    suspend fun setDisclaimerShown() {
        context.settingsDataStore.edit { it[disclaimerShown] = true }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[themeModeKey] = mode.name }
    }
}
