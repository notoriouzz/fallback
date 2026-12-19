package io.github.notoriouzz.fallback

import kotlinx.serialization.json.Json
import io.github.notoriouzz.fallback.content.Card
import io.github.notoriouzz.fallback.content.CategoryFile
import io.github.notoriouzz.fallback.content.PreparednessFile
import io.github.notoriouzz.fallback.content.TriageFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Automated content quality checks (README section 5.3). Reads the JSON files
 * directly from the module's assets source directory.
 */
class ContentQualityTest {

    private val json = Json { ignoreUnknownKeys = true }
    private val categories = listOf("first-aid", "children", "home", "outdoors", "survival", "disasters", "natural")

    private fun readCards(lang: String): List<Card> =
        categories.flatMap { category ->
            val file = File("src/main/assets/content/$lang/$category.json")
            json.decodeFromString<CategoryFile>(file.readText(Charsets.UTF_8)).cards
        }

    @Test
    fun `all json files parse`() {
        listOf("nl", "en").forEach { lang ->
            categories.forEach { category ->
                val file = File("src/main/assets/content/$lang/$category.json")
                json.decodeFromString<CategoryFile>(file.readText(Charsets.UTF_8))
            }
            json.decodeFromString<PreparednessFile>(
                File("src/main/assets/content/$lang/preparedness.json").readText(Charsets.UTF_8)
            )
        }
    }

    @Test
    fun `card ids match across languages`() {
        val nl = readCards("nl").map { it.id }.toSet()
        val en = readCards("en").map { it.id }.toSet()
        assertEquals("nl and en card ids differ", nl, en)
    }

    @Test
    fun `step counts match across languages`() {
        val nl = readCards("nl").associateBy { it.id }
        val en = readCards("en").associateBy { it.id }
        nl.forEach { (id, card) ->
            assertEquals("step count differs for $id", card.steps.size, en.getValue(id).steps.size)
        }
    }

    @Test
    fun `every card has a source with non-empty name and url`() {
        readCards("nl").forEach { card ->
            assertTrue("${card.id} has no source", card.sources.isNotEmpty())
            card.sources.forEach { source ->
                assertTrue("${card.id} has empty source name", source.name.isNotBlank())
                assertTrue("${card.id} has empty source url", source.url.isNotBlank())
            }
        }
    }

    @Test
    fun `every acute card mentions 112 in step 1`() {
        readCards("nl").filter { it.acute }.forEach { card ->
            val first = card.steps.first()
            val text = "${first.title} ${first.body}".lowercase()
            assertTrue("${card.id} step 1 does not mention 112", text.contains("112"))
        }
    }

    @Test
    fun `no step body exceeds 60 words`() {
        readCards("nl").forEach { card ->
            card.steps.forEach { step ->
                val words = step.body.trim().split(Regex("\\s+")).size
                assertTrue("${card.id} step '${step.title}' has $words words", words <= 60)
            }
        }
    }

    @Test
    fun `every card has keywords`() {
        readCards("nl").forEach { card ->
            assertTrue("${card.id} has no keywords", card.keywords.isNotEmpty())
        }
    }

    @Test
    fun `triage questions point to existing cards and match across languages`() {
        val triage = listOf("nl", "en").associateWith { lang ->
            json.decodeFromString<TriageFile>(File("src/main/assets/content/$lang/triage.json").readText(Charsets.UTF_8)).questions
        }
        assertEquals(triage.getValue("nl").map { it.cardId }, triage.getValue("en").map { it.cardId })
        val ids = readCards("nl").map { it.id }.toSet()
        triage.getValue("nl").forEach { assertTrue("triage points to missing card ${it.cardId}", it.cardId in ids) }
    }
}
