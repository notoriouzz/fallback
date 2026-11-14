package io.github.notoriouzz.fallback

import io.github.notoriouzz.fallback.content.Card
import io.github.notoriouzz.fallback.content.Search
import io.github.notoriouzz.fallback.content.Source
import io.github.notoriouzz.fallback.content.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchTest {

    private fun card(
        id: String,
        title: String,
        keywords: List<String> = emptyList(),
        summary: String = "",
        steps: List<Step> = emptyList()
    ): Card = Card(
        id = id,
        category = "test",
        title = title,
        summary = summary,
        acute = false,
        keywords = keywords,
        toolShortcut = null,
        steps = steps,
        sources = listOf(Source("x", "https://example.nl")),
        lastReviewed = "2026-11-14"
    )

    @Test
    fun `normalize removes accents`() {
        assertEquals("bewustzijn", Search.normalize("bewüstzijn"))
        assertEquals("cafe", Search.normalize("Café"))
    }

    @Test
    fun `search is case insensitive`() {
        val burns = card("burns", "Burns")
        assertTrue(Search.search("burns", listOf(burns)).isNotEmpty())
        assertTrue(Search.search("BURNS", listOf(burns)).isNotEmpty())
    }

    @Test
    fun `search is accent insensitive`() {
        val c = card("bewustzijn", "Bewustzijn")
        assertTrue(Search.search("bewustzijn", listOf(c)).isNotEmpty())
        assertTrue(Search.search("bewüstzijn", listOf(c)).isNotEmpty())
    }

    @Test
    fun `title match ranks above summary match`() {
        val byTitle = card("a", "Brandwond", summary = "algemeen")
        val bySummary = card("b", "Anders", summary = "koelen bij een brandwond")
        val result = Search.search("brandwond", listOf(bySummary, byTitle))
        assertEquals("a", result.first().id)
    }

    @Test
    fun `keyword match ranks above step text`() {
        val byKeyword = card("a", "Brandwonden", keywords = listOf("verbrand"))
        val byStep = card("b", "Anders", steps = listOf(Step("Stap", "de huid is verbrand", null)))
        val result = Search.search("verbrand", listOf(byStep, byKeyword))
        assertEquals("a", result.first().id)
    }

    @Test
    fun `search finds by step text`() {
        val c = card("cpr", "CPR", steps = listOf(Step("Duw", "druk 5 tot 6 centimeter in", null)))
        assertTrue(Search.search("centimeter", listOf(c)).isNotEmpty())
    }

    @Test
    fun `empty query returns nothing`() {
        val c = card("burns", "Burns")
        assertTrue(Search.search("", listOf(c)).isEmpty())
        assertTrue(Search.search("   ", listOf(c)).isEmpty())
    }
}
