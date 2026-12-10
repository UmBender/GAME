package dev.game.app.ui.games.nonogram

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
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.nonogram.NonogramGame
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class NonogramScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = NonogramGame()

    private fun startMatch(side: Int = 5) {
        compose.setContent {
            MatchScreen(
                playable = nonogramPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
                options = mapOf("side" to side),
            )
        }
    }

    /** The node of a grid cell, found by its "Linha L, coluna C" description (from 1). */
    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun tap(cell: Cell) {
        cellNode(cell).performClick()
        compose.waitForIdle()
    }

    private fun state(value: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)

    private fun showsClue(
        line: String,
        clue: List<Int>,
        met: Boolean,
    ) {
        compose
            .onNodeWithContentDescription("Pistas da $line: ${clue.joinToString(" ")}")
            .assertIsDisplayed()
            .assert(state(if (met) "Certa" else "Pendente"))
    }

    @Test
    fun `tapping cells updates the clue state`() {
        val params = game.generate(level = 1, seed = SEED)
        val start = params.initialState
        val firstRow = (0 until 5).map { Cell(0, it) }.filter { params.solution[it] }
        startMatch()
        compose.onNodeWithText("Toques: 0").assertIsDisplayed()
        cellNode(firstRow.first()).assert(state("Vazia"))
        showsClue("linha 1", start.rowClues[0], met = false)
        showsClue("coluna 1", start.colClues[0], met = false)

        firstRow.forEach(::tap)

        compose.onNodeWithText("Toques: ${firstRow.size}").assertIsDisplayed()
        cellNode(firstRow.first()).assert(state("Pintada"))
        showsClue("linha 1", start.rowClues[0], met = true)

        tap(firstRow.first())

        cellNode(firstRow.first()).assert(state("Marcada"))
        showsClue("linha 1", start.rowClues[0], met = false)
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `solving the grid wins`() {
        val params = game.generate(level = 1, seed = SEED)
        startMatch()

        params.solution.cells
            .filter { params.solution[it] }
            .forEach { cell -> if (records.isEmpty()) tap(cell) }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(5, records.single().metrics["Lado"])
    }

    @Test
    fun `giving up loses the match`() {
        startMatch()

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertEquals(mapOf("Lado" to 5, "Toques" to 0), records.single().metrics)
    }

    @Test
    fun `fifteen by fifteen grid fits the width`() {
        val clues = game.generate(1, SEED, mapOf("side" to 15)).initialState
        startMatch(side = 15)

        cellNode(Cell(0, 0)).assertIsDisplayed()
        cellNode(Cell(14, 14)).assertIsDisplayed()
        showsClue("linha 15", clues.rowClues[14], met = false)
        showsClue("coluna 15", clues.colClues[14], met = false)
        val last = cellNode(Cell(14, 14)).fetchSemanticsNode()
        val screen = compose.activity.resources.displayMetrics.widthPixels
        assertTrue("last column ends at ${last.boundsInRoot.right} of $screen", last.boundsInRoot.right <= screen)
        assertTrue("last cell is clipped: ${last.boundsInRoot}", last.boundsInRoot.width == last.size.width.toFloat())
        assertTrue("last cell has no width", last.size.width > 0)
    }

    @Test
    fun `reveal shows the answer row by row`() {
        val params = game.generate(level = 1, seed = SEED)
        val rows =
            params.solution.toRows().joinToString("\n") { row ->
                row.joinToString(" ") { if (it) "#" else "·" }
            }

        compose.setContent { Text(nonogramPlayable.reveal(params).orEmpty()) }

        compose.onNodeWithText("Solução (· = vazia):\n$rows").assertIsDisplayed()
    }

    private companion object {
        const val SEED = 2026L
    }
}
