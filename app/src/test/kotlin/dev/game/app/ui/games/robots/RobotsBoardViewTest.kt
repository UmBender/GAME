package dev.game.app.ui.games.robots

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.core.games.robots.Direction
import dev.game.core.games.robots.RobotsBoard
import dev.game.core.games.robots.RobotsState
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The board alone, on a hand-made state: 320 dp on an mdpi screen, so each cell is 40 px. */
@Config(qualifiers = "w360dp-h640dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
class RobotsBoardViewTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val state =
        RobotsState(
            board = RobotsBoard(side = 8, wallsRight = setOf(Cell(1, 1)), wallsBelow = setOf(Cell(4, 4))),
            start = listOf(Cell(3, 3)),
            target = Cell(7, 7),
            par = 2,
        )
    private val swipes = mutableListOf<Pair<Int, Direction>>()
    private var wall = Color.Unspecified

    private fun showBoard() {
        compose.setContent {
            wall = MaterialTheme.colorScheme.onSurface
            RobotsBoardView(
                state = state,
                selected = null,
                onSelect = {},
                onSwipe = { robot, direction -> swipes += robot to direction },
                modifier = Modifier.size(320.dp),
            )
        }
    }

    @Test
    fun `walls are drawn between the cells`() {
        showBoard()

        val pixels = compose.onRoot().captureToImage().toPixelMap()

        // Right of (1, 1), below (4, 4) and the left edge of the board.
        assertEquals(wall, pixels[80, 60])
        assertEquals(wall, pixels[180, 200])
        assertEquals(wall, pixels[1, 60])
        // No wall right of (1, 2).
        assertNotEquals(wall, pixels[120, 60])
    }

    @Test
    fun `a swipe moves the robot along the axis of the finger`() {
        showBoard()
        val robot = compose.onNodeWithContentDescription("Linha 4, coluna 4")

        for (delta in listOf(Offset(0f, -80f), Offset(0f, 80f), Offset(-80f, 10f), Offset(80f, -10f))) {
            robot.performTouchInput { swipe(center, center + delta) }
        }
        compose.waitForIdle()

        assertEquals(listOf(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT), swipes.map { it.second })
        assertEquals(listOf(0, 0, 0, 0), swipes.map { it.first })
    }
}
