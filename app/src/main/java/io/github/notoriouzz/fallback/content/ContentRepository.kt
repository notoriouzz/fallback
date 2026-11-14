package io.github.notoriouzz.fallback.content

import android.content.Context
import kotlinx.serialization.json.Json

/**
 * Loads card and preparedness JSON for the current locale (nl when the device
 * language is Dutch, en otherwise). Content lives in app/src/main/assets/content.
 */
class ContentRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private val categoryIds = listOf("first-aid", "children", "home", "outdoors", "survival")

    private val locale: String by lazy {
        val language = context.resources.configuration.locales[0].language
        if (language.equals("nl", ignoreCase = true)) "nl" else "en"
    }

    private val cardsByCategory: Map<String, List<Card>> by lazy {
        categoryIds.associateWith { id -> loadCategory(id) }
    }

    private val preparedness: PreparednessFile by lazy {
        loadPreparedness()
    }

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun loadCategory(categoryId: String): List<Card> =
        json.decodeFromString<CategoryFile>(readAsset("content/$locale/$categoryId.json")).cards

    private fun loadPreparedness(): PreparednessFile =
        json.decodeFromString<PreparednessFile>(readAsset("content/$locale/preparedness.json"))

    val allCards: List<Card> by lazy { cardsByCategory.values.flatten() }

    fun cardsForCategory(categoryId: String): List<Card> = cardsByCategory[categoryId].orEmpty()

    fun card(cardId: String): Card? = allCards.firstOrNull { it.id == cardId }

    fun checklists(): List<Checklist> = preparedness.checklists

    fun checklist(checklistId: String): Checklist? = preparedness.checklists.firstOrNull { it.id == checklistId }

    fun infoCards(): List<InfoCard> = preparedness.infoCards

    fun infoCard(infoId: String): InfoCard? = preparedness.infoCards.firstOrNull { it.id == infoId }

    fun search(query: String): List<Card> = Search.search(query, allCards)
}
