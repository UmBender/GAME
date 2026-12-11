package dev.game.core.games.cages

import dev.game.core.grid.Cell
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CageCheckerTest {
    private data class Case(
        val op: CageOp?,
        val target: Int,
        val values: List<Int>,
    )

    private fun meets(case: Case): Boolean {
        val cells = List(case.values.size) { Cell(0, it) }.toSet()
        return CageChecker.meets(Cage(cells, case.op, case.target), case.values)
    }

    @Test
    fun `cage anchor is its first cell in reading order`() {
        val cage = Cage(setOf(Cell(2, 0), Cell(1, 2), Cell(1, 1), Cell(2, 1)), CageOp.ADD, 10)

        cage.anchor shouldBe Cell(1, 1)
    }

    @Test
    fun `cage accepts values reaching its target`() {
        val cases =
            listOf(
                Case(CageOp.ADD, 6, listOf(1, 2, 3)),
                Case(CageOp.ADD, 6, listOf(3, 1, 2)),
                Case(CageOp.ADD, 5, listOf(4, 1)),
                Case(CageOp.SUBTRACT, 3, listOf(4, 1)),
                Case(CageOp.SUBTRACT, 3, listOf(1, 4)),
                Case(CageOp.MULTIPLY, 12, listOf(3, 4, 1)),
                Case(CageOp.MULTIPLY, 5, listOf(1, 5)),
                Case(CageOp.DIVIDE, 3, listOf(6, 2)),
                Case(CageOp.DIVIDE, 3, listOf(2, 6)),
                Case(null, 4, listOf(4)),
            )

        cases.forEach { withClue(it) { meets(it) shouldBe true } }
    }

    @Test
    fun `cage rejects near misses`() {
        val cases =
            listOf(
                Case(CageOp.ADD, 6, listOf(1, 2, 4)),
                Case(CageOp.ADD, 6, listOf(1, 2, 2)),
                Case(CageOp.SUBTRACT, 3, listOf(4, 2)),
                Case(CageOp.SUBTRACT, 3, listOf(1, 2)),
                Case(CageOp.MULTIPLY, 12, listOf(3, 4, 2)),
                Case(CageOp.DIVIDE, 2, listOf(5, 2)),
                Case(CageOp.DIVIDE, 2, listOf(2, 5)),
                Case(CageOp.DIVIDE, 3, listOf(6, 3)),
                Case(null, 4, listOf(3)),
            )

        cases.forEach { withClue(it) { meets(it) shouldBe false } }
    }
}
