package dev.game.core.games.lamps

import dev.game.core.grid.Cell
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LampsRulesTest {
    @Test
    fun `lamp lights its row and column up to walls`() {
        val board =
            lampsBoard(
                "..#..",
                "L.#..",
                ".....",
                "#....",
            )

        val expected = setOf(Cell(0, 0), Cell(1, 0), Cell(1, 1), Cell(2, 0))
        LampsRules.sight(board, Cell(1, 0)) shouldBe expected
        LampsRules.lit(board) shouldBe expected
        LampsRules.lamps(board) shouldBe setOf(Cell(1, 0))
    }

    @Test
    fun `lamps facing each other conflict`() {
        LampsRules.conflicts(lampsBoard("L..L")) shouldBe setOf(Cell(0, 0), Cell(0, 3))
        LampsRules.conflicts(lampsBoard("L", ".", "L")) shouldBe setOf(Cell(0, 0), Cell(2, 0))
        LampsRules.conflicts(lampsBoard("L#.L")).shouldBeEmpty()
        LampsRules.conflicts(lampsBoard("L", "1", "L")).shouldBeEmpty()
        LampsRules.conflicts(lampsBoard("L.", ".L")).shouldBeEmpty()
    }

    @Test
    fun `walls count the lamps beside them and flag too many`() {
        val board =
            lampsBoard(
                ".L.",
                "L1.",
                "..0",
            )

        LampsRules.adjacentLamps(board, Cell(1, 1)) shouldBe 2
        LampsRules.adjacentLamps(board, Cell(2, 2)) shouldBe 0
        LampsRules.overfilled(board) shouldBe setOf(Cell(1, 1))
        LampsRules.overfilled(lampsBoard("L#L")).shouldBeEmpty()
    }
}
