package dev.game.core.games.latinblocks

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.latin.BlockShape
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LatinBlocksGameTest {
    private val game = LatinBlocksGame()

    private val givens: Grid<Int?> =
        Grid.fromRows(
            listOf(
                listOf(1, 2, 3, 4),
                listOf(3, 4, 1, 2),
                listOf(2, 1, 4, 3),
                listOf(4, 3, null, null),
            ),
        )
    private val start =
        LatinBlocksState(
            blocks = BlockShape(2, 2),
            givens = givens,
            values = givens,
            notes = Grid.of(4, 4) { emptySet() },
        )
    private val open = Cell(3, 2)
    private val last = Cell(3, 3)

    private fun place(
        state: LatinBlocksState,
        cell: Cell,
        digit: Int,
    ) = game.apply(state, LatinBlocksAction.Place(cell, digit))

    private fun note(
        state: LatinBlocksState,
        cell: Cell,
        digit: Int,
    ) = game.apply(state, LatinBlocksAction.Note(cell, digit))

    @Test
    fun `game is a logic game with an exposed size option`() {
        game.info.id shouldBe "latin_blocks"
        game.info.name shouldBe "Quadrado latino"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        val size = game.info.options.single()
        size.id shouldBe "size"
        size.values shouldBe listOf(4, 6, 9)
        size.exposed shouldBe true
        (1..5).map(size.fromLevel) shouldBe listOf(4, 6, 9, 9, 9)
        listOf(4, 6, 9).map(LatinBlocksGame::blocksFor) shouldBe
            listOf(BlockShape(2, 2), BlockShape(2, 3), BlockShape(3, 3))
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L, mapOf("size" to 4)) }
        shouldThrow<IllegalArgumentException> { game.generate(1, 1L, mapOf("size" to 5)) }
    }

    @Test
    fun `digit fills an empty cell`() {
        val noted = note(start, open, 1)

        val state = place(noted, open, 2)

        state.values[open] shouldBe 2
        state.notes[open] shouldBe emptySet()
        state.moves shouldBe 1
        place(state, open, 2) shouldBe state
        place(state, open, 1).values[open] shouldBe 1
        val erased = game.apply(state, LatinBlocksAction.Erase(open))
        erased.values[open] shouldBe null
        erased.moves shouldBe 2
        game.apply(erased, LatinBlocksAction.Erase(open)) shouldBe erased
        shouldThrow<IllegalArgumentException> { place(start, open, 5) }
        shouldThrow<IllegalArgumentException> { place(start, open, 0) }
    }

    @Test
    fun `note mode toggles a pencil mark`() {
        val noted = note(note(start, open, 1), open, 3)

        noted.notes[open] shouldBe setOf(1, 3)
        noted.values[open] shouldBe null
        noted.moves shouldBe 0
        note(noted, open, 1).notes[open] shouldBe setOf(3)
        game.apply(noted, LatinBlocksAction.Erase(open)).notes[open] shouldBe emptySet()
        val filled = place(start, open, 2)
        note(filled, open, 1) shouldBe filled
    }

    @Test
    fun `given cells cannot change`() {
        val given = Cell(0, 0)

        place(start, given, 2) shouldBe start
        note(start, given, 2) shouldBe start
        game.apply(start, LatinBlocksAction.Erase(given)) shouldBe start
    }

    @Test
    fun `valid full grid wins`() {
        val wrong = place(place(start, open, 1), last, 2)

        val right = place(place(start, open, 2), last, 1)

        game.outcome(wrong) shouldBe Outcome.Playing
        game.outcome(right) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        val state = game.apply(start, LatinBlocksAction.GiveUp)

        game.outcome(state) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = game.apply(start, LatinBlocksAction.GiveUp)

        shouldThrow<IllegalArgumentException> { place(lost, open, 2) }
    }

    @Test
    fun `record carries size moves and conflicts`() {
        val repeated = place(start, open, 3)
        val state = place(repeated, open, 2)

        game.metrics(state) shouldBe mapOf("Tamanho" to 4, "Jogadas" to 2, "Conflitos" to 1)
    }
}
