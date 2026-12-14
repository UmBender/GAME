package dev.game.app.ui.games.blindmaze

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.flash.FlashHost
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.flash.FlashInput
import dev.game.core.flash.FlashPhase
import dev.game.core.flash.FlashPhases
import dev.game.core.games.blindmaze.BlindMazeAction
import dev.game.core.games.blindmaze.BlindMazeGame
import dev.game.core.games.blindmaze.BlindMazeParams
import dev.game.core.games.blindmaze.BlindMazeRules
import dev.game.core.games.blindmaze.BlindMazeState
import dev.game.core.games.blindmaze.MazeWall
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Blind maze game and its screen; reveals the solution path on result (ADR-T10-1). */
val blindMazePlayable: PlayableGame<BlindMazeParams, BlindMazeState, BlindMazeAction> =
    PlayableGame(
        BlindMazeGame(),
        icon = R.drawable.ic_game_blind_maze,
        reveal = { params -> blindMazeReveal(params) },
    ) { state, onAction -> BlindMazeScreen(state, onAction) }

/** Displays the maze flash phase, then navigation with hidden interior walls and bump counter. */
@Composable
fun BlindMazeScreen(
    state: BlindMazeState,
    onAction: (BlindMazeAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val phases =
        remember(state.walls, state.start, state.exit, state.displayMillis) {
            FlashPhases(state.flashConfig, clock)
        }
    val startedAt = remember(phases) { clock.nowMillis() }
    val lost = state.gaveUp || state.bumps > state.bumpLimit
    val finished = lost || state.current == state.exit

    FlashHost(phases) { phase, onInput ->
        val memorizing = phase is FlashPhase.Memorize
        val visibleWalls = if (memorizing || lost) state.walls else state.revealedWalls
        val boardEnabled = !memorizing && !finished

        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(HEADER_SPACING_DP.dp),
        ) {
            Header(
                state = state,
                memorizing = memorizing,
                finished = finished,
                onGiveUp = { onAction(BlindMazeAction.GiveUp) },
            )
            GridBoard(
                grid = Grid.of(state.side, state.side) { it },
                onTap = { cell ->
                    if (onInput() == FlashInput.Accepted && !finished) {
                        onAction(BlindMazeAction.Tap(cell = cell, atMillis = clock.nowMillis() - startedAt))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = boardEnabled,
            ) { cell, _ ->
                MazeCell(
                    cell = cell,
                    state = state,
                    visibleWalls = visibleWalls,
                    memorizing = memorizing,
                )
            }
        }
    }
}

@Composable
private fun Header(
    state: BlindMazeState,
    memorizing: Boolean,
    finished: Boolean,
    onGiveUp: () -> Unit,
) {
    val bumpsLeft = maxOf(0, state.bumpLimit - state.bumps)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            val statusText =
                if (memorizing) {
                    stringResource(R.string.blind_maze_memorize)
                } else {
                    stringResource(R.string.blind_maze_steps, state.steps)
                }
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.blind_maze_bumps_left, bumpsLeft),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        OutlinedButton(onClick = onGiveUp, enabled = !finished) {
            Text(stringResource(R.string.blind_maze_give_up))
        }
    }
}

private enum class CellRole(
    val mark: String,
) {
    CURRENT("●"),
    EXIT("◆"),
    START("○"),
    EMPTY(""),
}

private fun roleOf(
    cell: Cell,
    state: BlindMazeState,
): CellRole =
    when (cell) {
        state.current -> CellRole.CURRENT
        state.exit -> CellRole.EXIT
        state.start -> CellRole.START
        else -> CellRole.EMPTY
    }

