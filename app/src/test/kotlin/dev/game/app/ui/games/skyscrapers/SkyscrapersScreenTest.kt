package dev.game.app.ui.games.skyscrapers

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.games.skyscrapers.BorderClues
import dev.game.core.games.skyscrapers.SkyscrapersAction
import dev.game.core.games.skyscrapers.SkyscrapersGame
import dev.game.core.games.skyscrapers.SkyscrapersState
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class SkyscrapersScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }

    /** Level 1 is a 4 × 4 board. */
    private val params = SkyscrapersGame().generate(level = 1, seed = SEED)
    private val givens = params.givens
    private val empty = givens.cells.first { givens[it] == null }

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = skyscrapersPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = {},
            )
        }
    }

    /** The node of a grid cell, found by its "Linha L, coluna C" description (from 1). */
    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun hasState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    private fun fill(
        cell: Cell,
        digit: Int,
    ) {
        cellNode(cell).performClick()
        compose.onNodeWithContentDescription("Dígito $digit").performClick()
        compose.waitForIdle()
    }

    @Test
    fun `edge clues render around the grid`() {
        val clues =
            BorderClues(
                top = listOf(4, 2, 2, 1),
                bottom = listOf(1, 2, 3, 2),
                left = listOf(4, 2, 2, 1),
                right = listOf(1, 2, 3, 3),
            )
        val state =
            SkyscrapersState(
                givens = Grid.of(4, 4) { null },
                clues = clues,
                values = Grid.of(4, 4) { null },
                notes = Grid.of(4, 4) { emptySet() },
            )
        compose.setContent { SkyscrapersScreen(state) {} }

        compose.onNodeWithContentDescription("Pista topo coluna 1: 4").assertIsDisplayed()
        compose.onNodeWithContentDescription("Pista base coluna 2: 2").assertIsDisplayed()
        compose.onNodeWithContentDescription("Pista esquerda linha 3: 2").assertIsDisplayed()
        compose.onNodeWithContentDescription("Pista direita linha 4: 3").assertIsDisplayed()
    }

    @Test
    fun `selecting a cell and digit fills it`() {
        val digit = params.solution[empty]
        startMatch()
        compose.onNodeWithText("Jogadas: 0").assertIsDisplayed()
        hasState(empty, "Vazia")

        fill(empty, digit)

        hasState(empty, "Valor $digit")
        compose.onNodeWithText("Jogadas: 1").assertIsDisplayed()
        compose.onNodeWithText("Desistir").assertIsDisplayed()
    }

    @Test
    fun `clue status highlights satisfied and violated borders`() {
        val clues =
            BorderClues(
                top = listOf(4, null, null, null),
                bottom = listOf(null, null, null, 2),
                left = listOf(4, 2, null, null),
                right = listOf(2, null, null, null),
            )
        val grid =
            Grid
                .of<Int?>(4, 4) { null }
                .set(Cell(0, 0), 1)
                .set(Cell(0, 1), 2)
                .set(Cell(0, 2), 3)
                .set(Cell(0, 3), 4)
                .set(Cell(1, 0), 2)
        val state =
            SkyscrapersState(
                givens = Grid.of(4, 4) { null },
                clues = clues,
                values = grid,
                notes = Grid.of(4, 4) { emptySet() },
            )
        compose.setContent { SkyscrapersScreen(state) {} }

        compose
            .onNodeWithContentDescription("Pista esquerda linha 1: 4")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Satisfeita"))
        compose
            .onNodeWithContentDescription("Pista direita linha 1: 2")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Violada"))
        compose
            .onNodeWithContentDescription("Pista topo coluna 1: 4")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Aberta"))
        compose
            .onNodeWithContentDescription("Pista esquerda linha 2: 2")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Aberta"))
    }

    @Test
    fun `notes mode marks the cell and erase empties it`() {
        startMatch()
        compose.onNodeWithText("Notas").performClick()

        fill(empty, 3)
        fill(empty, 1)

        hasState(empty, "Notas 1, 3")
        compose.onNodeWithText("Apagar").performClick()
        compose.waitForIdle()
        hasState(empty, "Vazia")
        compose.onNodeWithText("Jogadas: 0").assertIsDisplayed()
    }

    @Test
    fun `give up button reports giving up`() {
        val actions = mutableListOf<SkyscrapersAction>()
        compose.setContent { SkyscrapersScreen(params.initialState) { actions += it } }

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(SkyscrapersAction.GiveUp), actions)
    }

    @Test
    fun `reveal shows the solution`() {
        compose.setContent { Text(skyscrapersPlayable.reveal(params).orEmpty()) }

        val rows = params.solution.toRows().joinToString("\n") { it.joinToString(" ") }
        compose.onNodeWithText("Gabarito:\n$rows").assertIsDisplayed()
    }

    private companion object {
        const val SEED = 7L
    }
}
