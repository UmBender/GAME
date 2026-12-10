package dev.game.core.games.cages

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** A hand-made 4 × 4 board of horizontal pairs, which has more than one solution. */
internal object CagesFixtures {
    val cages: List<Cage> =
        listOf(
            pair(0, 0, CageOp.DIVIDE, 2),
            pair(0, 2, CageOp.SUBTRACT, 1),
            pair(1, 0, CageOp.MULTIPLY, 2),
            pair(1, 2, CageOp.ADD, 7),
            pair(2, 0, CageOp.ADD, 7),
            pair(2, 2, CageOp.DIVIDE, 2),
            pair(3, 0, CageOp.SUBTRACT, 1),
            pair(3, 2, CageOp.MULTIPLY, 2),
        )

    val answer: Grid<Int?> = grid("1234", "2143", "3412", "4321")

    /** The answer with the first two cells of the first two rows swapped. */
    val otherSolution: Grid<Int?> = grid("2134", "1243", "3412", "4321")

    /** Rows of digits; `.` is an empty cell. */
    fun grid(vararg rows: String): Grid<Int?> = Grid.fromRows(rows.map { row -> row.map { it.digitToIntOrNull() } })

    private fun pair(
        row: Int,
        col: Int,
        op: CageOp,
        target: Int,
    ) = Cage(setOf(Cell(row, col), Cell(row, col + 1)), op, target)
}
