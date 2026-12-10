package dev.game.core.games.robots

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class RobotsGameTest {
    private val game = RobotsGame()
    private val open = RobotsBoard(side = 8, wallsRight = emptySet(), wallsBelow = emptySet())
    private val start = listOf(Cell(0, 0), Cell(7, 3))
    private val initial = RobotsState(board = open, start = start, target = Cell(0, 2), par = 2)

    private fun play(vararg actions: RobotsAction): RobotsState = actions.fold(initial, game::apply)

    @Test
    fun `info names a five level logic game without options`() {
        game.info.id shouldBe "sliding_robots"
        game.info.name shouldBe "Robôs deslizantes"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        game.info.options shouldBe emptyList()
    }

    @Test
    fun `level table sets robots and par`() {
        (1..5).map { RobotsGame.levelFor(it) } shouldBe
            listOf(
                RobotsLevel(1, 2..3),
                RobotsLevel(2, 3..4),
                RobotsLevel(2, 5..6),
                RobotsLevel(3, 5..6),
                RobotsLevel(3, 7..8),
            )
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 6, seed = 1) }
    }

    @Test
    fun `target robot on target wins`() {
        game.outcome(initial) shouldBe Outcome.Playing

        val helped = play(RobotsAction.Move(1, Direction.UP))
        game.outcome(helped) shouldBe Outcome.Playing

        val won = game.apply(helped, RobotsAction.Move(0, Direction.RIGHT))
        won.robots shouldBe listOf(Cell(0, 2), Cell(0, 3))
        game.outcome(won) shouldBe Outcome.Won
    }

    @Test
    fun `undo keeps the total move count`() {
        val moved = play(RobotsAction.Move(0, Direction.RIGHT), RobotsAction.Move(0, Direction.DOWN))

        val undone = game.apply(moved, RobotsAction.Undo)
        undone.robots shouldBe listOf(Cell(0, 7), Cell(7, 3))
        undone.history.size shouldBe 1
        undone.moves shouldBe 2

        val restarted = game.apply(moved, RobotsAction.Restart)
        restarted.robots shouldBe start
        restarted.history shouldBe emptyList()
        restarted.moves shouldBe 2

        game.apply(initial, RobotsAction.Undo) shouldBe initial
    }

    @Test
    fun `giving up loses`() {
        game.outcome(play(RobotsAction.GiveUp)) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = play(RobotsAction.GiveUp)
        val won = play(RobotsAction.Move(1, Direction.UP), RobotsAction.Move(0, Direction.RIGHT))
        val actions =
            listOf(
                RobotsAction.Move(0, Direction.DOWN),
                RobotsAction.Undo,
                RobotsAction.Restart,
                RobotsAction.GiveUp,
            )

        for (over in listOf(lost, won)) {
            for (action in actions) {
                shouldThrow<IllegalArgumentException> { game.apply(over, action) }
            }
        }
    }

    @Test
    fun `record carries moves path and par`() {
        val won =
            play(
                RobotsAction.Move(0, Direction.DOWN),
                RobotsAction.Restart,
                RobotsAction.Move(1, Direction.UP),
                RobotsAction.Move(0, Direction.RIGHT),
            )

        game.metrics(won) shouldBe mapOf("Movimentos" to 3, "Caminho" to 2, "Par" to 2)
    }
}
