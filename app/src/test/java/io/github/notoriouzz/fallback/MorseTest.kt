package io.github.notoriouzz.fallback

import io.github.notoriouzz.fallback.tools.Morse
import org.junit.Assert.assertEquals
import org.junit.Test

class MorseTest {

    @Test
    fun `sos on segments are three dots three dashes three dots`() {
        val onDurations = Morse.sosSequence().filter { it.on }.map { it.durationMillis }
        assertEquals(
            listOf(250L, 250L, 250L, 750L, 750L, 750L, 250L, 250L, 250L),
            onDurations
        )
    }

    @Test
    fun `sos off segments use the correct gaps`() {
        val offDurations = Morse.sosSequence().filter { !it.on }.map { it.durationMillis }
        assertEquals(
            listOf(250L, 250L, 750L, 250L, 250L, 750L, 250L, 250L, 1750L),
            offDurations
        )
    }

    @Test
    fun `one unit is 250 ms`() {
        assertEquals(250L, Morse.UNIT_MS)
    }
}
