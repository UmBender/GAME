package dev.game.core.games.sums

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SumsGameTest {
    private val game = SumsGame()

    /** The diagonal of a 2 × 2 board is the only solution. */
    private val start =
        SumsState(
            numbers = Grid.fromRows(listOf(listOf(1, 2), listOf(3, 4))),
            on = Grid.of(2, 2) { true },
            rowTargets = listOf(1, 4),
            colTargets = listOf(1, 4),
        )

    private fun toggle(
        state: SumsState,
        row: Int,
        col: Int,
    ) = game.apply(state, SumsAction.Toggle(Cell(row, col)))

    @Test
    fun `game is a logic game with five levels`() {
        game.info.id shouldBe "sums"
        game.info.name shouldBe "Somas de linha e coluna"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
    }

    @Test
    fun `levels grow in side and range with negatives in the last two`() {
        (1..5).map(SumsGame::levelFor) shouldBe
            listOf(
                SumsLevel(side = 4, maxNumber = 9, negatives = false),
                SumsLevel(side = 5, maxNumber = 9, negatives = false),
                SumsLevel(side = 5, maxNumber = 19, negatives = false),
                SumsLevel(side = 6, maxNumber = 19, negatives = true),
                SumsLevel(side = 7, maxNumber = 19, negatives = true),
            )
    }

    @Test
    fun `toggle turns a cell off and on again and counts both`() {
        val off = toggle(start, 0, 1)
        off.on[Cell(0, 1)].shouldBeFalse()
        off.toggles shouldBe 1

        val back = toggle(off, 0, 1)
        back.on[Cell(0, 1)].shouldBeTrue()
        back.toggles shouldBe 2
        game.outcome(back) shouldBe Outcome.Playing
    }

    @Test
    fun `match is won once every row and column matches`() {
        val one = toggle(start, 0, 1)
        game.outcome(one) shouldBe Outcome.Playing

        game.outcome(toggle(one, 1, 0)) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses the match`() {
        game.outcome(game.apply(start, SumsAction.GiveUp)) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is an error`() {
        val over = game.apply(start, SumsAction.GiveUp)

        shouldThrow<IllegalArgumentException> { toggle(over, 0, 0) }
    }

    @Test
    fun `record carries toggles`() {
        val state = game.apply(toggle(start, 0, 0), SumsAction.GiveUp)

        game.metrics(state) shouldBe mapOf("Lado" to 2, "Toques" to 1)
    }
}
