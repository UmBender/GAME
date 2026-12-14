package dev.game.core.games.inequalities

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class InequalitiesCheckerTest {
    private fun grid(vararg rows: String): Grid<Int?> =
        Grid.fromRows(rows.map { row -> row.map { it.digitToIntOrNull() } })

    private val givens = grid("1...", "....", "....", "....")
    private val clues =
        listOf(
            InequalityClue(smaller = Cell(0, 0), larger = Cell(0, 1)),
            InequalityClue(smaller = Cell(1, 1), larger = Cell(1, 0)),
        )

    @Test
    fun `checker accepts any valid completion`() {
        val completions =
            listOf(
                grid("1234", "3142", "2413", "4321"),
                grid("1324", "4231", "2143", "3412"),
            )

        completions.forEach { InequalitiesRules.solves(givens, it, clues) shouldBe true }
    }

    @Test
    fun `checker rejects latin and inequality violations`() {
        val valid = grid("1324", "4231", "2143", "3412")
        val horizontalLessViolated = InequalityClue(smaller = Cell(0, 1), larger = Cell(0, 2))
        val horizontalGreaterViolated = InequalityClue(smaller = Cell(0, 3), larger = Cell(0, 2))
        val verticalUpViolated = InequalityClue(smaller = Cell(1, 0), larger = Cell(2, 0))
        val verticalDownViolated = InequalityClue(smaller = Cell(3, 0), larger = Cell(2, 0))

        InequalitiesRules.solves(givens, valid, listOf(horizontalLessViolated)) shouldBe false
        InequalitiesRules.solves(givens, valid, listOf(horizontalGreaterViolated)) shouldBe false
        InequalitiesRules.solves(givens, valid, listOf(verticalUpViolated)) shouldBe false
        InequalitiesRules.solves(givens, valid, listOf(verticalDownViolated)) shouldBe false

        val equal = grid("11..", "....", "....", "....")
        val lessClue = InequalityClue(smaller = Cell(0, 0), larger = Cell(0, 1))
        InequalitiesRules.violatedClues(equal, listOf(lessClue)) shouldBe listOf(lessClue)

        val partialOpen = grid("3...", "....", "....", "....")
        InequalitiesRules.violatedClues(partialOpen, listOf(lessClue)) shouldBe emptyList()

        val misses =
            mapOf(
                "repeated in a row" to grid("1232", "3144", "2413", "4321"),
                "repeated in a column" to grid("1234", "3142", "3412", "4221"),
                "incomplete" to grid("1234", "3142", "2413", "432."),
                "given changed" to grid("2314", "4132", "1243", "3421"),
                "digit out of range" to grid("1234", "3142", "2413", "4351"),
            )

        misses.forEach { (miss, values) ->
            withClue(miss) { InequalitiesRules.solves(givens, values, clues) shouldBe false }
        }
    }
}
