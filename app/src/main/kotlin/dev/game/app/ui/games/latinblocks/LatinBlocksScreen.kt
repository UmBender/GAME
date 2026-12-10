package dev.game.app.ui.games.latinblocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.game.app.R
import dev.game.app.ui.digits.DigitPad
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.latinblocks.LatinBlocksAction
import dev.game.core.games.latinblocks.LatinBlocksGame
import dev.game.core.games.latinblocks.LatinBlocksParams
import dev.game.core.games.latinblocks.LatinBlocksState
import dev.game.core.grid.Cell
import dev.game.core.latin.BlockShape
import dev.game.core.latin.LatinRules

/** Latin square with blocks and its screen; the result screen shows the solution. */
val latinBlocksPlayable: PlayableGame<LatinBlocksParams, LatinBlocksState, LatinBlocksAction> =
    PlayableGame(
        LatinBlocksGame(),
        icon = R.drawable.ic_game_latin_blocks,
        reveal = { params -> latinBlocksSolution(params) },
    ) { state, onAction -> LatinBlocksScreen(state, onAction) }

/** The move counter and give-up button, the board with its blocks, and the digit pad. */
@Composable
fun LatinBlocksScreen(
    state: LatinBlocksState,
    onAction: (LatinBlocksAction) -> Unit,
) {
    var selection by remember { mutableStateOf<Cell?>(null) }
    val conflicts = LatinRules.conflicts(state.values, state.blocks)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.latin_blocks_counter, state.moves),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(LatinBlocksAction.GiveUp) }) {
                Text(stringResource(R.string.latin_blocks_give_up))
            }
        }
        GridBoard(
            grid = state.values,
            onTap = { if (state.givens[it] == null) selection = it },
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
        ) { cell, value ->
            SquareCell(
                value = value,
                notes = state.notes[cell],
                given = state.givens[cell] != null,
                repeated = cell in conflicts,
                chosen = cell == selection,
                modifier = Modifier.blockBorders(cell, state.blocks, MaterialTheme.colorScheme.onSurface),
            )
        }
        DigitPad(
            digits = state.blocks.size,
            onDigit = { digit -> selection?.let { onAction(LatinBlocksAction.Place(it, digit)) } },
            onNote = { digit -> selection?.let { onAction(LatinBlocksAction.Note(it, digit)) } },
            onErase = { selection?.let { onAction(LatinBlocksAction.Erase(it)) } },
        )
    }
}

/** One cell: its digit (bold when given) or its pencil marks, colored when repeated or chosen. */
@Composable
private fun SquareCell(
    value: Int?,
    notes: Set<Int>,
    given: Boolean,
    repeated: Boolean,
    chosen: Boolean,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val background =
        when {
            repeated -> colors.errorContainer
            chosen -> colors.primaryContainer
            given -> colors.surfaceVariant
            else -> colors.surface
        }
    val description = cellDescription(value, notes, given, repeated)
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(background)
                .semantics {
                    stateDescription = description
                    selected = chosen
                },
        contentAlignment = Alignment.Center,
    ) {
        if (value != null) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (given) FontWeight.Bold else FontWeight.Normal,
                color = if (given) colors.onSurface else colors.primary,
            )
        } else if (notes.isNotEmpty()) {
            Text(
                text = notes.sorted().chunked(NOTES_PER_LINE).joinToString("\n") { it.joinToString(" ") },
                fontSize = NOTE_SIZE.sp,
                lineHeight = NOTE_SIZE.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun cellDescription(
    value: Int?,
    notes: Set<Int>,
    given: Boolean,
    repeated: Boolean,
): String {
    val base =
        when {
            value != null && given -> stringResource(R.string.latin_blocks_given, value)
            value != null -> stringResource(R.string.latin_blocks_value, value)
            notes.isNotEmpty() -> stringResource(R.string.latin_blocks_notes, notes.sorted().joinToString(", "))
            else -> stringResource(R.string.latin_blocks_empty)
        }
    return if (repeated) stringResource(R.string.latin_blocks_repeated, base) else base
}

/** Thick lines on the sides of [cell] that bound a block, drawn in the gap around the cell. */
private fun Modifier.blockBorders(
    cell: Cell,
    blocks: BlockShape,
    color: Color,
): Modifier =
    drawBehind {
        val gap = BORDER_GAP.dp.toPx()
        val width = BORDER_WIDTH.dp.toPx()
        val left = -gap
        val top = -gap
        val right = size.width + gap
        val bottom = size.height + gap

        fun line(
            from: Offset,
            to: Offset,
        ) = drawLine(color, from, to, width)

        if (cell.col % blocks.cols == 0) line(Offset(left, top), Offset(left, bottom))
        if (cell.row % blocks.rows == 0) line(Offset(left, top), Offset(right, top))
        if (cell.col == blocks.size - 1) line(Offset(right, top), Offset(right, bottom))
        if (cell.row == blocks.size - 1) line(Offset(left, bottom), Offset(right, bottom))
    }

/** The solution of [params] as text, one line per row. */
@Composable
private fun latinBlocksSolution(params: LatinBlocksParams): String {
    val rows = params.solution.toRows().joinToString("\n") { it.joinToString(" ") }
    return stringResource(R.string.latin_blocks_reveal, rows)
}

private const val NOTES_PER_LINE = 3
private const val NOTE_SIZE = 9
private const val BORDER_GAP = 2
private const val BORDER_WIDTH = 3
