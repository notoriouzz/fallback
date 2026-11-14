package io.github.notoriouzz.fallback.content

import java.text.Normalizer

/**
 * Case- and accent-insensitive search over cards.
 *
 * Ranking (best first): title > keywords > summary > step text.
 */
object Search {

    fun normalize(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()

    fun rank(query: String, card: Card): Int {
        val q = normalize(query).trim()
        if (q.isEmpty()) return Int.MAX_VALUE
        if (normalize(card.title).contains(q)) return 0
        if (card.keywords.any { normalize(it).contains(q) }) return 1
        if (normalize(card.summary).contains(q)) return 2
        val inSteps = card.steps.any { step ->
            normalize(step.title).contains(q) || normalize(step.body).contains(q)
        }
        if (inSteps) return 3
        return Int.MAX_VALUE
    }

    fun search(query: String, cards: List<Card>): List<Card> {
        if (normalize(query).isBlank()) return emptyList()
        return cards
            .mapNotNull { card ->
                val r = rank(query, card)
                if (r == Int.MAX_VALUE) null else card to r
            }
            .sortedWith(compareBy({ it.second }, { it.first.title }))
            .map { it.first }
    }
}
