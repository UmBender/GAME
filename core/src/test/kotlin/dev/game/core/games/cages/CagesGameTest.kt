package dev.game.core.games.cages

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.games.cages.CagesFixtures.cages
import dev.game.core.games.cages.CagesFixtures.otherSolution
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CagesGameTest {
    private val game = CagesGame()

    private val start =
        CagesState(
            cages = cages,
            values = Grid.of(4, 4) { null },
            notes = Grid.of(4, 4) { emptySet() },
        )
    private val corner = Cell(0, 0)

    private fun place(
        state: CagesState,
        cell: Cell,
        digit: Int,
    ) = game.apply(state, CagesAction.Place(cell, digit))

    private fun note(
        state: CagesState,
        cell: Cell,
        digit: Int,
    ) = game.apply(state, CagesAction.Note(cell, digit))

    private fun fill(values: Grid<Int?>) =
        values.cells.fold(start) { state, cell -> place(state, cell, values[cell]!!) }

    @Test
    fun `game is a logic game with an exposed size option`() {
        game.info.id shouldBe "cages"
        game.info.name shouldBe "Gaiolas aritméticas"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        val size = game.info.options.single()
        size.id shouldBe "size"
        size.values shouldBe listOf(4, 5, 6, 7)
        size.exposed shouldBe true
        (1..5).map(size.fromLevel) shouldBe listOf(4, 4, 5, 6, 6)
        (1..5).map { game.generate(it, seed = 1L).solution.rows } shouldBe listOf(4, 4, 5, 6, 6)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, seed = 1L) }
    }

    @Test
    fun `place note and erase change the cell`() {
        val noted = note(note(start, corner, 3), corner, 1)
        noted.notes[corner] shouldBe setOf(1, 3)
        note(noted, corner, 3).notes[corner] shouldBe setOf(1)

        val placed = place(noted, corner, 2)
        placed.values[corner] shouldBe 2
        placed.notes[corner] shouldBe emptySet()
        placed.moves shouldBe 1
        note(placed, corner, 4) shouldBe placed

        val erased = game.apply(placed, CagesAction.Erase(corner))
        erased.values[corner] shouldBe null
        erased.moves shouldBe 2
        game.apply(erased, CagesAction.Erase(corner)) shouldBe erased
        shouldThrow<IllegalArgumentException> { place(start, corner, 5) }
        shouldThrow<IllegalArgumentException> { note(start, corner, 0) }
    }

    @Test
    fun `valid full grid wins`() {
        val state = fill(otherSolution)

        game.outcome(state) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        game.outcome(start) shouldBe Outcome.Playing

        game.outcome(game.apply(start, CagesAction.GiveUp)) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = game.apply(start, CagesAction.GiveUp)
        val won = fill(otherSolution)

        shouldThrow<IllegalArgumentException> { place(lost, corner, 1) }
        shouldThrow<IllegalArgumentException> { game.apply(won, CagesAction.Erase(corner)) }
    }

    @Test
    fun `record carries size moves and conflicts`() {
        val state = place(place(start, corner, 1), Cell(0, 1), 1)

        game.metrics(state) shouldBe mapOf("Tamanho" to 4, "Jogadas" to 2, "Conflitos" to 1)
    }
}
