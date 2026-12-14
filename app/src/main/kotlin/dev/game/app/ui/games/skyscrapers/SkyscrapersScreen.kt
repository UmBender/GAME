package dev.game.app.ui.games.skyscrapers

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.game.app.R
import dev.game.app.ui.digits.DigitPad
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.skyscrapers.ClueSide
import dev.game.core.games.skyscrapers.ClueStatus
import dev.game.core.games.skyscrapers.SkyscrapersAction
import dev.game.core.games.skyscrapers.SkyscrapersGame
import dev.game.core.games.skyscrapers.SkyscrapersParams
import dev.game.core.games.skyscrapers.SkyscrapersRules
import dev.game.core.games.skyscrapers.SkyscrapersState
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.latin.LatinRules

/** Skyscrapers game and its screen; the result screen shows the solution. */
val skyscrapersPlayable: PlayableGame<SkyscrapersParams, SkyscrapersState, SkyscrapersAction> =
    PlayableGame(
        SkyscrapersGame(),
        icon = R.drawable.ic_game_skyscrapers,
        reveal = { params -> skyscrapersSolution(params) },
    ) { state, onAction -> SkyscrapersScreen(state, onAction) }

/** The move counter and give-up button, the board with four-sided clues, and the digit pad. */
@Composable
fun SkyscrapersScreen(
    state: SkyscrapersState,
    onAction: (SkyscrapersAction) -> Unit,
) {
    var selection by remember { mutableStateOf<Cell?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(SECTION_GAP_DP.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.skyscrapers_counter, state.moves),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(SkyscrapersAction.GiveUp) }) {
                Text(stringResource(R.string.skyscrapers_give_up))
            }
        }
        BoardWithClues(
            state = state,
            selection = selection,
            onSelect = { selection = it },
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
        )
        DigitPad(
            digits = state.size,
            onDigit = { digit -> selection?.let { onAction(SkyscrapersAction.Place(it, digit)) } },
            onNote = { digit -> selection?.let { onAction(SkyscrapersAction.Note(it, digit)) } },
            onErase = { selection?.let { onAction(SkyscrapersAction.Erase(it)) } },
        )
    }
}

@Composable
private fun BoardWithClues(
    state: SkyscrapersState,
    selection: Cell?,
    onSelect: (Cell) -> Unit,
    modifier: Modifier = Modifier,
) {
    val conflicts = LatinRules.conflicts(state.values)
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val available = if (maxHeight == Dp.Infinity) maxWidth else minOf(maxWidth, maxHeight)
        val cellSide = available / (state.size + 2 * CLUE_BAND_RATIO)
        val clueBand = cellSide * CLUE_BAND_RATIO
        val boardSide = cellSide * state.size
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HorizontalClueRow(
                clues = state.clues.top,
                side = ClueSide.TOP,
                values = state.values,
                cellSide = cellSide,
                clueBand = clueBand,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                VerticalClueColumn(
                    clues = state.clues.left,
                    side = ClueSide.LEFT,
                    values = state.values,
                    cellSide = cellSide,
                    clueBand = clueBand,
                )
                GridBoard(
                    grid = state.values,
                    onTap = { if (state.givens[it] == null) onSelect(it) },
                    modifier = Modifier.size(boardSide),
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
                    )
                }
                VerticalClueColumn(
                    clues = state.clues.right,
                    side = ClueSide.RIGHT,
                    values = state.values,
                    cellSide = cellSide,
                    clueBand = clueBand,
                )
            }
            HorizontalClueRow(
                clues = state.clues.bottom,
                side = ClueSide.BOTTOM,
                values = state.values,
                cellSide = cellSide,
                clueBand = clueBand,
            )
        }
    }
}

@Composable
private fun HorizontalClueRow(
    clues: List<Int?>,
    side: ClueSide,
    values: Grid<Int?>,
    cellSide: Dp,
    clueBand: Dp,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Spacer(modifier = Modifier.size(clueBand))
        clues.forEachIndexed { index, clue ->
            ClueCell(
                clue = clue,
                side = side,
                index = index,
                values = values,
                modifier = Modifier.width(cellSide).height(clueBand),
            )
        }
        Spacer(modifier = Modifier.size(clueBand))
    }
}

@Composable
private fun VerticalClueColumn(
    clues: List<Int?>,
    side: ClueSide,
    values: Grid<Int?>,
    cellSide: Dp,
    clueBand: Dp,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        clues.forEachIndexed { index, clue ->
            ClueCell(
                clue = clue,
                side = side,
                index = index,
                values = values,
                modifier = Modifier.width(clueBand).height(cellSide),
            )
        }
    }
}

