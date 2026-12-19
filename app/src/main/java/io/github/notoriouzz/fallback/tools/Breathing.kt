package io.github.notoriouzz.fallback.tools

/** Phase of a paced-breathing cycle. Scale is the circle size at the end of the phase (0 = small, 1 = big). */
enum class BreathPhase(val targetScale: Float) { IN(1f), HOLD_FULL(1f), OUT(0f), HOLD_EMPTY(0f) }

data class BreathStep(val phase: BreathPhase, val seconds: Int)

object Breathing {
    /** Box breathing: in 4, hold 4, out 4, hold 4. */
    val BOX = listOf(
        BreathStep(BreathPhase.IN, 4), BreathStep(BreathPhase.HOLD_FULL, 4),
        BreathStep(BreathPhase.OUT, 4), BreathStep(BreathPhase.HOLD_EMPTY, 4)
    )

    /** 4-7-8 breathing: in 4, hold 7, out 8. */
    val FOUR_SEVEN_EIGHT = listOf(
        BreathStep(BreathPhase.IN, 4), BreathStep(BreathPhase.HOLD_FULL, 7), BreathStep(BreathPhase.OUT, 8)
    )

    fun cycleSeconds(pattern: List<BreathStep>) = pattern.sumOf { it.seconds }
}

object Compass {
    /** Index 0..7 into N, NE, E, SE, S, SW, W, NW for an azimuth in degrees. */
    fun directionIndex(azimuth: Float): Int = (((normalize(azimuth) + 22.5f) / 45f).toInt()) % 8

    fun normalize(degrees: Float): Float = ((degrees % 360f) + 360f) % 360f

    /** Low-pass filter on angles that handles the 359° → 0° wrap. */
    fun smooth(previous: Float, current: Float, alpha: Float = 0.15f): Float {
        var delta = normalize(current) - normalize(previous)
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        return normalize(previous + alpha * delta)
    }
}
