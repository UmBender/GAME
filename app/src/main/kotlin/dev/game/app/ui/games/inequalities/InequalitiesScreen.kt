package dev.game.app.ui.games.inequalities

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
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
import dev.game.core.games.inequalities.InequalitiesAction
import dev.game.core.games.inequalities.InequalitiesGame
import dev.game.core.games.inequalities.InequalitiesParams
import dev.game.core.games.inequalities.InequalitiesRules
import dev.game.core.games.inequalities.InequalitiesState
import dev.game.core.games.inequalities.InequalityClue
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.latin.LatinRules

/** Inequalities game and its screen; the result screen shows the solution. */
val inequalitiesPlayable: PlayableGame<InequalitiesParams, InequalitiesState, InequalitiesAction> =
    PlayableGame(
        InequalitiesGame(),
        icon = R.drawable.ic_game_inequalities,
        reveal = { params -> inequalitiesSolution(params) },
    ) { state, onAction -> InequalitiesScreen(state, onAction) }

/** The move counter and give-up button, the board with inequality clues, and the digit pad. */
@Composable
fun InequalitiesScreen(
    state: InequalitiesState,
    onAction: (InequalitiesAction) -> Unit,
) {
    var selection by remember { mutableStateOf<Cell?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(SECTION_GAP_DP.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.inequalities_counter, state.moves),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(InequalitiesAction.GiveUp) }) {
                Text(stringResource(R.string.inequalities_give_up))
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
            onDigit = { digit -> selection?.let { onAction(InequalitiesAction.Place(it, digit)) } },
            onNote = { digit -> selection?.let { onAction(InequalitiesAction.Note(it, digit)) } },
            onErase = { selection?.let { onAction(InequalitiesAction.Erase(it)) } },
        )
    }
}

@Composable
private fun BoardWithClues(
    state: InequalitiesState,
    selection: Cell?,
    onSelect: (Cell) -> Unit,
    modifier: Modifier = Modifier,
) {
    val conflicts = LatinRules.conflicts(state.values)
    val violatedClues = InequalitiesRules.violatedClues(state.values, state.clues).toSet()
    val violatedCells = violatedClues.flatMap { listOf(it.smaller, it.larger) }.toSet()
    BoxWithConstraints(modifier = modifier) {
        val side = minOf(maxWidth, maxHeight) / state.size
        Box(modifier = Modifier.size(side * state.size)) {
            GridBoard(
                grid = state.values,
                onTap = { if (state.givens[it] == null) onSelect(it) },
                modifier = Modifier.fillMaxSize(),
            ) { cell, value ->
                SquareCell(
                    content =
                        CellContent(
                            value = value,
                            notes = state.notes[cell],
                            given = state.givens[cell] != null,
                            repeated = cell in conflicts,
                            violated = cell in violatedCells,
                        ),
                    chosen = cell == selection,
                )
            }
            state.clues.forEach { clue ->
                ClueMarker(
                    clue = clue,
                    values = state.values,
                    violated = clue in violatedClues,
                    cellSide = side,
                )
            }
        }
    }
}

private data class CellContent(
    val value: Int?,
    val notes: Set<Int>,
    val given: Boolean,
    val repeated: Boolean,
    val violated: Boolean,
)

@Composable
private fun SquareCell(
    content: CellContent,
    chosen: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val flagged = content.repeated || content.violated
    val background =
        when {
            flagged -> colors.errorContainer
            chosen -> colors.primaryContainer
            content.given -> colors.surfaceVariant
            else -> colors.surface
        }
    val textColor =
        when {
            flagged -> colors.onErrorContainer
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
                stringResource(R.string.inequalities_given, value)
            }

            value != null -> {
                stringResource(R.string.inequalities_value, value)
            }

            content.notes.isNotEmpty() -> {
                stringResource(R.string.inequalities_notes, content.notes.sorted().joinToString(", "))
            }

            else -> {
                stringResource(R.string.inequalities_empty)
            }
        }
    val withRepeated = if (content.repeated) stringResource(R.string.inequalities_repeated, base) else base
    return if (content.violated) stringResource(R.string.inequalities_violated, withRepeated) else withRepeated
}

private data class ClueGeometry(
    val first: Cell,
    val second: Cell,
    val symbol: String,
    val xFactor: Float,
    val yFactor: Float,
)

