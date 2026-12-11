package dev.game.core.games.minesweeper

import dev.game.core.grid.Cell
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class MinesSolverTest {
    private fun allSafe(board: MinesBoard): Set<Cell> =
        (0 until board.rows)
            .flatMap { r ->
                (0 until board.cols).map { Cell(r, it) }
            }.filter { it !in board.mines }
            .toSet()

    @Test
    fun `solver applies the single cell rule`() {
        val board = MinesBoard(2, 3, setOf(Cell(0, 0)))
        val open = setOf(Cell(0, 1), Cell(1, 0), Cell(1, 1), Cell(1, 2))

        MinesSolver.solve(board, open) shouldBe allSafe(board)
    }

    @Test
    fun `solver applies the subset rule`() {
        val board = MinesBoard(2, 3, setOf(Cell(0, 0), Cell(0, 2)))
        val open = setOf(Cell(1, 0), Cell(1, 1), Cell(1, 2))

        MinesSolver.solve(board, open) shouldBe allSafe(board)
    }

    @Test
    fun `solver applies the total mine count`() {
        val board = MinesBoard(3, 3, setOf(Cell(0, 1), Cell(1, 0), Cell(1, 1)))

        MinesSolver.solve(board, setOf(Cell(0, 0))) shouldBe allSafe(board)
    }

    @Test
    fun `solver stops on a board that needs a guess`() {
        val board = MinesBoard(2, 2, setOf(Cell(0, 0)))
        val open = setOf(Cell(0, 1), Cell(1, 0))

        MinesSolver.solve(board, open) shouldBe open
    }
}
