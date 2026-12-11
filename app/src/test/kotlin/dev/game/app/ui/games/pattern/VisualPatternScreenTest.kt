package dev.game.app.ui.games.pattern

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
import dev.game.core.games.pattern.VisualPatternGame
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class VisualPatternScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()

    /** Level 1: 3 of the 9 cells of a 3 × 3 grid, shown for 1500 ms. */
    private val pattern = VisualPatternGame().generate(level = 1, seed = SEED).pattern
    private val cells = List(9) { Cell(it / 3, it % 3) }
    private val blank = cells.filterNot { it in pattern }

    private fun startMatch() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = visualPatternPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun waitForRecall() {
        compose.mainClock.advanceTimeBy(1600)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
    }

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun tap(cell: Cell) {
        cellNode(cell).performClick()
        compose.waitForIdle()
    }

    private fun tapText(text: String) {
        compose.onNodeWithText(text).performClick()
        compose.waitForIdle()
    }

    private fun assertState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    @Test
    fun `board locked while pattern shows`() {
        startMatch()

        pattern.forEach { assertState(it, "Pintada") }
        blank.forEach { assertState(it, "Vazia") }
        cells.forEach { cellNode(it).assertIsNotEnabled() }
        compose.onNodeWithText("Pronto").assertIsNotEnabled()

        waitForRecall()

        cells.forEach {
            assertState(it, "Vazia")
            cellNode(it).assertIsEnabled()
        }
        compose.onNodeWithText("Pronto").assertIsEnabled()
    }

    @Test
    fun `toggled cells are confirmed`() {
        startMatch()
        waitForRecall()

        tap(blank.first())
        assertState(blank.first(), "Pintada")
        tap(blank.first())
        assertState(blank.first(), "Vazia")
        pattern.forEach { tap(it) }
        tapText("Pronto")

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(0, records.single().metrics["Erros"])
    }

    @Test
    fun `wrong answer shows the right cells over the player's`() {
        startMatch()
        waitForRecall()
        val (hit, missed) = pattern.toList()
        val extra = blank.first()

        tap(hit)
        tap(extra)
        tapText("Pronto")

        assertState(hit, "Certa")
        assertState(missed, "Faltou")
        assertState(extra, "Sobrando")
        cellNode(missed).assertIsNotEnabled()
        compose.onNodeWithText("Erros: 3").assertExists()
        assertEquals(emptyList<MatchRecord>(), records)

        tapText("Continuar")

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertEquals(3, records.single().metrics["Erros"])
    }

    private companion object {
        const val SEED = 7L
    }
}