@Composable
private fun MazeCell(
    cell: Cell,
    state: BlindMazeState,
    visibleWalls: Set<MazeWall>,
    memorizing: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val role = roleOf(cell, state)
    val (fill, ink) =
        when (role) {
            CellRole.CURRENT -> colors.primary to colors.onPrimary
            CellRole.EXIT -> colors.tertiaryContainer to colors.onTertiaryContainer
            CellRole.START -> colors.secondaryContainer to colors.onSecondaryContainer
            CellRole.EMPTY -> colors.surfaceVariant to colors.onSurfaceVariant
        }
    val interiorWalls = visibleWallSides(cell, state.side, visibleWalls)
    val description = cellDescription(role, interiorWalls)
    val shape = RoundedCornerShape(CELL_CORNER_DP.dp)

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .mazeWalls(
                    cell = cell,
                    side = state.side,
                    visibleWalls = visibleWalls,
                    revealedWalls = state.revealedWalls,
                    memorizing = memorizing,
                    perimeterColor = colors.onSurface,
                    revealedColor = colors.error,
                ).clip(shape)
                .background(fill)
                .semantics { stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (role.mark.isNotEmpty()) {
            Text(
                text = role.mark,
                color = ink,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

private enum class WallSide {
    NORTH,
    SOUTH,
    WEST,
    EAST,
}

private fun visibleWallSides(
    cell: Cell,
    side: Int,
    visibleWalls: Set<MazeWall>,
): List<WallSide> =
    buildList {
        if (cell.row > 0 && BlindMazeRules.hasWall(visibleWalls, cell, Cell(cell.row - 1, cell.col))) {
            add(WallSide.NORTH)
        }
        if (cell.row + 1 < side && BlindMazeRules.hasWall(visibleWalls, cell, Cell(cell.row + 1, cell.col))) {
            add(WallSide.SOUTH)
        }
        if (cell.col > 0 && BlindMazeRules.hasWall(visibleWalls, cell, Cell(cell.row, cell.col - 1))) {
            add(WallSide.WEST)
        }
        if (cell.col + 1 < side && BlindMazeRules.hasWall(visibleWalls, cell, Cell(cell.row, cell.col + 1))) {
            add(WallSide.EAST)
        }
    }

@Composable
private fun cellDescription(
    role: CellRole,
    interiorWalls: List<WallSide>,
): String {
    val base =
        when (role) {
            CellRole.CURRENT -> stringResource(R.string.blind_maze_cell_current)
            CellRole.EXIT -> stringResource(R.string.blind_maze_cell_exit)
            CellRole.START -> stringResource(R.string.blind_maze_cell_start)
            CellRole.EMPTY -> stringResource(R.string.blind_maze_cell_empty)
        }
    if (interiorWalls.isEmpty()) return base
    val wallLabels =
        interiorWalls.map { side ->
            when (side) {
                WallSide.NORTH -> stringResource(R.string.blind_maze_wall_north)
                WallSide.SOUTH -> stringResource(R.string.blind_maze_wall_south)
                WallSide.WEST -> stringResource(R.string.blind_maze_wall_west)
                WallSide.EAST -> stringResource(R.string.blind_maze_wall_east)
            }
        }
    return stringResource(R.string.blind_maze_cell_walls, base, wallLabels.joinToString(", "))
}

@Suppress("LongParameterList")
private fun Modifier.mazeWalls(
    cell: Cell,
    side: Int,
    visibleWalls: Set<MazeWall>,
    revealedWalls: Set<MazeWall>,
    memorizing: Boolean,
    perimeterColor: Color,
    revealedColor: Color,
): Modifier {
    val lines =
        mazeWallLines(
            cell = cell,
            side = side,
            visibleWalls = visibleWalls,
            revealedWalls = revealedWalls,
            memorizing = memorizing,
            perimeterColor = perimeterColor,
            revealedColor = revealedColor,
        )
    return drawBehind {
        val gap = CELL_GAP_DP.dp.toPx()
        val stroke = WALL_STROKE_DP.dp.toPx()
        val outer = Size(size.width + 2 * gap, size.height + 2 * gap)

        fun at(corner: Offset): Offset = Offset(corner.x * outer.width - gap, corner.y * outer.height - gap)

        lines.forEach { (from, to, color) ->
            drawLine(color, at(from), at(to), stroke, cap = StrokeCap.Square)
        }
    }
}

@Suppress("LongParameterList")
private fun mazeWallLines(
    cell: Cell,
    side: Int,
    visibleWalls: Set<MazeWall>,
    revealedWalls: Set<MazeWall>,
    memorizing: Boolean,
    perimeterColor: Color,
    revealedColor: Color,
): List<Triple<Offset, Offset, Color>> {
    val topLeft = Offset(0f, 0f)
    val topRight = Offset(1f, 0f)
    val bottomLeft = Offset(0f, 1f)
    val bottomRight = Offset(1f, 1f)
    val specs =
        listOf(
            EdgeSpec(cell.row - 1, cell.col, cell.row == 0, topLeft, topRight),
            EdgeSpec(cell.row + 1, cell.col, cell.row == side - 1, bottomLeft, bottomRight),
            EdgeSpec(cell.row, cell.col - 1, cell.col == 0, topLeft, bottomLeft),
            EdgeSpec(cell.row, cell.col + 1, cell.col == side - 1, topRight, bottomRight),
        )
    return specs.mapNotNull { edge ->
        if (edge.isPerimeter) {
            Triple(edge.from, edge.to, perimeterColor)
        } else {
            val wall = MazeWall.between(cell, Cell(edge.neighborRow, edge.neighborCol))
            if (wall in visibleWalls) {
                val color = if (!memorizing && wall in revealedWalls) revealedColor else perimeterColor
                Triple(edge.from, edge.to, color)
            } else {
                null
            }
        }
    }
}

private data class EdgeSpec(
    val neighborRow: Int,
    val neighborCol: Int,
    val isPerimeter: Boolean,
    val from: Offset,
    val to: Offset,
)

@Composable
private fun blindMazeReveal(params: BlindMazeParams): String {
    val path = BlindMazeRules.findPath(params.side, params.start, params.exit, params.walls).orEmpty()
    val formatted = path.joinToString(" → ") { "(${it.row + 1}, ${it.col + 1})" }
    return stringResource(R.string.blind_maze_reveal, formatted)
}

private const val HEADER_SPACING_DP = 12
private const val CELL_CORNER_DP = 6
private const val CELL_GAP_DP = 2
private const val WALL_STROKE_DP = 3
