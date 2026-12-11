package dev.game.app.ui.games.lamps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.lamps.LampsAction
import dev.game.core.games.lamps.LampsGame
import dev.game.core.games.lamps.LampsMark
import dev.game.core.games.lamps.LampsParams
import dev.game.core.games.lamps.LampsRules
import dev.game.core.games.lamps.LampsSquare
import dev.game.core.games.lamps.LampsState
import dev.game.core.grid.Cell

/** Light up and its screen; the result reveals one solution (ADR-T10-1). */
val lampsPlayable: PlayableGame<LampsParams, LampsState, LampsAction> =
    PlayableGame(
        LampsGame(),
        icon = R.drawable.ic_game_lamps,
        reveal = { stringResource(R.string.lamps_reveal, solutionRows(it.answer)) },
    ) { state, onAction -> LampsScreen(state, onAction) }

/** The lamps of [answer] as "row: cols; …", counted from 1; rows without a lamp are left out. */
private fun solutionRows(answer: Set<Cell>): String =
    answer.groupBy { it.row }.entries.sortedBy { it.key }.joinToString("; ") { (row, cells) ->
        "${row + 1}: ${cells.map { it.col + 1 }.sorted().joinToString()}"
    }

/** The tap counter and give-up button above the board; each cell tells the screen reader its state. */
@Composable
fun LampsScreen(
    state: LampsState,
    onAction: (LampsAction) -> Unit,
) {
    val lit = LampsRules.lit(state.board)
    val conflicts = LampsRules.conflicts(state.board)
    val overfilled = LampsRules.overfilled(state.board)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.lamps_counter, state.taps),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(LampsAction.GiveUp) }) {
                Text(stringResource(R.string.lamps_give_up))
            }
        }
        GridBoard(
            grid = state.board,
            onTap = { if (state.board[it] is LampsSquare.White) onAction(LampsAction.Tap(it)) },
            modifier = Modifier.fillMaxWidth(),
        ) { cell, square ->
            when (square) {
                is LampsSquare.White -> WhiteCell(square.mark, lit = cell in lit, conflict = cell in conflicts)
                is LampsSquare.Wall -> WallCell(square.number, overfilled = cell in overfilled)
            }
        }
    }
}

/** A white cell: pale when lit, red under a lamp in conflict, with its lamp or dot. */
@Composable
private fun WhiteCell(
    mark: LampsMark,
    lit: Boolean,
    conflict: Boolean,
) {
    val description =
        stringResource(
            when (mark) {
                LampsMark.EMPTY -> if (lit) R.string.lamps_empty_lit else R.string.lamps_empty
                LampsMark.LAMP -> if (conflict) R.string.lamps_lamp_conflict else R.string.lamps_lamp
                LampsMark.DOT -> if (lit) R.string.lamps_dot_lit else R.string.lamps_dot
            },
        )
    val background =
        when {
            conflict -> ErrorRed
            lit -> LitYellow
            else -> UnlitGray
        }
    Square(background, description) {
        when (mark) {
            LampsMark.EMPTY -> Unit
            LampsMark.LAMP -> Disc(LampAmber, LAMP_SIZE)
            LampsMark.DOT -> Disc(Color.Black, DOT_SIZE)
        }
    }
}

/** A black wall with its number in white, red when it has too many lamps beside it. */
@Composable
private fun WallCell(
    number: Int?,
    overfilled: Boolean,
) {
    val description =
        when {
            number == null -> stringResource(R.string.lamps_wall)
            overfilled -> stringResource(R.string.lamps_wall_overfilled, number)
            else -> stringResource(R.string.lamps_wall_number, number)
        }
    Square(if (overfilled) ErrorRed else Color.Black, description) {
        if (number != null) {
            Text(text = number.toString(), color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Square(
    background: Color,
    description: String,
    content: @Composable () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(SQUARE_CORNER.dp))
                .background(background)
                .semantics { stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** A disc filling [fraction] of its cell, rimmed in black to stand out on any background. */
@Composable
private fun Disc(
    color: Color,
    fraction: Float,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize(fraction)
                .background(color, CircleShape)
                .border(1.dp, Color.Black, CircleShape),
    )
}

private val LitYellow = Color(color = 0xFFFFF59D)
private val UnlitGray = Color(color = 0xFF9E9E9E)
private val ErrorRed = Color(color = 0xFFC62828)
private val LampAmber = Color(color = 0xFFFFB300)
private const val LAMP_SIZE = 0.7f
private const val DOT_SIZE = 0.25f
private const val SQUARE_CORNER = 3
