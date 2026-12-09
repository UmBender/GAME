package dev.game.app.ui.grid

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GridBoardTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val taps = mutableListOf<Cell>()

    /** Shows [grid] in a [width] × [height] space; a [locked] board is not enabled. */
    private fun show(
        grid: Grid<Int>,
        width: Dp = 300.dp,
        height: Dp = 1_000.dp,
        locked: Boolean = false,
    ) {
        compose.setContent {
            Box(Modifier.size(width, height)) {
                GridBoard(
                    grid = grid,
                    onTap = { taps += it },
                    modifier = Modifier.testTag("board"),
                    enabled = !locked,
                ) { _, value -> Text("$value") }
            }
        }
    }

    private fun grid(
        rows: Int,
        cols: Int,
    ) = Grid.of(rows, cols) { 10 * it.row + it.col }

    @Test
    fun `tap reports cell coordinates`() {
        show(grid(rows = 3, cols = 3))

        compose.onNodeWithContentDescription("Linha 2, coluna 3").performClick()
        compose.onNodeWithContentDescription("Linha 1, coluna 1").performClick()

        assertEquals(listOf(Cell(1, 2), Cell(0, 0)), taps)
    }

    @Test
    fun `board fits screen width`() {
        show(grid(rows = 3, cols = 4), width = 300.dp, height = 1_000.dp)

        compose.onNodeWithTag("board").assertWidthIsEqualTo(300.dp).assertHeightIsEqualTo(225.dp)
        compose
            .onNodeWithContentDescription("Linha 3, coluna 4")
            .assertWidthIsEqualTo(75.dp)
            .assertHeightIsEqualTo(75.dp)
    }

    @Test
    fun `board shrinks to fit a short screen`() {
        show(grid(rows = 4, cols = 4), width = 400.dp, height = 200.dp)

        compose.onNodeWithTag("board").assertWidthIsEqualTo(200.dp).assertHeightIsEqualTo(200.dp)
        compose
            .onNodeWithContentDescription("Linha 4, coluna 4")
            .assertWidthIsEqualTo(50.dp)
            .assertHeightIsEqualTo(50.dp)
    }

    @Test
    fun `disabled board ignores taps`() {
        show(grid(rows = 2, cols = 2), locked = true)

        compose.onNodeWithContentDescription("Linha 1, coluna 2").performClick()

        assertEquals(emptyList<Cell>(), taps)
    }

    @Test
    fun `cells expose row and column`() {
        show(grid(rows = 3, cols = 4))

        compose.onAllNodesWithContentDescription("Linha ", substring = true).assertCountEquals(12)
        for (row in 0 until 3) {
            for (col in 0 until 4) {
                compose
                    .onNodeWithContentDescription("Linha ${row + 1}, coluna ${col + 1}")
                    .assert(hasText("${10 * row + col}"))
            }
        }
    }
}
