package dev.game.core.games.robots

import dev.game.core.grid.Cell
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class RobotsRulesTest {
    private val open = RobotsBoard(side = 8, wallsRight = emptySet(), wallsBelow = emptySet())
    private val walled =
        RobotsBoard(side = 8, wallsRight = setOf(Cell(0, 4)), wallsBelow = setOf(Cell(4, 0)))

    private fun slide(
        board: RobotsBoard,
        from: Cell,
        direction: Direction,
    ): Cell = RobotsRules.slide(board, listOf(from), 0, direction)

    @Test
    fun `robot slides until a wall`() {
        slide(walled, Cell(0, 0), Direction.RIGHT) shouldBe Cell(0, 4)
        slide(walled, Cell(0, 7), Direction.LEFT) shouldBe Cell(0, 5)
        slide(walled, Cell(0, 0), Direction.DOWN) shouldBe Cell(4, 0)
        slide(walled, Cell(7, 0), Direction.UP) shouldBe Cell(5, 0)
    }

    @Test
    fun `robot stops next to another robot`() {
        val robots = listOf(Cell(3, 3), Cell(3, 6), Cell(3, 1), Cell(0, 3), Cell(6, 3))

        RobotsRules.slide(open, robots, 0, Direction.RIGHT) shouldBe Cell(3, 5)
        RobotsRules.slide(open, robots, 0, Direction.LEFT) shouldBe Cell(3, 2)
        RobotsRules.slide(open, robots, 0, Direction.UP) shouldBe Cell(1, 3)
        RobotsRules.slide(open, robots, 0, Direction.DOWN) shouldBe Cell(5, 3)
    }

    @Test
    fun `robot stops at the edge`() {
        slide(open, Cell(3, 3), Direction.UP) shouldBe Cell(0, 3)
        slide(open, Cell(3, 3), Direction.DOWN) shouldBe Cell(7, 3)
        slide(open, Cell(3, 3), Direction.LEFT) shouldBe Cell(3, 0)
        slide(open, Cell(3, 3), Direction.RIGHT) shouldBe Cell(3, 7)
    }

    @Test
    fun `blocked move does not count`() {
        val state =
            RobotsState(board = walled, start = listOf(Cell(0, 4), Cell(1, 4)), target = Cell(7, 7), par = 2)
        val game = RobotsGame()

        slide(walled, Cell(0, 4), Direction.RIGHT) shouldBe Cell(0, 4)
        game.apply(state, RobotsAction.Move(0, Direction.RIGHT)) shouldBe state
        game.apply(state, RobotsAction.Move(0, Direction.UP)) shouldBe state
        game.apply(state, RobotsAction.Move(0, Direction.DOWN)) shouldBe state
    }
}
