package io.github.notoriouzz.fallback

import io.github.notoriouzz.fallback.tools.Breathing
import io.github.notoriouzz.fallback.tools.Compass
import io.github.notoriouzz.fallback.tools.SoundSynth
import org.junit.Assert.assertEquals
import org.junit.Test

class ToolsLogicTest {

    @Test
    fun `breathing cycles have the right length`() {
        assertEquals(16, Breathing.cycleSeconds(Breathing.BOX))
        assertEquals(19, Breathing.cycleSeconds(Breathing.FOUR_SEVEN_EIGHT))
    }

    @Test
    fun `compass maps azimuth to 8 directions`() {
        assertEquals(0, Compass.directionIndex(0f))
        assertEquals(0, Compass.directionIndex(350f))
        assertEquals(1, Compass.directionIndex(45f))
        assertEquals(2, Compass.directionIndex(90f))
        assertEquals(4, Compass.directionIndex(180f))
        assertEquals(6, Compass.directionIndex(-90f))
        assertEquals(7, Compass.directionIndex(337f))
    }

    @Test
    fun `compass smoothing takes the short way across north`() {
        val s = Compass.smooth(350f, 10f, alpha = 0.5f)
        assertEquals(0f, s, 0.01f)
    }

    @Test
    fun `sos audio is as long as the morse sequence`() {
        // 3 dots(1) + 3 dashes(3) + 3 dots(1) = 15 units on; gaps 2+2+2 within, 3+3 between, 7 end = 19; total 34 units.
        val expectedSamples = SoundSynth.SAMPLE_RATE * 34 * 250 / 1000
        assertEquals(expectedSamples, SoundSynth.sos().size)
    }
}
