package dev.game.app.ui.games.lightsout

import androidx.activity.ComponentActivity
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
import dev.game.core.games.lightsout.LightsOutGame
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
class LightsOutScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = LightsOutGame()

    private fun startMatch(
        level: Int,
        seed: Long,
    ) {
        compose.setContent {
            MatchScreen(
                playable = lightsOutPlayable,
                level = level,
                seed = seed,
                clock = clock,
                onFinished = { records += it },
            )
        }
    }

    /** The cell node, found by its "Linha L, coluna C" description (from 1). */
    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun tap(cell: Cell) {
        cellNode(cell).performClick()
        compose.waitForIdle()
    }

    /** Every cell tells the screen reader whether its light is on, as in [board]. */
    private fun showsBoard(board: Grid<Boolean>) {
        board.cells.forEach { cell ->
            val expected = if (board[cell]) "Acesa" else "Apagada"
            cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, expected))
        }
    }

    @Test
    fun `tap toggles cross`() {
        val params = game.generate(level = 1, seed = SEED)
        val start = params.initialState.board
        startMatch(level = 1, seed = SEED)
        showsBoard(start)
        compose.onNodeWithText("Toques: 0 / par 3").assertIsDisplayed()

        tap(Cell(1, 1))

        val cross = setOf(Cell(0, 1), Cell(1, 0), Cell(1, 1), Cell(1, 2), Cell(2, 1))
        showsBoard(start.map { cell, lit -> if (cell in cross) !lit else lit })
        compose.onNodeWithText("Toques: 1 / par 3").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `all off wins`() {
        val params = game.generate(level = 2, seed = SEED)
        startMatch(level = 2, seed = SEED)

        params.scramble.forEach { cell -> if (records.isEmpty()) tap(cell) }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        val metrics = records.single().metrics
        assertEquals(4, metrics["Lado"])
        assertEquals(5, metrics["Par"])
    }

    @Test
    fun `give up loses the match`() {
        startMatch(level = 1, seed = SEED)
        tap(Cell(0, 0))

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertEquals(mapOf("Lado" to 3, "Toques" to 1, "Par" to 3), records.single().metrics)
    }

    private companion object {
        const val SEED = 2026L
    }
}
