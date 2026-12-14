package dev.game.app.ui.games.cornerqueen

import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.cornerqueen.CornerQueenAction
import dev.game.core.games.cornerqueen.CornerQueenGame
import dev.game.core.games.cornerqueen.CornerQueenParams
import dev.game.core.games.cornerqueen.CornerQueenRules
import dev.game.core.games.cornerqueen.CornerQueenState
import dev.game.core.games.cornerqueen.CornerQueenStrategy
import dev.game.core.games.cornerqueen.CornerQueenTheory
import dev.game.core.games.cornerqueen.QueenPos
import dev.game.core.games.cornerqueen.Turn
import dev.game.core.grid.Grid

/** Corner Queen against the app and its screen; reveals a winning initial move (ADR-T10-1). */
val cornerQueenPlayable: PlayableGame<CornerQueenParams, CornerQueenState, CornerQueenAction> =
    PlayableGame(
        CornerQueenGame(),
        icon = R.drawable.ic_game_corner_queen,
        reveal = { params -> cornerQueenReveal(params) },
    ) { state, onAction -> CornerQueenScreen(state, onAction) }

/** How long the app pauses before its reply shows, read from the match clock (ADR-T14-1). */
const val APP_REPLY_PAUSE_MILLIS = 800L

/** How long cold cells stay highlighted at the start of levels 1 and 2, read from the match clock. */
const val HINT_DURATION_MILLIS = 3_000L

/** Displays the queen board, reachable squares, cold-cell hint on early levels, and turn banner. */
@Composable
fun CornerQueenScreen(
    state: CornerQueenState,
    onAction: (CornerQueenAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val act by rememberUpdatedState(onAction)
    val finished = state.gaveUp || state.queen == QueenPos(0, 0)
    val playerTurn = !finished && state.turn == Turn.PLAYER

    var hintActive by remember(state.showHint) { mutableStateOf(state.showHint) }
    if (hintActive) {
        LaunchedEffect(Unit) {
            val start = clock.nowMillis()
            while (clock.nowMillis() - start < HINT_DURATION_MILLIS) {
                withFrameNanos { }
            }
            hintActive = false
        }
    }

    if (!finished && state.turn == Turn.APP) {
        LaunchedEffect(state) {
            val start = clock.nowMillis()
            while (clock.nowMillis() - start < APP_REPLY_PAUSE_MILLIS) {
                withFrameNanos { }
            }
            act(CornerQueenAction.Reply)
        }
    }

    val reachable =
        remember(state.queen, playerTurn) {
            if (playerTurn) CornerQueenRules.reachableMoves(state.queen).toSet() else emptySet()
        }
    val coldPositions =
        remember(state.side, hintActive) {
            if (hintActive) CornerQueenTheory.coldPositions(state.side) else emptySet()
        }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(HEADER_SPACING_DP.dp),
    ) {
        Header(state = state, onGiveUp = { act(CornerQueenAction.GiveUp) })
        GridBoard(
            grid = Grid.of(state.side, state.side) { QueenPos.fromCell(it, state.side) },
            onTap = { cell ->
                val target = QueenPos.fromCell(cell, state.side)
                if (playerTurn && target in reachable) {
                    act(CornerQueenAction.Move(target))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = playerTurn,
        ) { cell, pos ->
            CornerQueenCell(
                isDarkSquare = (cell.row + cell.col) % 2 == 1,
                isQueen = pos == state.queen,
                isCorner = pos == QueenPos(0, 0),
                isReachable = pos in reachable,
                isColdHint = pos in coldPositions,
            )
        }
    }
}

@Composable
private fun Header(
    state: CornerQueenState,
    onGiveUp: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            val turnLabel =
                if (state.turn == Turn.PLAYER) {
                    R.string.corner_queen_your_turn
                } else {
                    R.string.corner_queen_app_turn
                }
            Text(
                text = stringResource(turnLabel),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.corner_queen_moves, state.playerMoves),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        OutlinedButton(onClick = onGiveUp) {
            Text(stringResource(R.string.corner_queen_give_up))
        }
    }
}

@Composable
private fun CornerQueenCell(
    isDarkSquare: Boolean,
    isQueen: Boolean,
    isCorner: Boolean,
    isReachable: Boolean,
    isColdHint: Boolean,
) {
    val description =
        cellStateDescription(
            isQueen = isQueen,
            isCorner = isCorner,
            isReachable = isReachable,
            isColdHint = isColdHint,
        )
    val colors = MaterialTheme.colorScheme
    val baseColor =
        colors.surfaceVariant.copy(
            alpha = if (isDarkSquare) CHECKER_DARK_ALPHA else CHECKER_LIGHT_ALPHA,
        )
    val coldColor = colors.tertiary.copy(alpha = COLD_HINT_ALPHA)
    val cornerColor = colors.secondary
    val reachableColor = colors.primary
    val queenFill = colors.primary
    val queenCenter = colors.onPrimary

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(percent = CELL_CORNER_PERCENT))
                .background(baseColor)
                .semantics { stateDescription = description },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minSide = size.minDimension
            if (isColdHint) {
                drawRect(color = coldColor)
            }
            if (isCorner) {
                drawCircle(
                    color = cornerColor,
                    radius = minSide * CORNER_RING_FRACTION,
                    style = Stroke(width = minSide * STROKE_WIDTH_FRACTION),
                )
            }
            if (isReachable) {
                drawCircle(
                    color = reachableColor,
                    radius = minSide * REACHABLE_DOT_FRACTION,
                )
            }
            if (isQueen) {
                drawCircle(
                    color = queenFill,
                    radius = minSide * QUEEN_RADIUS_FRACTION,
                )
                drawCircle(
                    color = queenCenter,
                    radius = minSide * QUEEN_INNER_FRACTION,
                )
            }
        }
    }
}

@Composable
private fun cellStateDescription(
    isQueen: Boolean,
    isCorner: Boolean,
    isReachable: Boolean,
    isColdHint: Boolean,
): String {
    val tags =
        buildList {
            if (isQueen) add(stringResource(R.string.corner_queen_cell_queen))
            if (isCorner) add(stringResource(R.string.corner_queen_cell_corner))
            if (isReachable) add(stringResource(R.string.corner_queen_cell_reachable))
            if (isColdHint) add(stringResource(R.string.corner_queen_cell_cold))
        }
    return if (tags.isEmpty()) stringResource(R.string.corner_queen_cell_empty) else tags.joinToString(", ")
}

@Composable
private fun cornerQueenReveal(params: CornerQueenParams): String {
    val best = CornerQueenStrategy.reply(params.start)
    return stringResource(R.string.corner_queen_reveal, params.start.x, params.start.y, best.x, best.y)
}

private const val HEADER_SPACING_DP = 12
private const val CELL_CORNER_PERCENT = 15
private const val CHECKER_LIGHT_ALPHA = 0.35f
private const val CHECKER_DARK_ALPHA = 0.7f
private const val COLD_HINT_ALPHA = 0.35f
private const val CORNER_RING_FRACTION = 0.40f
private const val REACHABLE_DOT_FRACTION = 0.18f
private const val QUEEN_RADIUS_FRACTION = 0.36f
private const val QUEEN_INNER_FRACTION = 0.14f
private const val STROKE_WIDTH_FRACTION = 0.10f
