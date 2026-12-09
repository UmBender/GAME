package dev.game.app.ui.games.sliding

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.sliding.SlidingGame
import dev.game.core.games.sliding.SlidingRules
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class SlidingScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = SlidingGame()

    private fun startMatch(
        level: Int,
        seed: Long,
    ) {
        compose.setContent {
            MatchScreen(
                playable = slidingPlayable,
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

    /** Every tile shows its number, and the empty cell tells the screen reader it is empty, as in [board]. */
    private fun showsBoard(board: Grid<Int>) {
        board.cells.forEach { cell ->
            val tile = board[cell]
            if (tile == 0) {
                cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Vazia"))
            } else {
                cellNode(cell).assert(hasText(tile.toString()))
            }
        }
    }

    @Test
    fun `tap in row slides tiles`() {
        val start = game.generate(level = 1, seed = SEED).initialState.board
        val empty = SlidingRules.empty(start)
        val farthest = Cell(empty.row, if (empty.col == 0) start.cols - 1 else 0)
        startMatch(level = 1, seed = SEED)
        showsBoard(start)
        compose.onNodeWithText("Movimentos: 0").assertIsDisplayed()

        tap(farthest)

        val after = SlidingRules.slide(start, farthest)
        assertNotEquals(start, after)
        showsBoard(after)
        compose.onNodeWithText("Movimentos: 1").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `sorted board wins`() {
        val params = game.generate(level = 2, seed = SEED)
        val corner = Cell(params.side - 1, params.side - 1)
        startMatch(level = 2, seed = SEED)

        // Walking the empty cell back along its path sorts the board; it may pass a sorted board earlier.
        (params.path.reversed().drop(1) + corner).forEach { cell -> if (records.isEmpty()) tap(cell) }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        val metrics = records.single().metrics
        assertEquals(3, metrics["Lado"])
        assertEquals(20, metrics["Embaralhamento"])
    }

    @Test
    fun `give up loses the match`() {
        val params = game.generate(level = 1, seed = SEED)
        startMatch(level = 1, seed = SEED)
        tap(params.path[params.path.size - 2])

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertEquals(mapOf("Lado" to 3, "Movimentos" to 1, "Embaralhamento" to 10), records.single().metrics)
    }

    private companion object {
        const val SEED = 2026L
    }
}
