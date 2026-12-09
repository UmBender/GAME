package dev.game.core.games.sliding

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** The rules of the sliding puzzle: tiles slide toward the empty cell (`0`), and the goal is row order. */
object SlidingRules {
    /** The solved [side] × [side] board: `1..side²−1` in row order, the empty cell last. */
    fun solved(side: Int): Grid<Int> = TODO("$side")

    /** Where the empty cell of [board] is. */
    fun empty(board: Grid<Int>): Cell = TODO("$board")

    /** [board] after a tap on [cell]; unchanged unless [cell] shares a row or a column with the empty cell. */
    fun slide(
        board: Grid<Int>,
        cell: Cell,
    ): Grid<Int> = TODO("$board $cell")

    /** Whether [board] is solved. */
    fun isSolved(board: Grid<Int>): Boolean = TODO("$board")

    /** Whether [board] can be reached from the solved board (the parity invariant of the T12 note). */
    fun isSolvable(board: Grid<Int>): Boolean = TODO("$board")
}
