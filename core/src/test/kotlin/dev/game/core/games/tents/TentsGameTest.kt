package dev.game.core.games.tents

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class TentsGameTest {
    private val game = TentsGame()

    private val treeA = Cell(0, 1)
    private val treeB = Cell(2, 1)
    private val tentA = Cell(0, 0)
    private val tentB = Cell(2, 2)
    private val other = Cell(1, 3)

    private val start =
        TentsState(
            trees = Grid.of(4, 4) { it == treeA || it == treeB },
            marks = Grid.of(4, 4) { CellMark.EMPTY },
            rowTargets = listOf(1, 0, 1, 0),
            colTargets = listOf(1, 0, 1, 0),
        )

    private fun tap(
        state: TentsState,
        cell: Cell,
    ) = game.apply(state, TentsAction.Tap(cell))

    @Test
    fun `game is a logic game with an exposed side option`() {
        game.info.id shouldBe "tents"
        game.info.name shouldBe "Barracas e árvores"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        val side = game.info.options.single()
        side.id shouldBe "side"
        side.values shouldBe listOf(6, 8, 10)
        side.exposed shouldBe true
        (1..5).map(side.fromLevel) shouldBe listOf(6, 6, 8, 8, 10)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L, mapOf("side" to 6)) }
        shouldThrow<IllegalArgumentException> { game.generate(1, 1L, mapOf("side" to 7)) }
        shouldThrow<IllegalArgumentException> { TentsGame.targetTents(0, 6) }
        shouldThrow<IllegalArgumentException> { TentsGame.clueCount(6, 6) }
    }

    @Test
    fun `tapping empty cell cycles tent and grass`() {
        val asTent = tap(start, other)
        asTent.marks[other] shouldBe CellMark.TENT
        asTent.moves shouldBe 1

        val asGrass = tap(asTent, other)
        asGrass.marks[other] shouldBe CellMark.GRASS
        asGrass.moves shouldBe 2

        val backEmpty = tap(asGrass, other)
        backEmpty.marks[other] shouldBe CellMark.EMPTY
        backEmpty.moves shouldBe 3
    }

    @Test
    fun `tapping a tree does nothing`() {
        val after = tap(start, treeA)

        after shouldBe start
        after.marks[treeA] shouldBe CellMark.EMPTY
        after.moves shouldBe 0
    }

    @Test
    fun `valid placement wins`() {
        val partial = tap(start, tentA)
        game.outcome(partial) shouldBe Outcome.Playing

        val won = tap(partial, tentB)
        game.outcome(won) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        val lost = game.apply(start, TentsAction.GiveUp)

        game.outcome(lost) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = game.apply(start, TentsAction.GiveUp)

        shouldThrow<IllegalArgumentException> { tap(lost, other) }
    }

    @Test
    fun `record carries side moves and tents`() {
        val oneTent = tap(start, tentA)
        val grassAndTent = tap(tap(oneTent, other), other)

        start.treeCount shouldBe 2
        game.metrics(grassAndTent) shouldBe mapOf("Lado" to 4, "Jogadas" to 3, "Barracas" to 1)
    }

    @Test
    fun `state rejects mismatched dimensions`() {
        shouldThrow<IllegalArgumentException> {
            TentsState(
                trees = Grid.of(4, 4) { false },
                marks = Grid.of(3, 3) { CellMark.EMPTY },
                rowTargets = listOf(null, null, null, null),
                colTargets = listOf(null, null, null, null),
            )
        }
    }
}
