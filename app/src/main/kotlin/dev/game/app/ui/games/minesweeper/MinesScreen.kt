package dev.game.app.ui.games.minesweeper

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.minesweeper.MinesAction
import dev.game.core.games.minesweeper.MinesGame
import dev.game.core.games.minesweeper.MinesParams
import dev.game.core.games.minesweeper.MinesRules
import dev.game.core.games.minesweeper.MinesState
import dev.game.core.grid.Cell

/** Minesweeper and its screen. */
val minesweeperPlayable: PlayableGame<MinesParams, MinesState, MinesAction> =
    PlayableGame(
        MinesGame(),
        icon = R.drawable.ic_game_minesweeper,
    ) { state, onAction -> MinesScreen(state, onAction) }

/** The field, scrolling both ways, with the mines left counter (T34). */
@Composable
fun MinesScreen(
    state: MinesState,
    onAction: (MinesAction) -> Unit,
) {
    val firstOpening = remember(state.board, state.start) { MinesRules.reveal(state.board, state.start, emptySet()) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.mines_left, state.board.mines.size - state.flags.size),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(MinesAction.GiveUp) }) {
                Text(stringResource(R.string.mines_give_up))
            }
        }
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(CELL_GAP.dp),
            ) {
                for (row in 0 until state.board.rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(CELL_GAP.dp)) {
                        for (col in 0 until state.board.cols) {
                            val cell = Cell(row, col)
                            MineCell(state, cell, highlighted = cell in firstOpening, onAction = onAction)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MineCell(
    state: MinesState,
    cell: Cell,
    highlighted: Boolean,
    onAction: (MinesAction) -> Unit,
) {
    val open = cell in state.open
    val count = state.board.count(cell)
    val label = cellLabel(state, cell, open, count)
    val description = stringResource(R.string.mines_cell, cell.row + 1, cell.col + 1, label)
    val colors = MaterialTheme.colorScheme
    val background = cellBackground(state, cell, open, highlighted)
    val tap = { onAction(if (open) MinesAction.Chord(cell) else MinesAction.Open(cell)) }
    val longPress = { onAction(MinesAction.Flag(cell)) }
    Box(
        modifier =
            Modifier
                .size(CELL_SIZE.dp)
                .background(background)
                .combinedClickable(onClick = tap, onLongClick = longPress)
                .semantics { contentDescription = description }
                .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            cell == state.exploded -> {
                Text("✹", color = colors.onError)
            }

            cell in state.flags -> {
                Text("⚑", color = colors.error, fontWeight = FontWeight.Bold)
            }

            open && count > 0 -> {
                Text(
                    count.toString(),
                    color = colorResource(NUMBER_COLORS[count - 1]),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun cellLabel(
    state: MinesState,
    cell: Cell,
    open: Boolean,
    count: Int,
): String =
    when {
        cell == state.exploded -> stringResource(R.string.mines_mine)
        cell in state.flags -> stringResource(R.string.mines_flag)
        !open -> stringResource(R.string.mines_closed)
        count == 0 -> stringResource(R.string.mines_empty)
        else -> count.toString()
    }

@Composable
private fun cellBackground(
    state: MinesState,
    cell: Cell,
    open: Boolean,
    highlighted: Boolean,
): Color {
    val colors = MaterialTheme.colorScheme
    return when {
        cell == state.exploded -> colors.error
        !open -> colors.primaryContainer
        highlighted -> colors.tertiaryContainer
        else -> colors.surfaceVariant
    }
}

private const val CELL_SIZE = 34
private const val CELL_GAP = 2

/** One distinct colour per number, 1 to 8. */
private val NUMBER_COLORS =
    listOf(
        R.color.mines_number_1,
        R.color.mines_number_2,
        R.color.mines_number_3,
        R.color.mines_number_4,
        R.color.mines_number_5,
        R.color.mines_number_6,
        R.color.mines_number_7,
        R.color.mines_number_8,
    )