@Composable
private fun ClueCell(
    clue: Int?,
    side: ClueSide,
    index: Int,
    values: Grid<Int?>,
    modifier: Modifier = Modifier,
) {
    if (clue == null) {
        Box(modifier = modifier)
        return
    }
    val status = SkyscrapersRules.clueStatus(values, side, index, clue)
    val description = clueDescription(side, index, clue)
    val stateText = clueStateText(status)
    val colors = MaterialTheme.colorScheme
    val background =
        when (status) {
            ClueStatus.OPEN -> colors.surfaceVariant
            ClueStatus.SATISFIED -> colors.secondaryContainer
            ClueStatus.VIOLATED -> colors.errorContainer
        }
    val borderColor =
        when (status) {
            ClueStatus.OPEN -> colors.outlineVariant
            ClueStatus.SATISFIED -> colors.secondary
            ClueStatus.VIOLATED -> colors.error
        }
    val textColor =
        when (status) {
            ClueStatus.OPEN -> colors.onSurfaceVariant
            ClueStatus.SATISFIED -> colors.onSecondaryContainer
            ClueStatus.VIOLATED -> colors.onErrorContainer
        }
    val shape = RoundedCornerShape(CLUE_CORNER_DP.dp)

    Box(
        modifier =
            modifier
                .padding(CLUE_PAD_DP.dp)
                .background(background, shape)
                .border(CELL_BORDER_DP.dp, borderColor, shape)
                .semantics(mergeDescendants = true) {
                    contentDescription = description
                    stateDescription = stateText
                },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = clue.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
        )
    }
}

@Composable
private fun clueDescription(
    side: ClueSide,
    index: Int,
    clue: Int,
): String {
    val resId =
        when (side) {
            ClueSide.TOP -> R.string.skyscrapers_clue_top
            ClueSide.BOTTOM -> R.string.skyscrapers_clue_bottom
            ClueSide.LEFT -> R.string.skyscrapers_clue_left
            ClueSide.RIGHT -> R.string.skyscrapers_clue_right
        }
    return stringResource(resId, index + 1, clue)
}

@Composable
private fun clueStateText(status: ClueStatus): String =
    when (status) {
        ClueStatus.OPEN -> stringResource(R.string.skyscrapers_clue_open)
        ClueStatus.SATISFIED -> stringResource(R.string.skyscrapers_clue_satisfied)
        ClueStatus.VIOLATED -> stringResource(R.string.skyscrapers_clue_violated)
    }

private data class CellContent(
    val value: Int?,
    val notes: Set<Int>,
    val given: Boolean,
    val repeated: Boolean,
)

@Composable
private fun SquareCell(
    content: CellContent,
    chosen: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val background =
        when {
            content.repeated -> colors.errorContainer
            chosen -> colors.primaryContainer
            content.given -> colors.surfaceVariant
            else -> colors.surface
        }
    val textColor =
        when {
            content.repeated -> colors.onErrorContainer
            content.given -> colors.onSurface
            else -> colors.primary
        }
    val description = cellDescription(content)
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .border(CELL_BORDER_DP.dp, colors.outlineVariant)
                .background(background)
                .semantics {
                    stateDescription = description
                    selected = chosen
                },
        contentAlignment = Alignment.Center,
    ) {
        if (content.value != null) {
            Text(
                text = content.value.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (content.given) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
            )
        } else if (content.notes.isNotEmpty()) {
            Text(
                text =
                    content.notes
                        .sorted()
                        .chunked(NOTES_PER_LINE)
                        .joinToString("\n") { it.joinToString(" ") },
                fontSize = NOTE_SIZE_SP.sp,
                lineHeight = NOTE_SIZE_SP.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun cellDescription(content: CellContent): String {
    val value = content.value
    val base =
        when {
            value != null && content.given -> {
                stringResource(R.string.skyscrapers_given, value)
            }

            value != null -> {
                stringResource(R.string.skyscrapers_value, value)
            }

            content.notes.isNotEmpty() -> {
                stringResource(R.string.skyscrapers_notes, content.notes.sorted().joinToString(", "))
            }

            else -> {
                stringResource(R.string.skyscrapers_empty)
            }
        }
    return if (content.repeated) stringResource(R.string.skyscrapers_repeated, base) else base
}

/** The solution of [params] as text, one line per row. */
@Composable
private fun skyscrapersSolution(params: SkyscrapersParams): String {
    val rows = params.solution.toRows().joinToString("\n") { it.joinToString(" ") }
    return stringResource(R.string.skyscrapers_reveal, rows)
}

private const val SECTION_GAP_DP = 12
private const val CELL_BORDER_DP = 1
private const val CLUE_CORNER_DP = 6
private const val CLUE_PAD_DP = 2
private const val CLUE_BAND_RATIO = 0.72f
private const val NOTES_PER_LINE = 3
private const val NOTE_SIZE_SP = 9
