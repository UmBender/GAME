package dev.game.core.games.lamps

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.grid.neighbors4

/** The rules of light and the checker: any board that follows them wins, whatever the generator's answer. */
object LampsRules {
    private val directions = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

    fun lamps(board: Grid<LampsSquare>): Set<Cell> =
        board.cells.filterTo(mutableSetOf()) { board[it] == LampsSquare.White(LampsMark.LAMP) }

    /** The white cells a lamp at [cell] lights: itself, and its row and column up to the walls. */
    fun sight(
        board: Grid<LampsSquare>,
        cell: Cell,
    ): Set<Cell> =
        directions.flatMapTo(mutableSetOf(cell)) { (rowStep, colStep) ->
            generateSequence(cell) { Cell(it.row + rowStep, it.col + colStep) }
                .drop(1)
                .takeWhile { it in board && board[it] is LampsSquare.White }
                .toList()
        }

    fun lit(board: Grid<LampsSquare>): Set<Cell> = lamps(board).flatMapTo(mutableSetOf()) { sight(board, it) }

    /** The lamps that see another lamp. */
    fun conflicts(board: Grid<LampsSquare>): Set<Cell> {
        val lamps = lamps(board)
        return lamps.filterTo(mutableSetOf()) { lamp -> sight(board, lamp).any { it != lamp && it in lamps } }
    }

    /** How many of the 4 neighbors of [cell] hold a lamp. */
    fun adjacentLamps(
        board: Grid<LampsSquare>,
        cell: Cell,
    ): Int = board.neighbors4(cell).count { board[it] == LampsSquare.White(LampsMark.LAMP) }

    /** The numbered walls with more lamps beside them than their number. */
    fun overfilled(board: Grid<LampsSquare>): Set<Cell> =
        board.cells.filterTo(mutableSetOf()) { cell ->
            val number = (board[cell] as? LampsSquare.Wall)?.number
            number != null && adjacentLamps(board, cell) > number
        }

    /** Every white cell lit, no conflict and every numbered wall matched. */
    fun solved(board: Grid<LampsSquare>): Boolean {
        val lit = lit(board)
        return board.cells.all { cell ->
            when (val square = board[cell]) {
                is LampsSquare.White -> cell in lit
                is LampsSquare.Wall -> square.number == null || adjacentLamps(board, cell) == square.number
            }
        } && conflicts(board).isEmpty()
    }
}