private fun clueGeometry(clue: InequalityClue): ClueGeometry =
    if (clue.smaller.row == clue.larger.row) {
        val row = clue.smaller.row
        val first = Cell(row, minOf(clue.smaller.col, clue.larger.col))
        val second = Cell(row, maxOf(clue.smaller.col, clue.larger.col))
        val symbol = if (clue.smaller == first) "<" else ">"
        ClueGeometry(first, second, symbol, xFactor = first.col + 1f, yFactor = row + HALF)
    } else {
        val col = clue.smaller.col
        val first = Cell(minOf(clue.smaller.row, clue.larger.row), col)
        val second = Cell(maxOf(clue.smaller.row, clue.larger.row), col)
        val symbol = if (clue.smaller == first) "^" else "v"
        ClueGeometry(first, second, symbol, xFactor = col + HALF, yFactor = first.row + 1f)
    }

@Composable
private fun ClueMarker(
    clue: InequalityClue,
    values: Grid<Int?>,
    violated: Boolean,
    cellSide: Dp,
) {
    val geometry = clueGeometry(clue)
    val markerSize = cellSide * CLUE_SIZE_RATIO
    val offsetX = cellSide * geometry.xFactor - markerSize / 2
    val offsetY = cellSide * geometry.yFactor - markerSize / 2
    val description =
        stringResource(
            R.string.inequalities_clue_desc,
            geometry.symbol,
            geometry.first.row + 1,
            geometry.first.col + 1,
            geometry.second.row + 1,
            geometry.second.col + 1,
        )
    val bothFilled = values[clue.smaller] != null && values[clue.larger] != null
    val stateText =
        when {
            violated -> stringResource(R.string.inequalities_clue_violated)
            bothFilled -> stringResource(R.string.inequalities_clue_satisfied)
            else -> stringResource(R.string.inequalities_clue_open)
        }
    val colors = MaterialTheme.colorScheme
    val badgeColor = if (violated) colors.errorContainer else colors.surface
    val borderColor = if (violated) colors.error else colors.outline
    val signColor = if (violated) colors.onErrorContainer else colors.onSurface
    val density = LocalDensity.current
    val diameterPx = with(density) { markerSize.toPx() }
    val borderPx = diameterPx * BADGE_BORDER_RATIO
    val strokePx = (diameterPx * CHEVRON_STROKE_RATIO).coerceAtLeast(with(density) { MIN_STROKE_DP.dp.toPx() })
    val offsets = CHEVRON_POINTS.getValue(geometry.symbol).map { it * diameterPx }

    Canvas(
        modifier =
            Modifier
                .offset(x = offsetX, y = offsetY)
                .size(markerSize)
                .semantics {
                    contentDescription = description
                    stateDescription = stateText
                },
    ) {
        drawCircle(color = badgeColor)
        drawCircle(color = borderColor, style = Stroke(width = borderPx))
        drawPoints(offsets.map { center + it }, PointMode.Polygon, signColor, strokePx, StrokeCap.Round)
    }
}

/** The solution of [params] as text, one line per row. */
@Composable
private fun inequalitiesSolution(params: InequalitiesParams): String {
    val rows = params.solution.toRows().joinToString("\n") { it.joinToString(" ") }
    return stringResource(R.string.inequalities_reveal, rows)
}

private const val SECTION_GAP_DP = 12
private const val CELL_BORDER_DP = 1
private const val NOTES_PER_LINE = 3
private const val NOTE_SIZE_SP = 9
private const val HALF = 0.5f
private const val CLUE_SIZE_RATIO = 0.38f
private const val BADGE_BORDER_RATIO = 0.08f
private const val CHEVRON_STROKE_RATIO = 0.14f
private const val CHEVRON_ARM_RATIO = 0.22f
private const val MIN_STROKE_DP = 1.5f

private val CHEVRON_POINTS =
    mapOf(
        "<" to
            listOf(
                Offset(CHEVRON_ARM_RATIO, -CHEVRON_ARM_RATIO),
                Offset(-CHEVRON_ARM_RATIO, 0f),
                Offset(CHEVRON_ARM_RATIO, CHEVRON_ARM_RATIO),
            ),
        ">" to
            listOf(
                Offset(-CHEVRON_ARM_RATIO, -CHEVRON_ARM_RATIO),
                Offset(CHEVRON_ARM_RATIO, 0f),
                Offset(-CHEVRON_ARM_RATIO, CHEVRON_ARM_RATIO),
            ),
        "^" to
            listOf(
                Offset(-CHEVRON_ARM_RATIO, CHEVRON_ARM_RATIO),
                Offset(0f, -CHEVRON_ARM_RATIO),
                Offset(CHEVRON_ARM_RATIO, CHEVRON_ARM_RATIO),
            ),
        "v" to
            listOf(
                Offset(-CHEVRON_ARM_RATIO, -CHEVRON_ARM_RATIO),
                Offset(0f, CHEVRON_ARM_RATIO),
                Offset(CHEVRON_ARM_RATIO, -CHEVRON_ARM_RATIO),
            ),
    )
