package dev.game.core.games.sliding

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import kotlin.math.sign

/** The rules of the sliding puzzle: tiles slide toward the empty cell (`0`), and the goal is row order. */
object SlidingRules {
    /** The solved [side] × [side] board: `1..side²−1` in row order, the empty cell last. */
    fun solved(side: Int): Grid<Int> = solved(side, side)

    /** Where the empty cell of [board] is. */
    fun empty(board: Grid<Int>): Cell = board.cells.first { board[it] == 0 }

    /**
     * [board] after a tap on [cell]: when [cell] shares a row or a column
     * with the empty cell, every tile between them moves one cell toward
     * it, and the empty cell ends at [cell]; otherwise [board] unchanged.
     * Throws if [cell] is outside.
     */
    fun slide(
        board: Grid<Int>,
        cell: Cell,
    ): Grid<Int> {
        require(cell in board) { "cell (${cell.row}, ${cell.col}) is outside the ${board.rows} × ${board.cols} board" }
        val empty = empty(board)
        if (cell.row != empty.row && cell.col != empty.col) return board
        val rowStep = (cell.row - empty.row).sign
        val colStep = (cell.col - empty.col).sign
        var result = board
        var at = empty
        while (at != cell) {
            val next = Cell(at.row + rowStep, at.col + colStep)
            result = result.swap(at, next)
            at = next
        }
        return result
    }

    /** Whether [board] is solved. */
    fun isSolved(board: Grid<Int>): Boolean = board == solved(board.rows, board.cols)

    /**
     * Whether [board] can be reached from the solved board: the parity of
     * its permutation (the empty cell counting as the last number) equals
     * the parity of the empty cell's distance to the bottom-right corner,
     * since every step of the empty cell flips both.
     */
    fun isSolvable(board: Grid<Int>): Boolean {
        val last = board.rows * board.cols
        val values = board.cells.map { board[it].takeIf { tile -> tile != 0 } ?: last }
        val inversions = values.indices.sumOf { i -> (i + 1 until values.size).count { j -> values[i] > values[j] } }
        val empty = empty(board)
        val distance = (board.rows - 1 - empty.row) + (board.cols - 1 - empty.col)
        return inversions % 2 == distance % 2
    }

    private fun solved(
        rows: Int,
        cols: Int,
    ): Grid<Int> = Grid.of(rows, cols) { (it.row * cols + it.col + 1) % (rows * cols) }
}
