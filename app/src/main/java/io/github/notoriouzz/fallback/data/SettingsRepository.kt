package io.github.notoriouzz.fallback.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** Stores non-personal app state: the first-launch disclaimer flag only. */
class SettingsRepository(private val context: Context) {

    private val disclaimerShown = booleanPreferencesKey("disclaimer_shown")

    val hasShownDisclaimer: Flow<Boolean> =
        context.settingsDataStore.data.map { it[disclaimerShown] ?: false }

    suspend fun setDisclaimerShown() {
        context.settingsDataStore.edit { it[disclaimerShown] = true }
    }
}
