package dev.game.core.games.lightsout

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LightsOutRulesTest {
    /** A board from rows of `#` (lit) and `.` (off). */
    private fun board(vararg rows: String): Grid<Boolean> = Grid.fromRows(rows.map { row -> row.map { it == '#' } })

    private val dark = board("....", "....", "....")

    @Test
    fun `tap on a corner toggles it and two neighbors`() {
        LightsOutRules.tap(dark, Cell(0, 0)) shouldBe board("##..", "#...", "....")
        LightsOutRules.tap(dark, Cell(2, 3)) shouldBe board("....", "...#", "..##")
    }

    @Test
    fun `tap on an edge toggles it and three neighbors`() {
        LightsOutRules.tap(dark, Cell(0, 1)) shouldBe board("###.", ".#..", "....")
        LightsOutRules.tap(dark, Cell(1, 3)) shouldBe board("...#", "..##", "...#")
    }

    @Test
    fun `tap in the center toggles it and four neighbors`() {
        LightsOutRules.tap(dark, Cell(1, 1)) shouldBe board(".#..", "###.", ".#..")

        val mixed = board("#.#.", "#.##", ".##.")
        LightsOutRules.tap(mixed, Cell(1, 2)) shouldBe board("#...", "##..", ".#..")
    }

    @Test
    fun `tap outside the board fails`() {
        shouldThrow<IllegalArgumentException> { LightsOutRules.tap(dark, Cell(3, 0)) }
        shouldThrow<IllegalArgumentException> { LightsOutRules.tap(dark, Cell(0, -1)) }
    }

    @Test
    fun `all off tells whether every light is off`() {
        LightsOutRules.allOff(dark).shouldBeTrue()
        LightsOutRules.allOff(board(".")).shouldBeTrue()
        LightsOutRules.allOff(board("....", "....", "...#")).shouldBeFalse()
        LightsOutRules.allOff(board("#")).shouldBeFalse()
    }
}
