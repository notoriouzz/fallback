package io.github.notoriouzz.fallback.content

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import kotlinx.serialization.json.Json

/**
 * Loads card and preparedness JSON for the current app locale (nl when the
 * in-app or device language is Dutch, en otherwise). Content lives in
 * app/src/main/assets/content.
 */
class ContentRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private val categoryIds = listOf(
        "first-aid", "children", "home", "outdoors", "survival", "disasters", "natural"
    )

    private val cardsCache = mutableMapOf<String, Map<String, List<Card>>>()
    private val preparednessCache = mutableMapOf<String, PreparednessFile>()
    private val triageCache = mutableMapOf<String, List<TriageQuestion>>()

    /** Resolves the language chosen in-app (AppCompat per-app locale), then the device language. */
    private fun currentLocale(): String {
        val appLanguage = runCatching {
            AppCompatDelegate.getApplicationLocales()[0]?.language
        }.getOrNull()
        val language = appLanguage?.takeIf { it.isNotBlank() }
            ?: context.resources.configuration.locales[0].language
        return if (language.equals("nl", ignoreCase = true)) "nl" else "en"
    }

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun loadCategory(locale: String, categoryId: String): List<Card> =
        json.decodeFromString<CategoryFile>(readAsset("content/$locale/$categoryId.json")).cards

    private fun loadPreparedness(locale: String): PreparednessFile =
        json.decodeFromString<PreparednessFile>(readAsset("content/$locale/preparedness.json"))

    private fun cardsForLocale(locale: String): Map<String, List<Card>> =
        cardsCache.getOrPut(locale) { categoryIds.associateWith { id -> loadCategory(locale, id) } }

    private fun preparednessForLocale(locale: String): PreparednessFile =
        preparednessCache.getOrPut(locale) { loadPreparedness(locale) }

    val allCards: List<Card> get() = cardsForLocale(currentLocale()).values.flatten()

    fun cardsForCategory(categoryId: String): List<Card> =
        cardsForLocale(currentLocale())[categoryId].orEmpty()

    fun card(cardId: String): Card? = allCards.firstOrNull { it.id == cardId }

    fun checklists(): List<Checklist> = preparednessForLocale(currentLocale()).checklists

    fun checklist(checklistId: String): Checklist? =
        preparednessForLocale(currentLocale()).checklists.firstOrNull { it.id == checklistId }

    fun infoCards(): List<InfoCard> = preparednessForLocale(currentLocale()).infoCards

    fun infoCard(infoId: String): InfoCard? =
        preparednessForLocale(currentLocale()).infoCards.firstOrNull { it.id == infoId }

    fun triage(): List<TriageQuestion> = triageCache.getOrPut(currentLocale()) {
        json.decodeFromString<TriageFile>(readAsset("content/${currentLocale()}/triage.json")).questions
    }

    fun search(query: String): List<Card> = Search.search(query, allCards)
}
