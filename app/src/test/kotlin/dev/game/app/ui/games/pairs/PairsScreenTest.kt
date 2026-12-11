package dev.game.app.ui.games.pairs

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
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
import dev.game.core.games.pairs.HiddenPairsGame
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class PairsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()

    /** Level 1: 6 pairs on 3 rows × 4 columns, shown for 6000 ms, 6 mistakes allowed. */
    private val cards = HiddenPairsGame().generate(level = 1, seed = SEED).cards
    private val cells = List(12) { Cell(it / 4, it % 4) }
    private val pairs = cells.groupBy { cards[it.row * 4 + it.col] }

    private val names =
        listOf(
            "círculo azul",
            "quadrado laranja",
            "triângulo verde",
            "losango azul",
            "estrela laranja",
            "cruz verde",
        )

    private fun startMatch() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = hiddenPairsPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun advance(millis: Long) {
        compose.mainClock.advanceTimeBy(millis)
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
    }

    private fun waitForRecall() = advance(6100)

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun tap(cell: Cell) {
        cellNode(cell).performClick()
        advance(0)
    }

    private fun assertState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    private fun nameOf(cell: Cell) = names[cards[cell.row * 4 + cell.col]]

    @Test
    fun `cards show during the peek and hide after it`() {
        startMatch()

        cells.forEach { assertState(it, nameOf(it)) }
        advance(5800)
        cells.forEach { assertState(it, nameOf(it)) }

        advance(300)

        cells.forEach {
            assertState(it, "Virada para baixo")
            cellNode(it).assertIsEnabled()
        }
    }

    @Test
    fun `taps during the peek are ignored`() {
        startMatch()

        cells.forEach { cellNode(it).assertIsNotEnabled() }
        tap(cells.first())
        waitForRecall()

        assertState(cells.first(), "Virada para baixo")
    }

    @Test
    fun `finding every pair wins`() {
        startMatch()
        waitForRecall()
        compose.onNodeWithText("Erros: 0 / 6").assertExists()
        val (one, two) = pairs.getValue(0)

        tap(one)
        assertState(one, nameOf(one))
        tap(two)
        assertState(two, nameOf(two))
        pairs
            .filterKeys { it != 0 }
            .values
            .flatten()
            .forEach { tap(it) }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(0, records.single().metrics["Erros"])
        assertEquals(12, records.single().metrics["Viradas"])
    }

    @Test
    fun `wrong pair flips back after 800 ms`() {
        startMatch()
        waitForRecall()
        val one = pairs.getValue(0).first()
        val two = pairs.getValue(1).first()

        tap(one)
        tap(two)
        compose.onNodeWithText("Erros: 1 / 6").assertExists()
        advance(700)
        assertState(one, nameOf(one))
        assertState(two, nameOf(two))

        advance(200)

        assertState(one, "Virada para baixo")
        assertState(two, "Virada para baixo")
    }

    @Test
    fun `giving up loses`() {
        startMatch()
        waitForRecall()

        compose.onNodeWithText("Desistir").performClick()
        advance(0)

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
    }

    private companion object {
        const val SEED = 7L
    }
}
