package dev.game.core.games.sequence

import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/**
 * Generated parameters for a transformed-sequence match at [level] from [seed]:
 * a [side] × [side] grid, the full [sequence] of length `target`, one transform
 * per round in [roundTransforms], and flash timings ([onMillis], [gapMillis]).
 */
data class SequenceParams(
    override val level: Int,
    override val seed: Long,
    val side: Int,
    val sequence: List<Cell>,
    val roundTransforms: List<SequenceTransform>,
    val onMillis: Long,
    val gapMillis: Long,
) : GameParams<SequenceState> {
    val target: Int get() = sequence.size
    val rounds: Int get() = roundTransforms.size

    fun shownForRound(roundIndex: Int): List<Cell> {
        require(roundIndex in 0 until rounds) { "round index must be in 0 until $rounds: $roundIndex" }
        return sequence.take(roundIndex + SequenceGame.INITIAL_LENGTH)
    }

    fun expectedForRound(roundIndex: Int): List<Cell> {
        val shown = shownForRound(roundIndex)
        return roundTransforms[roundIndex].apply(shown, side)
    }

    override val initialState: SequenceState
        get() =
            SequenceState(
                level = level,
                side = side,
                sequence = sequence,
                roundTransforms = roundTransforms,
                onMillis = onMillis,
                gapMillis = gapMillis,
            )
}

/**
 * Live state of a transformed-sequence match: currently showing/answering
 * [roundIndex], having entered [enteredCount] correct cells in this round,
 * with [completedRounds] finished so far. [failedCell] or [gaveUp] ends the match.
 */
data class SequenceState(
    val level: Int,
    val side: Int,
    val sequence: List<Cell>,
    val roundTransforms: List<SequenceTransform>,
    val onMillis: Long,
    val gapMillis: Long,
    val roundIndex: Int = 0,
    val enteredCount: Int = 0,
    val completedRounds: Int = 0,
    val failedCell: Cell? = null,
    val gaveUp: Boolean = false,
) {
    val target: Int get() = sequence.size
    val rounds: Int get() = roundTransforms.size
    val currentTransform: SequenceTransform get() = roundTransforms[roundIndex]
    val currentShown: List<Cell> get() = sequence.take(roundIndex + SequenceGame.INITIAL_LENGTH)
    val currentExpected: List<Cell> get() = currentTransform.apply(currentShown, side)
    val currentFlash: FlashConfig get() = FlashConfig(Exposure.Sequence(currentShown.size, onMillis, gapMillis))
    val currentDisplayMillis: Long get() = currentShown.size * onMillis + (currentShown.size - 1) * gapMillis
    val longestCompleted: Int get() = if (completedRounds == 0) 0 else completedRounds + SequenceGame.INITIAL_LENGTH - 1
}

/** Player actions in a transformed-sequence match. */
sealed interface SequenceAction {
    /** Tapped [cell] at [atMillis] ms after the current round's display started. */
    data class Tap(
        val cell: Cell,
        val atMillis: Long,
    ) : SequenceAction

    /** Gave up the match (ADR-T11-1). */
    data object GiveUp : SequenceAction
}
