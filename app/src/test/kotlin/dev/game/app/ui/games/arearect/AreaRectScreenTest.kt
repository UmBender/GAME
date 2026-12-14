package dev.game.app.ui.games.arearect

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
import dev.game.core.games.arearect.AreaRectAction
import dev.game.core.games.arearect.AreaRectGame
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class AreaRectScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val params = AreaRectGame().generate(level = 1, seed = SEED)

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = areaRectanglesPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = {},
            )
        }
    }

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun tap(cell: Cell) {
        cellNode(cell).performClick()
        compose.waitForIdle()
    }

    private fun assertSelected(
        cell: Cell,
        selected: Boolean,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, selected))
    }

    private fun assertStateStartsWith(
        cell: Cell,
        prefix: String,
    ) {
        cellNode(cell).assert(
            SemanticsMatcher("state starts with '$prefix'") { node ->
                node.config
                    .getOrElse(SemanticsProperties.StateDescription) { "" }
                    .startsWith(prefix)
            },
        )
    }

    @Test
    fun `tapping two corners draws a rectangle`() {
        startMatch()
        compose.onNodeWithText("Jogadas: 0").assertIsDisplayed()

        tap(Cell(0, 0))
        assertSelected(Cell(0, 0), true)
        assertStateStartsWith(Cell(0, 0), "Canto selecionado")

        tap(Cell(1, 1))
        compose.onNodeWithText("Jogadas: 1").assertIsDisplayed()
        assertSelected(Cell(0, 0), false)
        assertStateStartsWith(Cell(0, 0), "Retângulo")
        assertStateStartsWith(Cell(1, 1), "Retângulo")
    }

    @Test
    fun `tapping anchor again cancels selection`() {
        startMatch()

        tap(Cell(0, 0))
        assertSelected(Cell(0, 0), true)

        tap(Cell(0, 0))
        assertSelected(Cell(0, 0), false)
        compose.onNodeWithText("Jogadas: 0").assertIsDisplayed()
    }

    @Test
    fun `tapping inside a rectangle removes it`() {
        startMatch()

        tap(Cell(0, 0))
        tap(Cell(1, 1))
        assertStateStartsWith(Cell(0, 1), "Retângulo")

        tap(Cell(0, 1))
        compose.onNodeWithText("Jogadas: 2").assertIsDisplayed()
        val expectedCleared = params.clues[Cell(0, 1)]?.let { "Pista $it" } ?: "Livre"
        cellNode(Cell(0, 1)).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, expectedCleared),
        )
    }

    @Test
    fun `undo removes the last rectangle`() {
        startMatch()

        tap(Cell(0, 0))
        tap(Cell(1, 1))
        assertStateStartsWith(Cell(0, 0), "Retângulo")

        compose.onNodeWithText("Desfazer").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Jogadas: 2").assertIsDisplayed()
        val expectedCleared = params.clues[Cell(0, 0)]?.let { "Pista $it" } ?: "Livre"
        cellNode(Cell(0, 0)).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, expectedCleared),
        )
    }

    @Test
    fun `give up button reports giving up`() {
        val actions = mutableListOf<AreaRectAction>()
        compose.setContent { AreaRectScreen(params.initialState) { actions += it } }

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(AreaRectAction.GiveUp), actions)
    }

    @Test
    fun `reveal shows the solution`() {
        compose.setContent { Text(areaRectanglesPlayable.reveal(params).orEmpty()) }

        val labels = ('A'..'Z') + ('a'..'z')
        val gridLabels =
            params.clues
                .map { cell, _ ->
                    val idx = params.solution.indexOfFirst { cell in it }
                    labels[idx].toString()
                }.toRows()
                .joinToString("\n") { it.joinToString(" ") }
        compose.onNodeWithText("Gabarito:\n$gridLabels").assertIsDisplayed()
    }

    private companion object {
        const val SEED = 7L
    }
}
