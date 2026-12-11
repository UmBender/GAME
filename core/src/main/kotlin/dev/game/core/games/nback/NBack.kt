package dev.game.core.games.nback

import dev.game.core.game.GameParams

/** The two things a step shows, each with its own button. */
enum class NBackChannel { POSITION, DIGIT }

/** One step: the lit cell of the 3 × 3 grid (0..8 in row-major order) and its digit (1..9). */
data class Stimulus(
    val position: Int,
    val digit: Int,
)

/**
 * A match of [n]-back: the sequence, the time played so far and the steps
 * where each button was tapped.
 */
data class NBackState(
    val n: Int,
    val seed: Long,
    val stimuli: List<Stimulus>,
    val elapsedMillis: Long = 0L,
    val positionPresses: Set<Int> = emptySet(),
    val digitPresses: Set<Int> = emptySet(),
) {
    /** The index of the step running at [elapsedMillis]; the last one once time is up. */
    val step: Int get() = stepAt(elapsedMillis, stimuli.size)

    /** Whether the last of the steps is over. */
    val isOver: Boolean get() = elapsedMillis >= stimuli.size * NBackGame.STEP_MILLIS
}

/** The index of the step running at [elapsedMillis] in a sequence of [steps] steps. */
fun stepAt(
    elapsedMillis: Long,
    steps: Int,
): Int = (elapsedMillis / NBackGame.STEP_MILLIS).toInt().coerceAtMost(steps - 1)

data class NBackParams(
    override val level: Int,
    override val seed: Long,
    val stimuli: List<Stimulus>,
) : GameParams<NBackState> {
    override val initialState: NBackState get() = NBackState(level, seed, stimuli)
}

/** What happens in a match, with the time since it started (ADR-T15-1). */
sealed interface NBackAction {
    val atMillis: Long

    /** The player says the current step repeats the one N steps back on [channel]. */
    data class Press(
        val channel: NBackChannel,
        override val atMillis: Long,
    ) : NBackAction

    /** Time passed, with no tap. */
    data class Tick(
        override val atMillis: Long,
    ) : NBackAction
}
