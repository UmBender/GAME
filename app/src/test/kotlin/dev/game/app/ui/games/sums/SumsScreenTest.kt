package dev.game.app.ui.games.sums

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
import dev.game.core.games.sums.SumsGame
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class SumsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = SumsGame()

    private fun startMatch(level: Int) {
        compose.setContent {
            MatchScreen(
                playable = sumsPlayable,
                level = level,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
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

    private fun hasState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    private fun showsSum(
        cell: Cell,
        sum: Int,
        target: Int,
    ) {
        hasState(cell, "Soma $sum, alvo $target" + if (sum == target) ", certo" else "")
    }

    @Test
    fun `toggling updates row and column sums`() {
        val params = game.generate(level = 1, seed = SEED)
        val numbers = params.numbers
        val start = params.initialState
        val side = numbers.rows
        val rowSum = (0 until side).sumOf { numbers[Cell(0, it)] }
        val colSum = (0 until side).sumOf { numbers[Cell(it, 0)] }
        startMatch(level = 1)
        compose.onNodeWithText("Toques: 0").assertIsDisplayed()
        hasState(Cell(0, 0), "Ligada")
        showsSum(Cell(0, side), rowSum, start.rowTargets[0])
        showsSum(Cell(side, 0), colSum, start.colTargets[0])

        tap(Cell(0, 0))

        compose.onNodeWithText("Toques: 1").assertIsDisplayed()
        hasState(Cell(0, 0), "Desligada")
        showsSum(Cell(0, side), rowSum - numbers[Cell(0, 0)], start.rowTargets[0])
        showsSum(Cell(side, 0), colSum - numbers[Cell(0, 0)], start.colTargets[0])

        tap(Cell(0, side))

        compose.onNodeWithText("Toques: 1").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `solving the board wins`() {
        val params = game.generate(level = 1, seed = SEED)
        startMatch(level = 1)

        params.solution.cells
            .filterNot { params.solution[it] }
            .forEach { cell -> if (records.isEmpty()) tap(cell) }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(4, records.single().metrics["Lado"])
    }

    @Test
    fun `give up loses the match`() {
        startMatch(level = 1)

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertEquals(mapOf("Lado" to 4, "Toques" to 0), records.single().metrics)
    }

    @Test
    fun `reveal shows one solution row by row`() {
        val params = game.generate(level = 1, seed = SEED)
        val rows =
            (0 until params.numbers.rows).joinToString("\n") { row ->
                (0 until params.numbers.cols).joinToString(" ") { col ->
                    val cell = Cell(row, col)
                    if (params.solution[cell]) params.numbers[cell].toString() else "·"
                }
            }

        compose.setContent { Text(sumsPlayable.reveal(params).orEmpty()) }

        compose.onNodeWithText("Uma solução (· = desligada):\n$rows").assertIsDisplayed()
    }

    private companion object {
        const val SEED = 2026L
    }
}
