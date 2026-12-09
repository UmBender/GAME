package dev.game.core.flash

import dev.game.core.Clock

/**
 * The phases of a memory game from [config], timed by [clock] from
 * creation: memorize, the optional transform, then recall (ADR-T04-1).
 */
class FlashPhases(
    val config: FlashConfig,
    private val clock: Clock,
) {
    /** The phase at the clock's current time. */
    fun phase(): FlashPhase = TODO()

    /** Takes an input at the current time and says what it did. */
    fun input(): FlashInput = TODO()

    /** How long until the phase or the visible item changes, or null if only an input (or nothing) changes it. */
    fun millisToNextChange(): Long? = TODO()
}
