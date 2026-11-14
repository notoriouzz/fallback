package io.github.notoriouzz.fallback.tools

/** One on/off segment of a Morse transmission. */
data class MorseEvent(
    val on: Boolean,
    val durationMillis: Long
)

/**
 * Morse timing for the SOS signal (··· --- ···).
 * 1 unit = 250 ms. dot = 1 unit, dash = 3 units, gap within a letter = 1 unit,
 * gap between letters = 3 units, gap between repeats = 7 units.
 */
object Morse {
    const val UNIT_MS = 250L

    private const val DOT = 1
    private const val DASH = 3
    private const val GAP_WITHIN_LETTER = 1
    private const val GAP_BETWEEN_LETTERS = 3
    private const val GAP_BETWEEN_REPEATS = 7

    fun sosSequence(): List<MorseEvent> {
        val events = mutableListOf<MorseEvent>()
        val letters = listOf(
            listOf(DOT, DOT, DOT),
            listOf(DASH, DASH, DASH),
            listOf(DOT, DOT, DOT)
        )
        letters.forEachIndexed { letterIndex, letter ->
            letter.forEachIndexed { symbolIndex, symbol ->
                events += MorseEvent(on = true, durationMillis = symbol * UNIT_MS)
                if (symbolIndex < letter.size - 1) {
                    events += MorseEvent(on = false, durationMillis = GAP_WITHIN_LETTER * UNIT_MS)
                }
            }
            if (letterIndex < letters.size - 1) {
                events += MorseEvent(on = false, durationMillis = GAP_BETWEEN_LETTERS * UNIT_MS)
            }
        }
        events += MorseEvent(on = false, durationMillis = GAP_BETWEEN_REPEATS * UNIT_MS)
        return events
    }
}
