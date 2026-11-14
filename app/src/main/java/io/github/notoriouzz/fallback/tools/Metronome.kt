package io.github.notoriouzz.fallback.tools

/** Pure CPR metronome timing logic. */
object Metronome {
    const val DEFAULT_BPM = 110
    const val MIN_BPM = 100
    const val MAX_BPM = 120
    const val STEP_BPM = 5

    /** Beat interval in whole milliseconds. 110 bpm -> 545 ms. */
    fun beatIntervalMillis(bpm: Int): Long = 60_000L / bpm

    fun clamp(bpm: Int): Int = bpm.coerceIn(MIN_BPM, MAX_BPM)
}
