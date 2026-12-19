package io.github.notoriouzz.fallback.content

import kotlinx.serialization.Serializable

@Serializable
data class Source(
    val name: String,
    val url: String
)

@Serializable
data class Step(
    val title: String,
    val body: String,
    val warning: String? = null
)

@Serializable
data class Card(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val acute: Boolean,
    val keywords: List<String> = emptyList(),
    val toolShortcut: String? = null,
    val steps: List<Step>,
    val sources: List<Source>,
    val lastReviewed: String
)

@Serializable
data class ChecklistItem(
    val id: String,
    val text: String
)

@Serializable
data class Checklist(
    val id: String,
    val title: String,
    val items: List<ChecklistItem>,
    val sources: List<Source> = emptyList()
)

@Serializable
data class InfoCard(
    val id: String,
    val title: String,
    val summary: String,
    val sections: List<Step> = emptyList(),
    val sources: List<Source> = emptyList()
)

@Serializable
data class CategoryFile(
    val cards: List<Card>
)

@Serializable
data class PreparednessFile(
    val checklists: List<Checklist> = emptyList(),
    val infoCards: List<InfoCard> = emptyList()
)

/** One yes/no triage question that leads to an existing (sourced) card. */
@Serializable
data class TriageQuestion(
    val question: String,
    val cardId: String
)

@Serializable
data class TriageFile(
    val questions: List<TriageQuestion>
)
