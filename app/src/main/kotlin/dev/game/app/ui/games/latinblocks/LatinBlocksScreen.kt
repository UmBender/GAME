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
import androidx.compose.ui.geometry.Size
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
                content =
                    CellContent(
                        value = value,
                        notes = state.notes[cell],
                        given = state.givens[cell] != null,
                        repeated = cell in conflicts,
                    ),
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

/** What a cell holds: a [value] or pencil [notes], whether it is [given] and whether it is [repeated]. */
private data class CellContent(
    val value: Int?,
    val notes: Set<Int>,
    val given: Boolean,
    val repeated: Boolean,
)

/** One cell: its digit (bold when given) or its pencil marks, colored when repeated or chosen. */
@Composable
private fun SquareCell(
    content: CellContent,
    chosen: Boolean,
    modifier: Modifier,
) {
    val value = content.value
    val notes = content.notes
    val given = content.given
    val colors = MaterialTheme.colorScheme
    val background =
        when {
            content.repeated -> colors.errorContainer
            chosen -> colors.primaryContainer
            given -> colors.surfaceVariant
            else -> colors.surface
        }
    val description = cellDescription(content)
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
private fun cellDescription(content: CellContent): String {
    val value = content.value
    val notes = content.notes
    val given = content.given
    val base =
        when {
            value != null && given -> stringResource(R.string.latin_blocks_given, value)
            value != null -> stringResource(R.string.latin_blocks_value, value)
            notes.isNotEmpty() -> stringResource(R.string.latin_blocks_notes, notes.sorted().joinToString(", "))
            else -> stringResource(R.string.latin_blocks_empty)
        }
    return if (content.repeated) stringResource(R.string.latin_blocks_repeated, base) else base
}

/** Thick lines on the sides of [cell] that bound a block, drawn in the gap around the cell. */
private fun Modifier.blockBorders(
    cell: Cell,
    blocks: BlockShape,
    color: Color,
): Modifier {
    val sides = blockSides(cell, blocks)
    return drawBehind {
        val gap = BORDER_GAP.dp.toPx()
        val outer = Size(size.width + 2 * gap, size.height + 2 * gap)

        fun at(corner: Offset) = Offset(corner.x * outer.width - gap, corner.y * outer.height - gap)

        sides.forEach { (from, to) -> drawLine(color, at(from), at(to), BORDER_WIDTH.dp.toPx()) }
    }
}

/** The sides of [cell] on a block boundary, as lines between corners of the unit square. */
private fun blockSides(
    cell: Cell,
    blocks: BlockShape,
): List<Pair<Offset, Offset>> {
    val topLeft = Offset(0f, 0f)
    val topRight = Offset(1f, 0f)
    val bottomLeft = Offset(0f, 1f)
    val bottomRight = Offset(1f, 1f)
    return listOfNotNull(
        (topLeft to bottomLeft).takeIf { cell.col % blocks.cols == 0 },
        (topLeft to topRight).takeIf { cell.row % blocks.rows == 0 },
        (topRight to bottomRight).takeIf { cell.col == blocks.size - 1 },
        (bottomLeft to bottomRight).takeIf { cell.row == blocks.size - 1 },
    )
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
