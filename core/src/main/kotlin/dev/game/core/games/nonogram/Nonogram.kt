package dev.game.core.games.nonogram

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** What the player wrote in a cell; a cross is only a note and counts as empty. */
enum class Mark { EMPTY, FILLED, CROSSED }

/** What the player does: tap a cell, or give up (ADR-T11-1). */
sealed interface NonogramAction {
    /** Moves [cell] from empty to filled, to crossed and back to empty. */
    data class Tap(
        val cell: Cell,
    ) : NonogramAction

    /** Ends the match as a loss. */
    data object GiveUp : NonogramAction
}

/** What a level asks: a [side] × [side] grid by default, with [density] percent of its cells filled. */
data class NonogramLevel(
    val side: Int,
    val density: Int,
)

/**
 * A match of nonogram: the [marks] so far, the runs each row and column
 * must show, the player's [taps] and whether the player [gaveUp].
 */
data class NonogramState(
    val marks: Grid<Mark>,
    val rowClues: List<List<Int>>,
    val colClues: List<List<Int>>,
    val taps: Int = 0,
    val gaveUp: Boolean = false,
)

/** The [solution] the clues were counted from (`true` is filled). */
data class NonogramParams(
    override val level: Int,
    override val seed: Long,
    val solution: Grid<Boolean>,
) : GameParams<NonogramState> {
    override val initialState: NonogramState
        get() {
            val answer = solution.map { _, filled -> if (filled) Mark.FILLED else Mark.EMPTY }
            return NonogramState(
                marks = solution.map { _, _ -> Mark.EMPTY },
                rowClues = NonogramRules.rowClues(answer),
                colClues = NonogramRules.colClues(answer),
            )
        }
}
