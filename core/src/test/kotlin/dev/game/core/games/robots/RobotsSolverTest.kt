package dev.game.core.games.robots

import dev.game.core.grid.Cell
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class RobotsSolverTest {
    private val open = RobotsBoard(side = 8, wallsRight = emptySet(), wallsBelow = emptySet())
    private val corner = listOf(Cell(0, 0))

    @Test
    fun `solver finds the minimum on known boards`() {
        val walled = open.copy(wallsRight = setOf(Cell(0, 2)))

        RobotsSolver.solve(open, corner, Cell(0, 0), maxMoves = 8) shouldBe emptyList()
        RobotsSolver.solve(open, corner, Cell(0, 7), maxMoves = 8) shouldBe listOf(RobotMove(0, Direction.RIGHT))
        RobotsSolver.solve(open, corner, Cell(7, 7), maxMoves = 8)?.size shouldBe 2
        RobotsSolver.solve(walled, corner, Cell(7, 2), maxMoves = 8) shouldBe
            listOf(RobotMove(0, Direction.RIGHT), RobotMove(0, Direction.DOWN))
        RobotsSolver.solve(open, corner, Cell(7, 7), maxMoves = 1).shouldBeNull()
        RobotsSolver.solve(open, corner, Cell(3, 3), maxMoves = 8).shouldBeNull()
    }

    @Test
    fun `solver uses a helper robot when needed`() {
        val robots = listOf(Cell(0, 0), Cell(7, 3))

        RobotsSolver.solve(open, corner, Cell(0, 2), maxMoves = 8).shouldBeNull()
        RobotsSolver.solve(open, robots, Cell(0, 2), maxMoves = 8) shouldBe
            listOf(RobotMove(1, Direction.UP), RobotMove(0, Direction.RIGHT))
        RobotsSolver.reachable(open, robots, maxMoves = 2)[Cell(0, 2)]?.size shouldBe 2
    }
}
