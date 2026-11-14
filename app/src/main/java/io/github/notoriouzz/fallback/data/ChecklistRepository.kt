package io.github.notoriouzz.fallback.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.checklistDataStore by preferencesDataStore(name = "checklists")

/**
 * Persists checklist state with Preferences DataStore. Checked items are stored
 * as individual boolean keys named "checked:<checklistId>:<itemId>".
 */
class ChecklistRepository(private val context: Context) {

    val checkedKeys: Flow<Set<String>> = context.checklistDataStore.data.map { prefs ->
        prefs.asMap().keys
            .mapNotNull { key ->
                val name = key.name
                if (name.startsWith(CHECKED_PREFIX)) name.removePrefix(CHECKED_PREFIX) else null
            }
            .toSet()
    }

    suspend fun setChecked(checklistId: String, itemId: String, checked: Boolean) {
        context.checklistDataStore.edit { prefs ->
            prefs[booleanPreferencesKey("$CHECKED_PREFIX$checklistId:$itemId")] = checked
        }
    }

    suspend fun resetChecklist(checklistId: String) {
        val prefix = "$CHECKED_PREFIX$checklistId:"
        context.checklistDataStore.edit { prefs ->
            prefs.asMap().keys
                .filter { it.name.startsWith(prefix) }
                .forEach { prefs.remove(it) }
        }
    }

    private companion object {
        const val CHECKED_PREFIX = "checked:"
    }
}
