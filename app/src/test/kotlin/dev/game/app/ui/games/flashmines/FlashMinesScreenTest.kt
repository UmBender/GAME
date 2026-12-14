package dev.game.app.ui.games.flashmines

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.flashmines.FlashMinesGame
import dev.game.core.games.flashmines.FlashMinesRules
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class FlashMinesScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = FlashMinesGame()

    private fun startMatch(
        level: Int = 1,
        seed: Long = SEED,
    ) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = flashMinesPlayable,
                level = level,
                seed = seed,
                clock = clock,
                onFinished = { records += it },
            )
        }
        frame()
    }

    private fun frame() {
        compose.mainClock.advanceTimeByFrame()
    }

    private fun advance(millis: Long) {
        compose.mainClock.advanceTimeBy(millis)
        frame()
    }

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun assertCellState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    @Test
    fun `mines hide after the flash duration`() {
        val params = game.generate(level = 1, seed = SEED)
        val hiddenSafe =
            (0 until params.side)
                .flatMap { r -> (0 until params.side).map { c -> Cell(r, c) } }
                .first { it != params.start && it !in params.mines }

        startMatch(level = 1, seed = SEED)

        assertCellState(params.start, "Posição atual")
        params.mines.forEach { mine ->
            assertCellState(mine, "Mina")
            cellNode(mine).assertIsNotEnabled()
        }
        assertCellState(hiddenSafe, "Oculta")

        advance(params.displayMillis + FRAME_SLACK)

        assertCellState(params.start, "Posição atual")
        params.mines.forEach { mine ->
            assertCellState(mine, "Oculta")
            cellNode(mine).assertIsEnabled()
        }
    }

    @Test
    fun `tapping an adjacent safe cell moves the player`() {
        val params = game.generate(level = 1, seed = SEED)
        val path = FlashMinesRules.findSafePath(params.side, params.start, params.mines)!!

        startMatch(level = 1, seed = SEED)
        advance(params.displayMillis + FRAME_SLACK)

        cellNode(path[1]).performClick()
        frame()

        assertCellState(path[1], "Posição atual")
        assertCellState(params.start, "Visitada")
        compose.onNodeWithText("Passos: 1").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)

        path.drop(2).forEach { cell ->
            cellNode(cell).performClick()
            frame()
        }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(path.size - 1, records.single().metrics["Passos"])
    }

    @Test
    fun `stepping on a mine reveals all mines`() {
        val seedWithAdjacentMine =
            (0L..1_000L).first { candidate ->
                val p = game.generate(level = 1, seed = candidate)
                p.mines.any { FlashMinesRules.isAdjacent(p.start, it) }
            }
        val params = game.generate(level = 1, seed = seedWithAdjacentMine)
        val steppedMine = params.mines.first { FlashMinesRules.isAdjacent(params.start, it) }

        startMatch(level = 1, seed = seedWithAdjacentMine)
        advance(params.displayMillis + FRAME_SLACK)

        cellNode(steppedMine).performClick()
        frame()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertCellState(steppedMine, "Mina pisada")
        params.mines.filter { it != steppedMine }.forEach { otherMine ->
            assertCellState(otherMine, "Mina")
        }
    }

    private companion object {
        const val SEED = 38L
        const val FRAME_SLACK = 100L
    }
}
