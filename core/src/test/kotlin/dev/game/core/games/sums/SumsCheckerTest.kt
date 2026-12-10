package dev.game.core.games.sums

import dev.game.core.grid.Grid
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SumsCheckerTest {
    private val numbers = Grid.fromRows(listOf(listOf(3, 3), listOf(3, 3)))
    private val rowTargets = listOf(3, 3)
    private val colTargets = listOf(3, 3)

    private fun mask(vararg rows: String): Grid<Boolean> = Grid.fromRows(rows.map { row -> row.map { it == 'x' } })

    private fun solves(on: Grid<Boolean>) = SumsRules.solves(numbers, on, rowTargets, colTargets)

    @Test
    fun `checker accepts the mask that made the targets`() {
        solves(mask("x.", ".x")).shouldBeTrue()
    }

    @Test
    fun `checker accepts another mask matching every target`() {
        solves(mask(".x", "x.")).shouldBeTrue()
    }

    @Test
    fun `checker rejects one cell too many`() {
        solves(mask("xx", ".x")).shouldBeFalse()
    }

    @Test
    fun `checker rejects right rows with wrong columns`() {
        val on = mask("x.", "x.")

        SumsRules.rowSums(numbers, on) shouldBe rowTargets
        solves(on).shouldBeFalse()
    }

    @Test
    fun `checker rejects right columns with wrong rows`() {
        val on = mask("xx", "..")

        SumsRules.colSums(numbers, on) shouldBe colTargets
        solves(on).shouldBeFalse()
    }

    @Test
    fun `sums add negative numbers and leave out cells turned off`() {
        val signed = Grid.fromRows(listOf(listOf(5, -7), listOf(-2, 4)))
        val on = mask("xx", "x.")

        SumsRules.rowSums(signed, on) shouldBe listOf(-2, -2)
        SumsRules.colSums(signed, on) shouldBe listOf(3, -7)
    }
}
