package dev.game.app.ui.games.sequence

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
import dev.game.core.games.sequence.SequenceGame
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class SequenceScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()

    private fun startMatch(level: Int) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = transformedSequencePlayable,
                level = level,
                seed = SEED,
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
    fun `cells light up with the clock`() {
        val params = SequenceGame().generate(level = 2, seed = SEED)
        val shown = params.shownForRound(0)
        val expected = params.expectedForRound(0)

        startMatch(level = 2)

        compose.onNodeWithText("Repita invertido").assertIsDisplayed()
        assertCellState(shown[0], "Acesa")
        assertCellState(shown[1], "Apagada")
        cellNode(shown[0]).assertIsNotEnabled()

        advance(params.onMillis)
        assertCellState(shown[0], "Apagada")
        assertCellState(shown[1], "Apagada")

        advance(params.gapMillis)
        assertCellState(shown[1], "Acesa")
        assertCellState(shown[0], "Apagada")

        advance(params.onMillis + FRAME_SLACK)
        assertCellState(shown[0], "Apagada")
        assertCellState(shown[1], "Apagada")
        cellNode(expected[0]).assertIsEnabled()

        cellNode(expected[0]).performClick()
        frame()
        assertCellState(expected[0], "Tocada")

        advance(TAP_FEEDBACK_WAIT)
        assertCellState(expected[0], "Apagada")
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `answering a round starts the next one`() {
        val params = SequenceGame().generate(level = 1, seed = SEED)
        val roundOneDisplay = 2 * params.onMillis + params.gapMillis
        val expectedOne = params.expectedForRound(0)
        val shownTwo = params.shownForRound(1)

        startMatch(level = 1)
        compose.onNodeWithText("Repita na ordem").assertIsDisplayed()
        advance(roundOneDisplay + FRAME_SLACK)

        expectedOne.forEach { cell ->
            cellNode(cell).performClick()
            frame()
        }

        compose.onNodeWithText("Rodada 2 / ${params.rounds}").assertIsDisplayed()
        assertCellState(shownTwo[0], "Acesa")
        cellNode(shownTwo[0]).assertIsNotEnabled()
        assertEquals(emptyList<MatchRecord>(), records)

        compose.onNodeWithText("Desistir").performClick()
        frame()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertEquals(1, records.single().metrics["Rodadas"])
        assertEquals(2, records.single().metrics["Comprimento"])
    }

    private companion object {
        const val SEED = 17L
        const val FRAME_SLACK = 50L
        const val TAP_FEEDBACK_WAIT = 250L
    }
}
