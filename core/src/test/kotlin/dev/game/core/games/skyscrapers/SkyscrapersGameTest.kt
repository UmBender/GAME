package dev.game.core.games.skyscrapers

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SkyscrapersGameTest {
    private val game = SkyscrapersGame()

    private val givens: Grid<Int?> =
        Grid.fromRows(
            listOf(
                listOf(1, 2, 3, 4),
                listOf(2, 1, 4, 3),
                listOf(3, 4, 1, 2),
                listOf(4, 3, null, null),
            ),
        )
    private val clues =
        BorderClues(
            top = listOf(4, 2, 2, 1),
            bottom = listOf(1, 2, 3, 2),
            left = listOf(4, 2, 2, 1),
            right = listOf(1, 2, 3, 3),
        )
    private val start =
        SkyscrapersState(
            givens = givens,
            clues = clues,
            values = givens,
            notes = Grid.of(4, 4) { emptySet() },
        )
    private val open = Cell(3, 2)
    private val last = Cell(3, 3)

    private fun place(
        state: SkyscrapersState,
        cell: Cell,
        digit: Int,
    ) = game.apply(state, SkyscrapersAction.Place(cell, digit))

    private fun note(
        state: SkyscrapersState,
        cell: Cell,
        digit: Int,
    ) = game.apply(state, SkyscrapersAction.Note(cell, digit))

    @Test
    fun `game is a logic game with an exposed size option`() {
        game.info.id shouldBe "skyscrapers"
        game.info.name shouldBe "Arranha-céus"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        val size = game.info.options.single()
        size.id shouldBe "size"
        size.values shouldBe listOf(4, 5, 6)
        size.exposed shouldBe true
        (1..5).map(size.fromLevel) shouldBe listOf(4, 4, 5, 5, 6)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L, mapOf("size" to 4)) }
        shouldThrow<IllegalArgumentException> { game.generate(1, 1L, mapOf("size" to 7)) }
        shouldThrow<IllegalArgumentException> { SkyscrapersGame.givenCount(0, 4) }
        shouldThrow<IllegalArgumentException> { SkyscrapersGame.clueCount(6, 4) }
    }

    @Test
    fun `placing and erasing digits updates grid`() {
        val noted = note(note(start, open, 1), open, 2)
        noted.notes[open] shouldBe setOf(1, 2)
        noted.values[open] shouldBe null
        noted.moves shouldBe 0
        note(noted, open, 1).notes[open] shouldBe setOf(2)

        val state = place(noted, open, 2)
        state.values[open] shouldBe 2
        state.notes[open] shouldBe emptySet()
        state.moves shouldBe 1
        place(state, open, 2) shouldBe state
        note(state, open, 1) shouldBe state
        place(state, open, 1).values[open] shouldBe 1

        val erased = game.apply(state, SkyscrapersAction.Erase(open))
        erased.values[open] shouldBe null
        erased.moves shouldBe 2
        game.apply(erased, SkyscrapersAction.Erase(open)) shouldBe erased

        val noteOnly = note(start, open, 4)
        val clearedNote = game.apply(noteOnly, SkyscrapersAction.Erase(open))
        clearedNote.notes[open] shouldBe emptySet()
        clearedNote.moves shouldBe 0

        shouldThrow<IllegalArgumentException> { place(start, open, 5) }
        shouldThrow<IllegalArgumentException> { place(start, open, 0) }
    }

    @Test
    fun `given cells cannot change`() {
        val given = Cell(0, 0)

        place(start, given, 2) shouldBe start
        note(start, given, 2) shouldBe start
        game.apply(start, SkyscrapersAction.Erase(given)) shouldBe start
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
        val state = game.apply(start, SkyscrapersAction.GiveUp)

        game.outcome(state) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = game.apply(start, SkyscrapersAction.GiveUp)

        shouldThrow<IllegalArgumentException> { place(lost, open, 2) }
    }

    @Test
    fun `record carries size moves and conflicts`() {
        val repeated = place(start, open, 3)
        val state = place(repeated, open, 2)

        game.metrics(state) shouldBe mapOf("Tamanho" to 4, "Jogadas" to 2, "Conflitos" to 1)
    }
}
