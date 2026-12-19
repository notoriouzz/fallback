package io.github.notoriouzz.fallback.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val Context.personalDataStore by preferencesDataStore(name = "personal")

@Serializable
data class SavedNumber(val label: String, val number: String)

/** Fields of the family emergency plan, stored by key. */
enum class PlanField { MEET_NEAR, MEET_FAR, CONTACT_AWAY, KIDS_PETS, MEDICAL, OTHER }

/**
 * The user's own numbers and family emergency plan. Stored only on this device
 * (owner decision 2026-12-19) and excluded from cloud backup (data_extraction_rules.xml).
 */
class PersonalRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val numbersKey = stringPreferencesKey("numbers")

    val numbers: Flow<List<SavedNumber>> = context.personalDataStore.data.map { prefs ->
        prefs[numbersKey]?.let { runCatching { json.decodeFromString<List<SavedNumber>>(it) }.getOrNull() }
            .orEmpty()
    }

    val plan: Flow<Map<PlanField, String>> = context.personalDataStore.data.map { prefs ->
        PlanField.entries.associateWith { prefs[planKey(it)].orEmpty() }
    }

    suspend fun setNumbers(list: List<SavedNumber>) {
        context.personalDataStore.edit { it[numbersKey] = json.encodeToString(list) }
    }

    suspend fun setPlanField(field: PlanField, value: String) {
        context.personalDataStore.edit { it[planKey(field)] = value }
    }

    private fun planKey(field: PlanField) = stringPreferencesKey("plan:${field.name}")
}
