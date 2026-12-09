package dev.game.core.games.sliding

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SlidingRulesTest {
    /** A board from rows of numbers, `0` being the empty cell. */
    private fun board(vararg rows: List<Int>): Grid<Int> = Grid.fromRows(rows.toList())

    private val solved = board(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 0))

    @Test
    fun `tap on a neighbor slides one tile`() {
        val after = SlidingRules.slide(solved, Cell(2, 1))

        after shouldBe board(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 0, 8))
        SlidingRules.empty(after) shouldBe Cell(2, 1)
    }

    @Test
    fun `tap two cells away slides two tiles`() {
        val after = SlidingRules.slide(solved, Cell(2, 0))

        after shouldBe board(listOf(1, 2, 3), listOf(4, 5, 6), listOf(0, 7, 8))
    }

    @Test
    fun `tap in the same column slides tiles vertically`() {
        val after = SlidingRules.slide(solved, Cell(0, 2))

        after shouldBe board(listOf(1, 2, 0), listOf(4, 5, 3), listOf(7, 8, 6))
    }

    @Test
    fun `tap on a diagonal or on the empty cell changes nothing`() {
        SlidingRules.slide(solved, Cell(1, 1)) shouldBe solved
        SlidingRules.slide(solved, Cell(0, 0)) shouldBe solved
        SlidingRules.slide(solved, Cell(2, 2)) shouldBe solved
    }

    @Test
    fun `tap outside the board fails`() {
        shouldThrow<IllegalArgumentException> { SlidingRules.slide(solved, Cell(3, 0)) }
        shouldThrow<IllegalArgumentException> { SlidingRules.slide(solved, Cell(0, -1)) }
    }

    @Test
    fun `solved board is in row order with the empty cell last`() {
        SlidingRules.solved(3) shouldBe solved
        SlidingRules.solved(2) shouldBe board(listOf(1, 2), listOf(3, 0))
        SlidingRules.isSolved(solved).shouldBeTrue()
        SlidingRules.isSolved(SlidingRules.slide(solved, Cell(2, 1))).shouldBeFalse()
        SlidingRules.empty(solved) shouldBe Cell(2, 2)
    }

    @Test
    fun `swapping two tiles breaks solvability`() {
        val reachable = board(listOf(1, 2, 3), listOf(4, 0, 6), listOf(7, 5, 8))
        val swapped = board(listOf(2, 1, 3), listOf(4, 5, 6), listOf(7, 8, 0))

        SlidingRules.isSolvable(solved).shouldBeTrue()
        SlidingRules.isSolvable(reachable).shouldBeTrue()
        SlidingRules.isSolvable(SlidingRules.slide(solved, Cell(0, 2))).shouldBeTrue()
        SlidingRules.isSolvable(swapped).shouldBeFalse()
        SlidingRules.isSolvable(board(listOf(1, 2), listOf(0, 3))).shouldBeTrue()
        SlidingRules.isSolvable(board(listOf(2, 1), listOf(3, 0))).shouldBeFalse()
    }
}
