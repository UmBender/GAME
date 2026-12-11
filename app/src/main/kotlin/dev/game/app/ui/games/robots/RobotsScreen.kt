package dev.game.app.ui.games.robots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.robots.Direction
import dev.game.core.games.robots.RobotsAction
import dev.game.core.games.robots.RobotsGame
import dev.game.core.games.robots.RobotsParams
import dev.game.core.games.robots.RobotsState

/** Sliding robots and its screen; the result screen lists a minimal solution. */
val robotsPlayable: PlayableGame<RobotsParams, RobotsState, RobotsAction> =
    PlayableGame(
        RobotsGame(),
        icon = R.drawable.ic_game_sliding_robots,
        reveal = { solutionText(it) },
    ) { state, onAction -> RobotsScreen(state, onAction) }

/** The move counter, the board, the direction arrows and the match buttons. */
@Composable
fun RobotsScreen(
    state: RobotsState,
    onAction: (RobotsAction) -> Unit,
) {
    // The selection stays after a move, so a robot can be moved again at once.
    var selected by remember { mutableStateOf<Int?>(null) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.robots_counter, state.moves, state.par),
            style = MaterialTheme.typography.titleMedium,
        )
        BoxWithConstraints(
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            RobotsBoardView(
                state = state,
                selected = selected,
                onSelect = { selected = it },
                onSwipe = { robot, direction ->
                    selected = robot
                    onAction(RobotsAction.Move(robot, direction))
                },
                modifier = Modifier.size(minOf(maxWidth, maxHeight)),
            )
        }
        Arrows(enabled = selected != null) { direction ->
            selected?.let { onAction(RobotsAction.Move(it, direction)) }
        }
        MatchButtons(onAction)
    }
}

@Composable
private fun Arrows(
    enabled: Boolean,
    onMove: (Direction) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (direction in listOf(Direction.LEFT, Direction.UP, Direction.DOWN, Direction.RIGHT)) {
            val description = stringResource(R.string.robots_move, stringResource(direction.way))
            FilledTonalButton(
                onClick = { onMove(direction) },
                enabled = enabled,
                modifier = Modifier.weight(1f).semantics { contentDescription = description },
            ) {
                Text(text = direction.arrow, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
private fun MatchButtons(onAction: (RobotsAction) -> Unit) {
    val buttons =
        listOf(
            R.string.robots_undo to RobotsAction.Undo,
            R.string.robots_restart to RobotsAction.Restart,
            R.string.robots_give_up to RobotsAction.GiveUp,
        )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((label, action) in buttons) {
            OutlinedButton(
                onClick = { onAction(action) },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                Text(stringResource(label))
            }
        }
    }
}

/** "Uma solução mínima:" and one numbered line per move of the stored solution. */
@Composable
private fun solutionText(params: RobotsParams): String {
    val lines =
        params.solution.mapIndexed { index, move ->
            val color = stringResource(robotNames[move.robot]).replaceFirstChar { it.uppercase() }
            stringResource(R.string.robots_solution_step, index + 1, color, stringResource(move.direction.way))
        }
    return stringResource(R.string.robots_solution, lines.joinToString("\n"))
}

private val Direction.way: Int
    get() =
        when (this) {
            Direction.UP -> R.string.robots_up
            Direction.DOWN -> R.string.robots_down
            Direction.LEFT -> R.string.robots_left
            Direction.RIGHT -> R.string.robots_right
        }

private val Direction.arrow: String
    get() =
        when (this) {
            Direction.UP -> "↑"
            Direction.DOWN -> "↓"
            Direction.LEFT -> "←"
            Direction.RIGHT -> "→"
        }
