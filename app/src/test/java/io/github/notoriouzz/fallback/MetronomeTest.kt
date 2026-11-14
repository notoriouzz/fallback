package io.github.notoriouzz.fallback

import io.github.notoriouzz.fallback.tools.Metronome
import org.junit.Assert.assertEquals
import org.junit.Test

class MetronomeTest {

    @Test
    fun `beat interval at 110 bpm is 545 ms`() {
        assertEquals(545L, Metronome.beatIntervalMillis(110))
    }

    @Test
    fun `beat interval at 100 and 120 bpm`() {
        assertEquals(600L, Metronome.beatIntervalMillis(100))
        assertEquals(500L, Metronome.beatIntervalMillis(120))
    }

    @Test
    fun `clamp keeps bpm in range`() {
        assertEquals(100, Metronome.clamp(80))
        assertEquals(120, Metronome.clamp(200))
        assertEquals(110, Metronome.clamp(110))
    }
}
