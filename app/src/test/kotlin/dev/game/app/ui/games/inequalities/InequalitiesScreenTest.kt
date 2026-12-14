package dev.game.app.ui.games.inequalities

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
import dev.game.core.games.inequalities.InequalitiesAction
import dev.game.core.games.inequalities.InequalitiesGame
import dev.game.core.games.inequalities.InequalitiesState
import dev.game.core.games.inequalities.InequalityClue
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
class InequalitiesScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }

    /** Level 1 is a 4 × 4 board. */
    private val params = InequalitiesGame().generate(level = 1, seed = SEED)
    private val givens = params.givens
    private val empty = givens.cells.first { givens[it] == null }

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = inequalitiesPlayable,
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
    fun `violated inequality is highlighted`() {
        val clues =
            listOf(
                InequalityClue(smaller = Cell(0, 0), larger = Cell(0, 1)),
                InequalityClue(smaller = Cell(2, 0), larger = Cell(1, 0)),
            )
        val grid =
            Grid
                .of<Int?>(4, 4) { null }
                .set(Cell(0, 0), 3)
                .set(Cell(0, 1), 2)
                .set(Cell(0, 2), 2)
                .set(Cell(1, 0), 1)
                .set(Cell(2, 0), 4)
        val state =
            InequalitiesState(
                givens = Grid.of(4, 4) { null },
                clues = clues,
                values = grid,
                notes = Grid.of(4, 4) { emptySet() },
            )
        compose.setContent { InequalitiesScreen(state) {} }

        hasState(Cell(0, 0), "Valor 3, desigualdade violada")
        hasState(Cell(0, 1), "Valor 2, repetido, desigualdade violada")
        hasState(Cell(0, 2), "Valor 2, repetido")
        hasState(Cell(1, 0), "Valor 1, desigualdade violada")
        hasState(Cell(2, 0), "Valor 4, desigualdade violada")
        compose
            .onNodeWithContentDescription("Desigualdade < entre linha 1, coluna 1 e linha 1, coluna 2")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Violada"))
        compose
            .onNodeWithContentDescription("Desigualdade v entre linha 2, coluna 1 e linha 3, coluna 1")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Violada"))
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
        val actions = mutableListOf<InequalitiesAction>()
        compose.setContent { InequalitiesScreen(params.initialState) { actions += it } }

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(InequalitiesAction.GiveUp), actions)
    }

    @Test
    fun `reveal shows the solution`() {
        compose.setContent { Text(inequalitiesPlayable.reveal(params).orEmpty()) }

        val rows = params.solution.toRows().joinToString("\n") { it.joinToString(" ") }
        compose.onNodeWithText("Gabarito:\n$rows").assertIsDisplayed()
    }

    private companion object {
        const val SEED = 7L
    }
}
