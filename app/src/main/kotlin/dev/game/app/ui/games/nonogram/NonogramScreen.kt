package dev.game.app.ui.games.nonogram

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.nonogram.Mark
import dev.game.core.games.nonogram.NonogramAction
import dev.game.core.games.nonogram.NonogramGame
import dev.game.core.games.nonogram.NonogramParams
import dev.game.core.games.nonogram.NonogramRules
import dev.game.core.games.nonogram.NonogramState

/** Nonogram and its screen; the result screen shows the answer the clues came from. */
val nonogramPlayable: PlayableGame<NonogramParams, NonogramState, NonogramAction> =
    PlayableGame(
        NonogramGame(),
        icon = R.drawable.ic_game_nonogram,
        reveal = { params -> nonogramSolution(params) },
    ) { state, onAction -> NonogramScreen(state, onAction) }

/** The tap counter and the give-up button above the grid and its clues. */
@Composable
fun NonogramScreen(
    state: NonogramState,
    onAction: (NonogramAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.nonogram_counter, state.taps),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(NonogramAction.GiveUp) }) {
                Text(stringResource(R.string.nonogram_give_up))
            }
        }
        CluedBoard(state, onAction)
    }
}

/**
 * The grid with the column clues stacked above it and the row clues in a
 * strip to its left, sized so everything fits without scrolling.
 */
@Composable
private fun CluedBoard(
    state: NonogramState,
    onAction: (NonogramAction) -> Unit,
) {
    val side = state.marks.rows
    val rows = NonogramRules.rowClues(state.marks)
    val cols = NonogramRules.colClues(state.marks)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val stripWidth = maxWidth * ROW_STRIP_FRACTION
        val byWidth = (maxWidth - stripWidth) / side
        val digit = minOf(byWidth * DIGIT_PER_CELL, MaxDigit)
        val stripHeight = digit * LINE_HEIGHT * state.colClues.maxOf { it.size }
        val cell = minOf(byWidth, (maxHeight - stripHeight) / side)
        val style =
            with(LocalDensity.current) {
                MaterialTheme.typography.bodyMedium.copy(
                    fontSize = digit.toSp(),
                    lineHeight = (digit * LINE_HEIGHT).toSp(),
                )
            }
        Column {
            Row {
                Spacer(Modifier.width(stripWidth))
                state.colClues.forEachIndexed { col, clue ->
                    Clue(
                        description = R.string.nonogram_col_clue,
                        number = col + 1,
                        clue = clue,
                        met = cols[col] == clue,
                        modifier = Modifier.size(cell, stripHeight),
                        alignment = Alignment.BottomCenter,
                    ) {
                        Text(text = clue.joinToString("\n"), style = style, textAlign = TextAlign.Center)
                    }
                }
            }
            Row {
                Column {
                    state.rowClues.forEachIndexed { row, clue ->
                        Clue(
                            description = R.string.nonogram_row_clue,
                            number = row + 1,
                            clue = clue,
                            met = rows[row] == clue,
                            modifier = Modifier.size(stripWidth, cell).padding(end = 4.dp),
                            alignment = Alignment.CenterEnd,
                        ) {
                            Text(text = clue.joinToString(" "), style = style, maxLines = 1, softWrap = false)
                        }
                    }
                }
                GridBoard(
                    grid = state.marks,
                    onTap = { onAction(NonogramAction.Tap(it)) },
                    modifier = Modifier.size(cell * side),
                ) { _, mark -> MarkCell(mark, cell) }
            }
        }
    }
}

/** The clue of line [number] as one described node, faded once it is met. */
@Composable
private fun Clue(
    @StringRes description: Int,
    number: Int,
    clue: List<Int>,
    met: Boolean,
    modifier: Modifier,
    alignment: Alignment,
    content: @Composable () -> Unit,
) {
    val label = stringResource(description, number, clue.joinToString(" "))
    val status = stringResource(if (met) R.string.nonogram_clue_met else R.string.nonogram_clue_open)
    Box(
        modifier =
            modifier
                .alpha(if (met) MET_ALPHA else 1f)
                .clearAndSetSemantics {
                    contentDescription = label
                    stateDescription = status
                },
        contentAlignment = alignment,
    ) {
        content()
    }
}

/** A cell of side [side]: dark when filled, with a cross when crossed out. */
@Composable
private fun MarkCell(
    mark: Mark,
    side: Dp,
) {
    val description =
        stringResource(
            when (mark) {
                Mark.EMPTY -> R.string.nonogram_empty
                Mark.FILLED -> R.string.nonogram_filled
                Mark.CROSSED -> R.string.nonogram_crossed
            },
        )
    val colors = MaterialTheme.colorScheme
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(TILE_CORNER.dp))
                .background(if (mark == Mark.FILLED) colors.primary else colors.surfaceVariant)
                .semantics { stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (mark == Mark.CROSSED) {
            val size = with(LocalDensity.current) { (side * DIGIT_PER_CELL).toSp() }
            Text(text = CROSS, color = colors.onSurfaceVariant, fontSize = size, lineHeight = size)
        }
    }
}

/** The answer of [params] as text, one line per row, with "#" filled and "·" empty. */
@Composable
private fun nonogramSolution(params: NonogramParams): String {
    val rows =
        params.solution
            .toRows()
            .joinToString("\n") { row -> row.joinToString(" ") { if (it) "#" else "·" } }
    return stringResource(R.string.nonogram_reveal, rows)
}

private val MaxDigit = 14.dp
private const val ROW_STRIP_FRACTION = 0.28f
private const val DIGIT_PER_CELL = 0.65f
private const val LINE_HEIGHT = 1.15f
private const val MET_ALPHA = 0.38f
private const val TILE_CORNER = 3
private const val CROSS = "×"
