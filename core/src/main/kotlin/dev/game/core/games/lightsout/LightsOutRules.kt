package dev.game.core.games.lightsout

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.grid.neighbors4

/** The rules of lights out: a tap toggles a cross, and the goal is a dark board. */
object LightsOutRules {
    /** [board] with [cell] and its orthogonal neighbors toggled; throws if [cell] is outside. */
    fun tap(
        board: Grid<Boolean>,
        cell: Cell,
    ): Grid<Boolean> {
        val cross = board.neighbors4(cell) + cell
        return board.map { position, lit -> if (position in cross) !lit else lit }
    }

    /** Whether every light of [board] is off. */
    fun allOff(board: Grid<Boolean>): Boolean = board.cells.none { board[it] }
}
