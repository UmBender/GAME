package dev.game.core.games.latinblocks

import dev.game.core.grid.Grid
import dev.game.core.latin.BlockShape
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LatinBlocksCheckerTest {
    private val blocks = BlockShape(2, 2)

    /** A 4 × 4 grid from one string per row, with "." for an empty cell. */
    private fun grid(vararg rows: String): Grid<Int?> =
        Grid.fromRows(rows.map { row -> row.map { it.digitToIntOrNull() } })

    private val givens = grid("1...", "....", "....", "....")

    @Test
    fun `checker accepts any valid completion`() {
        val completions =
            listOf(
                grid("1234", "3412", "2143", "4321"),
                grid("1324", "2413", "3142", "4231"),
            )

        completions.forEach { LatinBlocksRules.solves(givens, it, blocks) shouldBe true }
    }

    @Test
    fun `checker rejects near misses`() {
        val misses =
            mapOf(
                "repeated in a row only" to grid("1232", "3414", "2143", "4321"),
                "repeated in a column only" to grid("1234", "3412", "1243", "4321"),
                "repeated in a block only" to grid("1234", "2341", "3412", "4123"),
                "incomplete" to grid("1234", "3412", "2143", "432."),
                "given changed" to grid("2143", "3412", "1234", "4321"),
                "digit out of range" to grid("1234", "3412", "2143", "4351"),
            )

        misses.forEach { (miss, values) ->
            withClue(miss) { LatinBlocksRules.solves(givens, values, blocks) shouldBe false }
        }
    }
}
