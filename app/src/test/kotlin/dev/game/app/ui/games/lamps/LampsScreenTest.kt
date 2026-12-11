package dev.game.app.ui.games.lamps

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.lamps.LampsGame
import dev.game.core.games.lamps.LampsMark
import dev.game.core.games.lamps.LampsRules
import dev.game.core.games.lamps.LampsSquare
import dev.game.core.games.lamps.LampsState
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
class LampsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = LampsGame()

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = lampsPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
    }

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun tap(cell: Cell) {
        cellNode(cell).performClick()
        compose.waitForIdle()
    }

    private fun assertState(
        cell: Cell,
        expected: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, expected))
    }

    @Test
    fun `placing a lamp lights its lines`() {
        val board = game.generate(level = 1, seed = SEED).initialState.board
        val white = board.cells.filter { board[it] is LampsSquare.White }
        val lamp = white.first()
        val sight = LampsRules.sight(board, lamp)
        startMatch()
        white.forEach { assertState(it, "Vazia") }

        tap(lamp)

        assertState(lamp, "Lâmpada")
        (white - lamp).forEach { assertState(it, if (it in sight) "Vazia, iluminada" else "Vazia") }
        compose.onNodeWithText("Toques: 1").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `screen reader tells each cell state`() {
        val white = { mark: LampsMark -> LampsSquare.White(mark) }
        val board: Grid<LampsSquare> =
            Grid.fromRows(
                listOf(
                    listOf(white(LampsMark.LAMP), white(LampsMark.LAMP), LampsSquare.Wall(0)),
                    listOf(white(LampsMark.DOT), LampsSquare.Wall(2), LampsSquare.Wall(null)),
                    listOf(white(LampsMark.EMPTY), LampsSquare.Wall(1), white(LampsMark.DOT)),
                ),
            )

        compose.setContent { LampsScreen(LampsState(board, taps = 0, gaveUp = false), onAction = {}) }

        assertState(Cell(0, 0), "Lâmpada em conflito")
        assertState(Cell(0, 1), "Lâmpada em conflito")
        assertState(Cell(0, 2), "Parede 0, com lâmpadas demais")
        assertState(Cell(1, 0), "Ponto, iluminado")
        assertState(Cell(1, 1), "Parede 2")
        assertState(Cell(1, 2), "Parede")
        assertState(Cell(2, 0), "Vazia, iluminada")
        assertState(Cell(2, 1), "Parede 1")
        assertState(Cell(2, 2), "Ponto")
    }

    @Test
    fun `solving the grid wins`() {
        val answer = game.generate(level = 1, seed = SEED).answer
        startMatch()

        answer.forEach { tap(it) }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(mapOf("Lado" to 7, "Lâmpadas" to answer.size, "Toques" to answer.size), records.single().metrics)
    }

    @Test
    fun `giving up loses and the result reveals a solution`() {
        val answer = game.generate(level = 1, seed = SEED).answer
        compose.setContent {
            var record by remember { mutableStateOf<MatchRecord?>(null) }
            val finished = record
            if (finished == null) {
                MatchScreen(
                    playable = lampsPlayable,
                    level = 1,
                    seed = SEED,
                    clock = clock,
                    onFinished = {
                        records += it
                        record = it
                    },
                )
            } else {
                Text(lampsPlayable.revealOf(finished).orEmpty())
            }
        }

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        val rows =
            answer.groupBy { it.row }.toSortedMap().entries.joinToString("; ") { (row, cells) ->
                "${row + 1}: ${cells.map { it.col + 1 }.sorted().joinToString()}"
            }
        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        compose.onNodeWithText("Uma solução (linha: colunas) $rows").assertIsDisplayed()
    }

    private companion object {
        const val SEED = 2026L
    }
}
