package dev.game.core.games.minesweeper

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class MinesGameTest {
    private val game = MinesGame()

    // 4 × 4 with mines at the two right corners; the start (0, 0) opens columns 0 to 2.
    private val board = MinesBoard(4, 4, setOf(Cell(0, 3), Cell(3, 3)))
    private val region = (0..3).flatMap { r -> (0..2).map { Cell(r, it) } }.toSet()
    private val start = MinesState.opening(board, Cell(0, 0), boardOption = 2)

    private fun MinesState.play(vararg actions: MinesAction): MinesState =
        actions.fold(this) { s, a -> game.apply(s, a) }

    @Test
    fun `game is a logic game with a visible board option`() {
        game.info.id shouldBe "minesweeper"
        game.info.name shouldBe "Campo minado"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 1
        val option = game.info.options.single()
        option.id shouldBe MinesGame.BOARD
        option.exposed.shouldBeTrue()
        option.values shouldBe listOf(1, 2, 3)
        option.textOf(3) shouldBe "16 × 30, 99 minas"
        option.fromLevel(1) shouldBe 1
    }

    @Test
    fun `opening a zero opens its region`() {
        val closed = MinesState(board, open = emptySet(), start = Cell(0, 0))

        val after = closed.play(MinesAction.Open(Cell(0, 0)))

        after.open shouldBe region
        start.open shouldBe region
    }

    @Test
    fun `opening a number shows only that cell`() {
        val after = start.play(MinesAction.Open(Cell(1, 3)))

        after.open shouldBe region + Cell(1, 3)
        board.count(Cell(1, 3)) shouldBe 1
    }

    @Test
    fun `opening an open or flagged cell changes nothing`() {
        val flagged = start.play(MinesAction.Flag(Cell(1, 3)))

        start.play(MinesAction.Open(Cell(0, 0))) shouldBe start
        flagged.play(MinesAction.Open(Cell(1, 3))) shouldBe flagged
    }

    @Test
    fun `generate without options uses the small board`() {
        val params = game.generate(level = 1, seed = 7L)

        params.boardOption shouldBe 1
        params shouldBe game.generate(level = 1, seed = 7L, options = mapOf(MinesGame.BOARD to 1))
    }

    @Test
    fun `flag toggles`() {
        start.play(MinesAction.Flag(Cell(1, 3))).flags shouldBe setOf(Cell(1, 3))
        start.play(MinesAction.Flag(Cell(1, 3)), MinesAction.Flag(Cell(1, 3))).flags shouldBe emptySet()
    }

    @Test
    fun `chord opens neighbours when flags match`() {
        val after = start.play(MinesAction.Flag(Cell(0, 3)), MinesAction.Chord(Cell(0, 2)))

        after.open shouldBe region + Cell(1, 3)
        game.outcome(after) shouldBe Outcome.Playing
    }

    @Test
    fun `chord does nothing when flags do not match`() {
        start.play(MinesAction.Chord(Cell(1, 2))) shouldBe start
    }

    @Test
    fun `opening a mine loses`() {
        val after = start.play(MinesAction.Open(Cell(0, 3)))

        game.outcome(after) shouldBe Outcome.Lost
        after.exploded shouldBe Cell(0, 3)
    }

    @Test
    fun `opening every safe cell wins`() {
        val after = start.play(MinesAction.Open(Cell(1, 3)), MinesAction.Open(Cell(2, 3)))

        game.outcome(after) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        game.outcome(start.play(MinesAction.GiveUp)) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = start.play(MinesAction.Open(Cell(0, 3)))

        shouldThrow<IllegalArgumentException> { game.apply(lost, MinesAction.Open(Cell(1, 3))) }
    }

    @Test
    fun `record carries board openings and flags`() {
        val after =
            start.play(MinesAction.Open(Cell(1, 3)), MinesAction.Flag(Cell(0, 3)), MinesAction.Flag(Cell(3, 3)))

        game.metrics(after) shouldBe mapOf("Campo" to 2, "Aberturas" to 1, "Bandeiras" to 2)
    }
}
