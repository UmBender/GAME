package dev.game.core.games.cornerqueen

import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CornerQueenRulesTest {
    @Test
    fun `valid moves go left down or diagonal toward the corner`() {
        val from = QueenPos(3, 2)

        CornerQueenRules.isValidMove(from, QueenPos(0, 2)) shouldBe true
        CornerQueenRules.isValidMove(from, QueenPos(3, 0)) shouldBe true
        CornerQueenRules.isValidMove(from, QueenPos(1, 0)) shouldBe true

        CornerQueenRules.isValidMove(from, from) shouldBe false
        CornerQueenRules.isValidMove(from, QueenPos(4, 2)) shouldBe false
        CornerQueenRules.isValidMove(from, QueenPos(3, 3)) shouldBe false
        CornerQueenRules.isValidMove(from, QueenPos(2, 1).let { QueenPos(1, 1) }) shouldBe false
        CornerQueenRules.isValidMove(from, QueenPos(2, 3)) shouldBe false
    }

    @Test
    fun `reachable moves list every square in the three directions`() {
        CornerQueenRules.reachableMoves(QueenPos(2, 2)) shouldContainExactlyInAnyOrder
            listOf(
                QueenPos(1, 2),
                QueenPos(0, 2),
                QueenPos(2, 1),
                QueenPos(2, 0),
                QueenPos(1, 1),
                QueenPos(0, 0),
            )
        CornerQueenRules.reachableMoves(QueenPos(0, 0)) shouldBe emptyList()
    }

    @Test
    fun `queen position maps to and from grid cells`() {
        QueenPos(0, 0).toCell(side = 8) shouldBe Cell(row = 7, col = 0)
        QueenPos(7, 7).toCell(side = 8) shouldBe Cell(row = 0, col = 7)
        QueenPos(2, 5).toCell(side = 8) shouldBe Cell(row = 2, col = 2)

        QueenPos.fromCell(Cell(row = 7, col = 0), side = 8) shouldBe QueenPos(0, 0)
        QueenPos.fromCell(Cell(row = 0, col = 7), side = 8) shouldBe QueenPos(7, 7)

        shouldThrow<IllegalArgumentException> { QueenPos(8, 0).toCell(side = 8) }
        shouldThrow<IllegalArgumentException> { QueenPos(0, 8).toCell(side = 8) }
        shouldThrow<IllegalArgumentException> { QueenPos.fromCell(Cell(row = -1, col = 0), side = 8) }
        shouldThrow<IllegalArgumentException> { QueenPos.fromCell(Cell(row = 0, col = 8), side = 8) }
        shouldThrow<IllegalArgumentException> { QueenPos.fromCell(Cell(row = 0, col = 0), side = 0) }
    }
}
