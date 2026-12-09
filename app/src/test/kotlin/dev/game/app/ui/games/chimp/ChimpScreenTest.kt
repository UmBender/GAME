package dev.game.app.ui.games.chimp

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
import dev.game.core.games.chimp.ChimpGame
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class ChimpScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()

    /** Level 1: numbers 1 to 4; `positions[i]` holds the number `i + 1`. */
    private val positions = ChimpGame().generate(level = 1, seed = SEED).positions

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = chimpPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
    }

    /** The cell node, found by its "Linha L, coluna C" description (from 1). */
    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    /** Taps the cell of [number]. */
    private fun tapNumber(number: Int) {
        cellNode(positions[number - 1]).performClick()
        compose.waitForIdle()
    }

    private fun isCovered(number: Int) {
        cellNode(positions[number - 1])
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Coberta"))
    }

    @Test
    fun `numbers hide after tapping one`() {
        startMatch()
        (1..4).forEach { compose.onNodeWithText("$it").assertIsDisplayed() }

        tapNumber(2)
        (1..4).forEach { compose.onNodeWithText("$it").assertIsDisplayed() }

        tapNumber(1)

        compose.onNodeWithText("1").assertIsDisplayed()
        (2..4).forEach {
            compose.onNodeWithText("$it").assertDoesNotExist()
            isCovered(it)
        }
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `wrong tap ends match`() {
        startMatch()
        tapNumber(1)

        tapNumber(3)

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        val metrics = records.single().metrics
        assertEquals(4, metrics["Números"])
        assertEquals(1, metrics["Alcançado"])
    }

    @Test
    fun `numbers in order win the match`() {
        startMatch()
        tapNumber(1)
        tapNumber(2)
        compose.onNodeWithText("2").assertIsDisplayed()
        isCovered(3)

        tapNumber(3)
        tapNumber(4)

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(4, records.single().metrics["Alcançado"])
    }

    private companion object {
        const val SEED = 2026L
    }
}
