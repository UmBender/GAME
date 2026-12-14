package dev.game.core.games.arearect

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class AreaRectGameTest {
    private val game = AreaRectGame()

    private val simpleClues =
        Grid.of(4, 4) { cell ->
            when (cell) {
                Cell(0, 0) -> 4
                Cell(1, 2) -> 4
                Cell(2, 0) -> 4
                Cell(3, 2) -> 4
                else -> null
            }
        }
    private val start = AreaRectState(clues = simpleClues)

    @Test
    fun `game is a logic game with an exposed side option`() {
        game.info.id shouldBe "area_rectangles"
        game.info.name shouldBe "Retângulos de área"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        val side = game.info.options.single()
        side.id shouldBe "side"
        side.values shouldBe listOf(5, 6, 7, 8)
        side.exposed shouldBe true
        (1..5).map(side.fromLevel) shouldBe listOf(5, 5, 6, 7, 8)
    }

    @Test
    fun `generate rejects a level or side outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L, mapOf("side" to 5)) }
        shouldThrow<IllegalArgumentException> { game.generate(1, 1L, mapOf("side" to 4)) }
        shouldThrow<IllegalArgumentException> { game.generate(1, 1L, mapOf("side" to 9)) }
        shouldThrow<IllegalArgumentException> { AreaRectGame.maxAreaForLevel(0) }
        shouldThrow<IllegalArgumentException> { AreaRectGame.maxAreaForLevel(6) }
    }

    @Test
    fun `adding a rectangle records it on the board`() {
        val after = game.apply(start, AreaRectAction.Place(Cell(1, 1), Cell(0, 0)))

        after.rectangles shouldBe listOf(Rect(0, 0, 1, 1))
        after.moves shouldBe 1
        after.rectangleCount shouldBe 1
    }

    @Test
    fun `adding an overlapping rectangle replaces overlapped ones`() {
        val first = game.apply(start, AreaRectAction.Place(Cell(0, 0), Cell(1, 1)))
        val second = game.apply(first, AreaRectAction.Place(Cell(2, 0), Cell(3, 1)))
        val replacing = game.apply(second, AreaRectAction.Place(Cell(1, 0), Cell(2, 1)))

        replacing.rectangles shouldBe listOf(Rect(1, 0, 2, 1))
        replacing.moves shouldBe 3
    }

    @Test
    fun `removing or undoing clears the rectangle`() {
        val withTwo =
            game.apply(
                game.apply(start, AreaRectAction.Place(Cell(0, 0), Cell(1, 1))),
                AreaRectAction.Place(Cell(0, 2), Cell(1, 3)),
            )

        val afterRemove = game.apply(withTwo, AreaRectAction.Remove(Cell(1, 0)))
        afterRemove.rectangles shouldBe listOf(Rect(0, 2, 1, 3))
        afterRemove.moves shouldBe 3

        val afterMiss = game.apply(afterRemove, AreaRectAction.Remove(Cell(3, 3)))
        afterMiss shouldBe afterRemove

        val afterUndo = game.apply(afterRemove, AreaRectAction.Undo)
        afterUndo.rectangles shouldBe emptyList()
        afterUndo.moves shouldBe 4

        val afterEmptyUndo = game.apply(afterUndo, AreaRectAction.Undo)
        afterEmptyUndo shouldBe afterUndo
    }

    @Test
    fun `valid full partition wins`() {
        val rects =
            listOf(
                Cell(0, 0) to Cell(1, 1),
                Cell(0, 2) to Cell(1, 3),
                Cell(2, 0) to Cell(3, 1),
                Cell(2, 2) to Cell(3, 3),
            )
        val partial =
            rects.dropLast(1).fold(start) { state, (a, b) ->
                game.apply(state, AreaRectAction.Place(a, b))
            }
        game.outcome(partial) shouldBe Outcome.Playing

        val won = game.apply(partial, AreaRectAction.Place(rects.last().first, rects.last().second))
        game.outcome(won) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        val lost = game.apply(start, AreaRectAction.GiveUp)

        game.outcome(lost) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = game.apply(start, AreaRectAction.GiveUp)

        shouldThrow<IllegalArgumentException> { game.apply(lost, AreaRectAction.Undo) }
        shouldThrow<IllegalArgumentException> { game.apply(lost, AreaRectAction.Place(Cell(0, 0), Cell(1, 1))) }
    }

    @Test
    fun `record carries side moves and rectangles`() {
        val oneRect = game.apply(start, AreaRectAction.Place(Cell(0, 0), Cell(1, 1)))
        val twoRects = game.apply(oneRect, AreaRectAction.Place(Cell(0, 2), Cell(1, 3)))

        game.metrics(twoRects) shouldBe mapOf("Lado" to 4, "Jogadas" to 2, "Retângulos" to 2)
    }
}
