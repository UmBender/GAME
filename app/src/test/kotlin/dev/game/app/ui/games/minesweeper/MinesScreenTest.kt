package dev.game.app.ui.games.minesweeper

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.minesweeper.MinesGame
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class MinesScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val params = MinesGame().generate(level = 1, seed = SEED)
    private val board = params.initialState.board

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = minesweeperPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
    }

    /** The screen reader text of a cell: "Linha r, coluna c: <estado>", 1-based. */
    private fun cell(
        cell: Cell,
        state: String,
    ) = compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}: $state")

    private val closedSafe: List<Cell>
        get() =
            (0 until board.rows)
                .flatMap { r -> (0 until board.cols).map { Cell(r, it) } }
                .filter { it !in board.mines && it !in params.initialState.open }

    @Test
    fun `tap opens and long press flags`() {
        startMatch()
        compose.onNodeWithText("Minas: 10").assertIsDisplayed()
        val safe = closedSafe.first()
        val mine = board.mines.first()

        cell(safe, "fechada").performScrollTo().performClick()
        cell(mine, "fechada").performScrollTo().performTouchInput { longClick() }

        val shown = board.count(safe).let { if (it == 0) "vazia" else it.toString() }
        cell(safe, shown).assertIsDisplayed()
        cell(mine, "bandeira").assertIsDisplayed()
        compose.onNodeWithText("Minas: 9").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `clearing the field wins`() {
        startMatch()

        closedSafe.forEach { safe ->
            if (records.isEmpty()) {
                compose
                    .onNodeWithContentDescription("Linha ${safe.row + 1}, coluna ${safe.col + 1}", substring = true)
                    .performScrollTo()
                    .performClick()
            }
        }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(1, records.single().metrics["Campo"])
    }

    private companion object {
        const val SEED = 34L
    }
}
