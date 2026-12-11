package dev.game.core.latin

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LatinRulesTest {
    private val blocks = BlockShape(2, 2)

    private fun grid(vararg filled: Pair<Cell, Int>): Grid<Int?> {
        val digits = filled.toMap()
        return Grid.of(4, 4) { digits[it] }
    }

    @Test
    fun `conflicts lists repeated digits in rows columns and blocks`() {
        val row = arrayOf(Cell(0, 0) to 1, Cell(0, 3) to 1)
        val column = arrayOf(Cell(0, 1) to 2, Cell(3, 1) to 2)
        val block = arrayOf(Cell(2, 2) to 3, Cell(3, 3) to 3)

        LatinRules.conflicts(grid(*row), blocks) shouldBe setOf(Cell(0, 0), Cell(0, 3))
        LatinRules.conflicts(grid(*column), blocks) shouldBe setOf(Cell(0, 1), Cell(3, 1))
        LatinRules.conflicts(grid(*block), blocks) shouldBe setOf(Cell(2, 2), Cell(3, 3))
        LatinRules.conflicts(grid(*block)) shouldBe emptySet()
        LatinRules.conflicts(grid(Cell(0, 0) to 1, Cell(1, 2) to 1), blocks) shouldBe emptySet()
    }
}
