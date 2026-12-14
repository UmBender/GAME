package dev.game.core.games.arearect

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class AreaRectCheckerTest {
    private fun cluesGrid(
        side: Int,
        vararg clues: Pair<Cell, Int>,
    ): Grid<Int?> {
        val map = clues.toMap()
        return Grid.of(side, side) { map[it] }
    }

    @Test
    fun `checker accepts any valid partition`() {
        // Two 2x4 halves each allow either two 1x4 rows or two 2x2 squares with the same clues.
        val clues =
            cluesGrid(
                4,
                Cell(0, 1) to 4,
                Cell(1, 2) to 4,
                Cell(2, 1) to 4,
                Cell(3, 2) to 4,
            )
        val horizontalPartition =
            listOf(
                Rect(0, 0, 0, 3),
                Rect(1, 0, 1, 3),
                Rect(2, 0, 2, 3),
                Rect(3, 0, 3, 3),
            )
        val squarePartition =
            listOf(
                Rect(0, 0, 1, 1),
                Rect(0, 2, 1, 3),
                Rect(2, 0, 3, 1),
                Rect(2, 2, 3, 3),
            )

        AreaRectRules.solves(clues, horizontalPartition) shouldBe true
        AreaRectRules.solves(clues, squarePartition) shouldBe true
        horizontalPartition.all { AreaRectRules.isValidRectangle(it, clues) } shouldBe true
        squarePartition.all { AreaRectRules.isValidRectangle(it, clues) } shouldBe true
    }

    @Test
    fun `checker rejects wrong area overlap and missing cells`() {
        val clues =
            cluesGrid(
                4,
                Cell(0, 1) to 4,
                Cell(1, 2) to 4,
                Cell(2, 1) to 4,
                Cell(3, 2) to 4,
            )

        withClue("wrong area") {
            val bad = Rect(0, 0, 0, 2)
            AreaRectRules.isValidRectangle(bad, clues) shouldBe false
            AreaRectRules.solves(
                clues,
                listOf(bad, Rect(1, 0, 1, 3), Rect(2, 0, 2, 3), Rect(3, 0, 3, 3)),
            ) shouldBe false
        }

        withClue("two clues in one rectangle") {
            val twoClues = Rect(0, 0, 1, 3)
            AreaRectRules.isValidRectangle(twoClues, clues) shouldBe false
            AreaRectRules.solves(clues, listOf(twoClues, Rect(2, 0, 2, 3), Rect(3, 0, 3, 3))) shouldBe false
        }

        withClue("rectangle without any clue") {
            val noClue = Rect(0, 0, 1, 0)
            AreaRectRules.isValidRectangle(noClue, clues) shouldBe false
        }

        withClue("overlapping rectangles") {
            val overlap =
                listOf(
                    Rect(0, 0, 1, 2),
                    Rect(0, 2, 1, 3),
                    Rect(2, 0, 3, 1),
                    Rect(2, 2, 3, 3),
                )
            AreaRectRules.solves(clues, overlap) shouldBe false
        }

        withClue("incomplete coverage") {
            val missing =
                listOf(
                    Rect(0, 0, 0, 3),
                    Rect(1, 0, 1, 3),
                    Rect(2, 0, 2, 3),
                )
            AreaRectRules.solves(clues, missing) shouldBe false
        }

        withClue("rectangle outside grid") {
            val outside = Rect(0, 0, 0, 4)
            AreaRectRules.isInside(outside, 4, 4) shouldBe false
            AreaRectRules.isValidRectangle(outside, clues) shouldBe false
            AreaRectRules.solves(clues, listOf(outside)) shouldBe false
        }
    }
}
