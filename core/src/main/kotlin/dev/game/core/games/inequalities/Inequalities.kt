package dev.game.core.games.inequalities

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/**
 * An inequality constraint between two orthogonally adjacent cells:
 * the digit in [smaller] must be strictly less than the digit in [larger].
 */
data class InequalityClue(
    val smaller: Cell,
    val larger: Cell,
)

/** What the player does: write, note or erase in a cell, or give up (ADR-T11-1). */
sealed interface InequalitiesAction {
    /** Writes [digit] in [cell]. */
    data class Place(
        val cell: Cell,
        val digit: Int,
    ) : InequalitiesAction

    /** Turns the pencil mark [digit] of an empty [cell] on or off. */
    data class Note(
        val cell: Cell,
        val digit: Int,
    ) : InequalitiesAction

    /** Empties [cell] of its digit and pencil marks. */
    data class Erase(
        val cell: Cell,
    ) : InequalitiesAction

    /** Ends the match as a loss. */
    data object GiveUp : InequalitiesAction
}

/**
 * A match: the [givens] that never change, the inequality [clues], the
 * [values] on the board (givens included), the pencil [notes], the digit
 * changes ([moves]), how many placed digits repeated ([conflicts]) and
 * whether the player [gaveUp].
 */
data class InequalitiesState(
    val givens: Grid<Int?>,
    val clues: List<InequalityClue>,
    val values: Grid<Int?>,
    val notes: Grid<Set<Int>>,
    val moves: Int = 0,
    val conflicts: Int = 0,
    val gaveUp: Boolean = false,
) {
    /** The side of the board, which is also its largest digit. */
    val size: Int get() = values.rows
}

/** A puzzle: the [givens] and [clues] taken from a latin square [solution]. */
data class InequalitiesParams(
    override val level: Int,
    override val seed: Long,
    val givens: Grid<Int?>,
    val clues: List<InequalityClue>,
    val solution: Grid<Int>,
) : GameParams<InequalitiesState> {
    override val initialState: InequalitiesState
        get() =
            InequalitiesState(
                givens = givens,
                clues = clues,
                values = givens,
                notes = givens.map { _, _ -> emptySet() },
            )
}
