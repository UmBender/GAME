package dev.game.core.games.lamps

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** The rules of light and the checker: any board that follows them wins, whatever the generator's answer. */
object LampsRules {
    fun lamps(board: Grid<LampsSquare>): Set<Cell> = TODO()

    /** The white cells a lamp at [cell] lights: itself, and its row and column up to the walls. */
    fun sight(
        board: Grid<LampsSquare>,
        cell: Cell,
    ): Set<Cell> = TODO()

    fun lit(board: Grid<LampsSquare>): Set<Cell> = TODO()

    /** The lamps that see another lamp. */
    fun conflicts(board: Grid<LampsSquare>): Set<Cell> = TODO()

    /** How many of the 4 neighbors of [cell] hold a lamp. */
    fun adjacentLamps(
        board: Grid<LampsSquare>,
        cell: Cell,
    ): Int = TODO()

    /** The numbered walls with more lamps beside them than their number. */
    fun overfilled(board: Grid<LampsSquare>): Set<Cell> = TODO()

    /** Every white cell lit, no conflict and every numbered wall matched. */
    fun solved(board: Grid<LampsSquare>): Boolean = TODO()
}
