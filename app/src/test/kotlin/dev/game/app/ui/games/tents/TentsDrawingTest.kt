package dev.game.app.ui.games.tents

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.core.games.tents.CellMark
import dev.game.core.games.tents.TentsState
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Draws the Tents and Trees board with native graphics to verify cell and hidden-clue rendering. */
@Config(qualifiers = "w360dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
class TentsDrawingTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun cellPixels(cell: Cell): List<Int> =
        compose
            .onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")
            .captureToImage()
            .toPixelMap()
            .buffer
            .toList()

    @Test
    fun `trees tents conflicts grass and hidden clues render distinctly`() {
        val trees = Grid.of(4, 4) { it == Cell(0, 0) }
        val marks =
            Grid
                .of(4, 4) { CellMark.EMPTY }
                .set(Cell(0, 2), CellMark.TENT)
                .set(Cell(1, 2), CellMark.GRASS)
                .set(Cell(2, 0), CellMark.TENT)
                .set(Cell(2, 1), CellMark.TENT)
        val state =
            TentsState(
                trees = trees,
                marks = marks,
                rowTargets = listOf(1, null, 1, 0),
                colTargets = listOf(null, 1, 1, 0),
            )

        compose.setContent { TentsScreen(state) {} }

        val treePixels = cellPixels(Cell(0, 0))
        val tentPixels = cellPixels(Cell(0, 2))
        val grassPixels = cellPixels(Cell(1, 2))
        val conflictPixels = cellPixels(Cell(2, 0))
        val emptyPixels = cellPixels(Cell(1, 1))

        assertTrue(PINE_GREEN in treePixels)
        assertTrue(TENT_BROWN in tentPixels)
        assertTrue(GRASS_GREEN in grassPixels)
        assertNotEquals(tentPixels, conflictPixels)
        assertNotEquals(emptyPixels, treePixels)
        assertNotEquals(emptyPixels, tentPixels)
        assertNotEquals(emptyPixels, grassPixels)
        compose.onNodeWithContentDescription("Pista linha 1: 1").assertIsDisplayed()
        compose.onNodeWithContentDescription("Pista linha 2: 0").assertDoesNotExist()
    }

    private companion object {
        const val PINE_GREEN = 0xFF2E7D32.toInt()
        const val TENT_BROWN = 0xFFD84315.toInt()
        const val GRASS_GREEN = 0xFF558B2F.toInt()
    }
}
