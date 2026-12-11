package dev.game.core.games.cages

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** The operation of a cage of two or more cells. */
enum class CageOp(
    val symbol: String,
) {
    ADD("+"),
    SUBTRACT("−"),
    MULTIPLY("×"),
    DIVIDE("÷"),
}

/** Connected [cells] whose digits, combined by [op], give [target]; a single cell has no [op]. */
data class Cage(
    val cells: Set<Cell>,
    val op: CageOp?,
    val target: Int,
) {
    /** The first cell in reading order (top row, then leftmost), which carries the label. */
    val anchor: Cell get() = cells.minWith(compareBy<Cell> { it.row }.thenBy { it.col })
}

/** What the player does: write, note or erase in a cell, or give up (ADR-T11-1). */
sealed interface CagesAction {
    /** Writes [digit] in [cell]. */
    data class Place(
        val cell: Cell,
        val digit: Int,
    ) : CagesAction

    /** Turns the pencil mark [digit] of an empty [cell] on or off. */
    data class Note(
        val cell: Cell,
        val digit: Int,
    ) : CagesAction

    /** Empties [cell] of its digit and pencil marks. */
    data class Erase(
        val cell: Cell,
    ) : CagesAction

    /** Ends the match as a loss. */
    data object GiveUp : CagesAction
}

/**
 * A match: the [cages], the [values] on the board, the pencil [notes], the
 * digit changes ([moves]), how many placed digits repeated in a row or
 * column ([conflicts]) and whether the player [gaveUp].
 */
data class CagesState(
    val cages: List<Cage>,
    val values: Grid<Int?>,
    val notes: Grid<Set<Int>>,
    val moves: Int = 0,
    val conflicts: Int = 0,
    val gaveUp: Boolean = false,
) {
    /** The side of the board, which is also its largest digit. */
    val size: Int get() = values.rows
}

/** A puzzle: the [cages] drawn over a latin square, the [solution]. */
data class CagesParams(
    override val level: Int,
    override val seed: Long,
    val cages: List<Cage>,
    val solution: Grid<Int>,
) : GameParams<CagesState> {
    override val initialState: CagesState
        get() = CagesState(cages, values = solution.map { _, _ -> null }, notes = solution.map { _, _ -> emptySet() })
}
