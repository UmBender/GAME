package dev.game.core.games.nonogram

import dev.game.core.grid.Grid
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NonogramCheckerTest {
    private fun grid(vararg rows: String) = Grid.fromRows(rows.map(::line))

    /** Two diagonals share every clue, so the answer is only one of the solutions. */
    private val answer = grid("#..", ".#.", "..#")
    private val rowClues = NonogramRules.rowClues(answer)
    private val colClues = NonogramRules.colClues(answer)

    private fun solves(marks: Grid<Mark>) = NonogramRules.solves(marks, rowClues, colClues)

    @Test
    fun `checker accepts any grid matching the clues`() {
        solves(answer) shouldBe true
        solves(grid("..#", ".#.", "#..")) shouldBe true
        solves(grid(".#.", "#..", "..#")) shouldBe true
        solves(grid("#xx", "x#.", ".x#")) shouldBe true
    }

    @Test
    fun `checker rejects near misses`() {
        solves(grid("##.", ".#.", "..#")) shouldBe false
        solves(grid("#..", ".#.", "...")) shouldBe false
        solves(grid("#..", "#..", "..#")) shouldBe false

        // The right runs in the wrong order.
        val ordered = grid("##.#", "....")
        val reversed = grid("#.##", "....")
        NonogramRules.solves(
            reversed,
            NonogramRules.rowClues(ordered),
            NonogramRules.colClues(reversed),
        ) shouldBe false
    }
}
