package dev.game.app.ui.games.tents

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
import dev.game.core.games.tents.CellMark
import dev.game.core.games.tents.TentsAction
import dev.game.core.games.tents.TentsGame
import dev.game.core.games.tents.TentsState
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
class TentsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val params = TentsGame().generate(level = 1, seed = SEED)
    private val empty = params.trees.cells.first { !params.trees[it] }
    private val tree = params.trees.cells.first { params.trees[it] }

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = tentsPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = {},
            )
        }
    }

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun hasState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    private fun tap(cell: Cell) {
        cellNode(cell).performClick()
        compose.waitForIdle()
    }

    @Test
    fun `tapping an empty cell places a tent`() {
        startMatch()
        compose.onNodeWithText("Jogadas: 0").assertIsDisplayed()
        hasState(empty, "Vazia")
        hasState(tree, "Árvore")

        tap(empty)
        hasState(empty, "Barraca")
        compose.onNodeWithText("Jogadas: 1").assertIsDisplayed()

        tap(empty)
        hasState(empty, "Grama")

        tap(tree)
        hasState(tree, "Árvore")
        compose.onNodeWithText("Jogadas: 2").assertIsDisplayed()
    }

    @Test
    fun `row and column targets are displayed`() {
        startMatch()

        params.rowTargets.forEachIndexed { row, target ->
            if (target != null) {
                compose.onNodeWithContentDescription("Pista linha ${row + 1}: $target").assertIsDisplayed()
            }
        }
        params.colTargets.forEachIndexed { col, target ->
            if (target != null) {
                compose.onNodeWithContentDescription("Pista coluna ${col + 1}: $target").assertIsDisplayed()
            }
        }
    }

    @Test
    fun `touching tents and overflowed targets are highlighted`() {
        val trees = Grid.of(4, 4) { it == Cell(0, 2) || it == Cell(2, 0) }
        val marks =
            Grid
                .of(4, 4) { CellMark.EMPTY }
                .set(Cell(0, 0), CellMark.TENT)
                .set(Cell(1, 1), CellMark.TENT)
        val state =
            TentsState(
                trees = trees,
                marks = marks,
                rowTargets = listOf(1, 0, 1, 0),
                colTargets = listOf(1, 1, 0, 0),
            )
        compose.setContent { TentsScreen(state) {} }

        hasState(Cell(0, 0), "Barraca em conflito")
        hasState(Cell(1, 1), "Barraca em conflito")
        compose
            .onNodeWithContentDescription("Pista linha 1: 1")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Satisfeita"))
        compose
            .onNodeWithContentDescription("Pista linha 2: 0")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Violada"))
        compose
            .onNodeWithContentDescription("Pista linha 3: 1")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Aberta"))
    }

    @Test
    fun `give up button reports giving up`() {
        val actions = mutableListOf<TentsAction>()
        compose.setContent { TentsScreen(params.initialState) { actions += it } }

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(TentsAction.GiveUp), actions)
    }

    @Test
    fun `reveal shows the solution`() {
        compose.setContent { Text(tentsPlayable.reveal(params).orEmpty()) }

        val rows =
            params.trees
                .map { cell, hasTree ->
                    when {
                        cell in params.solution -> "B"
                        hasTree -> "A"
                        else -> "·"
                    }
                }.toRows()
                .joinToString("\n") { it.joinToString(" ") }
        compose.onNodeWithText("Gabarito:\n$rows").assertIsDisplayed()
    }

    private companion object {
        const val SEED = 7L
    }
}
