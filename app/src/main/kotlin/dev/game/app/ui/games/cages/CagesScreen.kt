package dev.game.app.ui.games.cages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.game.app.R
import dev.game.app.ui.digits.DigitPad
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.cages.Cage
import dev.game.core.games.cages.CagesAction
import dev.game.core.games.cages.CagesChecker
import dev.game.core.games.cages.CagesGame
import dev.game.core.games.cages.CagesParams
import dev.game.core.games.cages.CagesState
import dev.game.core.grid.Cell
import dev.game.core.latin.LatinRules

/** Arithmetic cages and its screen; the result screen shows the solution. */
val cagesPlayable: PlayableGame<CagesParams, CagesState, CagesAction> =
    PlayableGame(
        CagesGame(),
        icon = R.drawable.ic_game_cages,
        reveal = { params -> cagesSolution(params) },
    ) { state, onAction -> CagesScreen(state, onAction) }

/** The move counter and give-up button, the board with its cages, and the digit pad. */
@Composable
fun CagesScreen(
    state: CagesState,
    onAction: (CagesAction) -> Unit,
) {
    var selection by remember { mutableStateOf<Cell?>(null) }
    val repeated = LatinRules.conflicts(state.values)
    val wrong = CagesChecker.wrongCages(state.values, state.cages).flatMapTo(mutableSetOf()) { it.cells }
    val cageOf = state.cages.flatMap { cage -> cage.cells.map { it to cage } }.toMap()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.cages_counter, state.moves),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(CagesAction.GiveUp) }) {
                Text(stringResource(R.string.cages_give_up))
            }
        }
        GridBoard(
            grid = state.values,
            onTap = { selection = it },
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
        ) { cell, value ->
            val cage = cageOf.getValue(cell)
            CageCell(
                content =
                    CellContent(
                        label = if (cell == cage.anchor) label(cage) else null,
                        value = value,
                        notes = state.notes[cell],
                        repeated = cell in repeated,
                        wrong = cell in wrong,
                    ),
                chosen = cell == selection,
                modifier = Modifier.cageBorders(cell, cage, MaterialTheme.colorScheme.onSurface),
            )
        }
        DigitPad(
            digits = state.size,
            onDigit = { digit -> selection?.let { onAction(CagesAction.Place(it, digit)) } },
            onNote = { digit -> selection?.let { onAction(CagesAction.Note(it, digit)) } },
            onErase = { selection?.let { onAction(CagesAction.Erase(it)) } },
        )
    }
}

/** The target followed by the operation, as `12×`; a one-cell cage shows only its number. */
private fun label(cage: Cage): String = "${cage.target}${cage.op?.symbol.orEmpty()}"

/**
 * What a cell shows: the [label] of its cage (first cell only), a [value] or
 * pencil [notes], and whether it is [repeated] or in a [wrong] cage.
 */
private data class CellContent(
    val label: String?,
    val value: Int?,
    val notes: Set<Int>,
    val repeated: Boolean,
    val wrong: Boolean,
)

/** One cell: the cage label in the corner, then its digit or pencil marks. */
@Composable
private fun CageCell(
    content: CellContent,
    chosen: Boolean,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val background =
        when {
            content.repeated -> colors.errorContainer
            content.wrong -> colors.tertiaryContainer
            chosen -> colors.primaryContainer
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
    ) {
        content.label?.let {
            Text(
                text = it,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 2.dp),
                fontSize = LABEL_SIZE.sp,
                lineHeight = LABEL_SIZE.sp,
            )
        }
        if (content.value != null) {
            Text(
                text = content.value.toString(),
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.titleLarge,
                color = colors.primary,
            )
        } else if (content.notes.isNotEmpty()) {
            Text(
                text =
                    content.notes
                        .sorted()
                        .chunked(NOTES_PER_LINE)
                        .joinToString("\n") { it.joinToString(" ") },
                modifier = Modifier.align(Alignment.BottomCenter),
                fontSize = NOTE_SIZE.sp,
                lineHeight = NOTE_SIZE.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun cellDescription(content: CellContent): String {
    var description =
        when {
            content.value != null -> {
                stringResource(R.string.cages_value, content.value)
            }

            content.notes.isNotEmpty() -> {
                stringResource(R.string.cages_notes, content.notes.sorted().joinToString(", "))
            }

            else -> {
                stringResource(R.string.cages_empty)
            }
        }
    if (content.repeated) description = stringResource(R.string.cages_repeated, description)
    if (content.wrong) description = stringResource(R.string.cages_wrong, description)
    return description
}

/** Thick lines on the sides of [cell] that bound its [cage], drawn in the gap around the cell. */
private fun Modifier.cageBorders(
    cell: Cell,
    cage: Cage,
    color: Color,
): Modifier {
    val sides = cageSides(cell, cage)
    return drawBehind {
        val gap = BORDER_GAP.dp.toPx()
        val outer = Size(size.width + 2 * gap, size.height + 2 * gap)

        fun at(corner: Offset) = Offset(corner.x * outer.width - gap, corner.y * outer.height - gap)

        sides.forEach { (from, to) -> drawLine(color, at(from), at(to), BORDER_WIDTH.dp.toPx()) }
    }
}

/** The sides of [cell] without a neighbor of [cage], as lines between corners of the unit square. */
private fun cageSides(
    cell: Cell,
    cage: Cage,
): List<Pair<Offset, Offset>> {
    val topLeft = Offset(0f, 0f)
    val topRight = Offset(1f, 0f)
    val bottomLeft = Offset(0f, 1f)
    val bottomRight = Offset(1f, 1f)
    return listOfNotNull(
        (topLeft to bottomLeft).takeIf { Cell(cell.row, cell.col - 1) !in cage.cells },
        (topLeft to topRight).takeIf { Cell(cell.row - 1, cell.col) !in cage.cells },
        (topRight to bottomRight).takeIf { Cell(cell.row, cell.col + 1) !in cage.cells },
        (bottomLeft to bottomRight).takeIf { Cell(cell.row + 1, cell.col) !in cage.cells },
    )
}

/** The solution of [params] as text, one line per row. */
@Composable
private fun cagesSolution(params: CagesParams): String {
    val rows = params.solution.toRows().joinToString("\n") { it.joinToString(" ") }
    return stringResource(R.string.cages_reveal, rows)
}

private const val LABEL_SIZE = 10
private const val NOTES_PER_LINE = 3
private const val NOTE_SIZE = 9
private const val BORDER_GAP = 2
private const val BORDER_WIDTH = 3
