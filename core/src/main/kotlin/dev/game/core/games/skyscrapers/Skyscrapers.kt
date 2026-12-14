package dev.game.core.games.skyscrapers

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** One of the four borders around a skyscrapers board. */
enum class ClueSide {
    TOP,
    BOTTOM,
    LEFT,
    RIGHT,
}

/** Whether a border clue's row or column is still incomplete, matches or fails. */
enum class ClueStatus {
    OPEN,
    SATISFIED,
    VIOLATED,
}

/** Coordinates of a single border clue along [side] at zero-based [index]. */
data class CluePosition(
    val side: ClueSide,
    val index: Int,
)

/**
 * The visibility clues along all four borders (`null` when hidden):
 * [top] and [bottom] index columns (`0 until size`);
 * [left] and [right] index rows (`0 until size`).
 */
data class BorderClues(
    val top: List<Int?>,
    val bottom: List<Int?>,
    val left: List<Int?>,
    val right: List<Int?>,
)

/** What the player does: write, note or erase in a cell, or give up (ADR-T11-1). */
sealed interface SkyscrapersAction {
    /** Writes [digit] in [cell]. */
    data class Place(
        val cell: Cell,
        val digit: Int,
    ) : SkyscrapersAction

    /** Turns the pencil mark [digit] of an empty [cell] on or off. */
    data class Note(
        val cell: Cell,
        val digit: Int,
    ) : SkyscrapersAction

    /** Empties [cell] of its digit and pencil marks. */
    data class Erase(
        val cell: Cell,
    ) : SkyscrapersAction

    /** Ends the match as a loss. */
    data object GiveUp : SkyscrapersAction
}

/**
 * A match: the [givens] that never change, the border [clues], the
 * [values] on the board (givens included), the pencil [notes], the digit
 * changes ([moves]), how many placed digits repeated ([conflicts]) and
 * whether the player [gaveUp].
 */
data class SkyscrapersState(
    val givens: Grid<Int?>,
    val clues: BorderClues,
    val values: Grid<Int?>,
    val notes: Grid<Set<Int>>,
    val moves: Int = 0,
    val conflicts: Int = 0,
    val gaveUp: Boolean = false,
) {
    /** The side of the board, which is also its largest building height. */
    val size: Int get() = values.rows
}

/** A puzzle: the [givens] and border [clues] taken from a latin square [solution]. */
data class SkyscrapersParams(
    override val level: Int,
    override val seed: Long,
    val givens: Grid<Int?>,
    val clues: BorderClues,
    val solution: Grid<Int>,
) : GameParams<SkyscrapersState> {
    override val initialState: SkyscrapersState
        get() =
            SkyscrapersState(
                givens = givens,
                clues = clues,
                values = givens,
                notes = givens.map { _, _ -> emptySet() },
            )
}
