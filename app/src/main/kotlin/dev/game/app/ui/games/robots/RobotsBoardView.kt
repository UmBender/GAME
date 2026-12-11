package dev.game.app.ui.games.robots

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.core.games.robots.Direction
import dev.game.core.games.robots.RobotsBoard
import dev.game.core.games.robots.RobotsState
import dev.game.core.grid.Grid
import kotlin.math.abs

/** The names of the robots, by index; robot 0 is the one that must reach the target. */
internal val robotNames = listOf(R.string.robots_red, R.string.robots_blue, R.string.robots_green)

private const val RED = 0xFFC62828
private const val BLUE = 0xFF1565C0
private const val GREEN = 0xFF2E7D32
private val robotColors = listOf(Color(RED), Color(BLUE), Color(GREEN))

private val WallWidth = 5.dp
private const val CELL_CORNER = 4

/**
 * The grid with its thick walls: the target is marked in the color of robot
 * 0, a tap on a robot selects it and a swipe over a robot moves it.
 */
@Composable
internal fun RobotsBoardView(
    state: RobotsState,
    selected: Int?,
    onSelect: (Int) -> Unit,
    onSwipe: (Int, Direction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val side = state.board.side
    val wall = MaterialTheme.colorScheme.onSurface
    GridBoard(
        grid = Grid.of(side, side) { state.robots.indexOf(it) },
        onTap = { cell ->
            state.robots
                .indexOf(cell)
                .takeIf { it >= 0 }
                ?.let(onSelect)
        },
        modifier =
            modifier.drawWithContent {
                drawContent()
                drawWalls(state.board, wall)
            },
    ) { cell, robot ->
        val isTarget = cell == state.target
        val description = cellDescription(robot, isTarget, robot == selected)
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(CELL_CORNER.dp))
                    .then(
                        if (isTarget) {
                            Modifier.border(3.dp, robotColors.first(), RoundedCornerShape(CELL_CORNER.dp))
                        } else {
                            Modifier
                        },
                    ).semantics { stateDescription = description },
        ) {
            if (robot >= 0) {
                Robot(robot, robot == selected) { onSwipe(robot, it) }
            }
        }
    }
}

@Composable
private fun Robot(
    robot: Int,
    selected: Boolean,
    onSwipe: (Direction) -> Unit,
) {
    val swipe by rememberUpdatedState(onSwipe)
    val ring = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .pointerInput(robot) {
                    var drag = Offset.Zero
                    detectDragGestures(
                        onDragStart = { drag = Offset.Zero },
                        onDragEnd = { directionOf(drag)?.let(swipe) },
                    ) { change, amount ->
                        change.consume()
                        drag += amount
                    }
                }.padding(3.dp)
                .background(robotColors[robot], CircleShape)
                .border(3.dp, ring, CircleShape),
    )
}

/** The axis the finger moved most along, or null when it came back to where it began. */
private fun directionOf(drag: Offset): Direction? =
    when {
        drag == Offset.Zero -> null
        abs(drag.x) > abs(drag.y) -> if (drag.x > 0) Direction.RIGHT else Direction.LEFT
        else -> if (drag.y > 0) Direction.DOWN else Direction.UP
    }

/** What the screen reader says of a cell holding [robot] (negative when empty). */
@Composable
private fun cellDescription(
    robot: Int,
    isTarget: Boolean,
    selected: Boolean,
): String {
    if (robot < 0) return stringResource(if (isTarget) R.string.robots_target else R.string.robots_empty)
    val name = stringResource(R.string.robots_robot, stringResource(robotNames[robot]))
    val onTarget = if (isTarget) stringResource(R.string.robots_on_target) else ""
    val chosen = if (selected) stringResource(R.string.robots_selected) else ""
    return name + onTarget + chosen
}

/** The edge of the board and every wall, as thick lines between the cells. */
private fun DrawScope.drawWalls(
    board: RobotsBoard,
    color: Color,
) {
    val cell = size.minDimension / board.side
    val width = WallWidth.toPx()

    fun line(
        fromCol: Int,
        fromRow: Int,
        toCol: Int,
        toRow: Int,
    ) {
        drawLine(
            color = color,
            start = Offset(fromCol * cell, fromRow * cell),
            end = Offset(toCol * cell, toRow * cell),
            strokeWidth = width,
            cap = StrokeCap.Round,
        )
    }

    for (wall in board.wallsRight) line(wall.col + 1, wall.row, wall.col + 1, wall.row + 1)
    for (wall in board.wallsBelow) line(wall.col, wall.row + 1, wall.col + 1, wall.row + 1)
    drawRect(
        color = color,
        size = size.copy(width = cell * board.side, height = cell * board.side),
        style = Stroke(width),
    )
}
