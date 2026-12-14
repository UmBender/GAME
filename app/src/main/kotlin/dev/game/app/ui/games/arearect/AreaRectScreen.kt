package dev.game.app.ui.games.arearect

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.arearect.AreaRectAction
import dev.game.core.games.arearect.AreaRectGame
import dev.game.core.games.arearect.AreaRectParams
import dev.game.core.games.arearect.AreaRectRules
import dev.game.core.games.arearect.AreaRectState
import dev.game.core.games.arearect.Rect
import dev.game.core.grid.Cell

/** Area Rectangles game and its screen; the result screen reveals the solution partition. */
val areaRectanglesPlayable: PlayableGame<AreaRectParams, AreaRectState, AreaRectAction> =
    PlayableGame(
        AreaRectGame(),
        icon = R.drawable.ic_game_area_rectangles,
        reveal = { params -> areaRectSolution(params) },
    ) { state, onAction -> AreaRectScreen(state, onAction) }

/** The move counter, undo and give-up buttons, and grid board with rectangles and area clues. */
@Composable
fun AreaRectScreen(
    state: AreaRectState,
    onAction: (AreaRectAction) -> Unit,
) {
    var anchor by remember(state.clues) { mutableStateOf<Cell?>(null) }
    val rectByCell =
        remember(state.rectangles) {
            buildMap {
                state.rectangles.forEachIndexed { index, rect ->
                    for (cell in rect.cells()) {
                        put(cell, IndexedValue(index, rect))
                    }
                }
            }
        }
    val validByRect =
        remember(state.clues, state.rectangles) {
            state.rectangles.associateWith { AreaRectRules.isValidRectangle(it, state.clues) }
        }
    Column(verticalArrangement = Arrangement.spacedBy(SECTION_GAP_DP.dp)) {
        AreaRectHeader(
            moves = state.moves,
            onUndo = {
                anchor = null
                onAction(AreaRectAction.Undo)
            },
            onGiveUp = {
                anchor = null
                onAction(AreaRectAction.GiveUp)
            },
        )
        GridBoard(
            grid = state.clues,
            onTap = { cell ->
                anchor = handleCellTap(cell, anchor, cell in rectByCell, onAction)
            },
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
        ) { cell, clue ->
            val rectEntry = rectByCell[cell]
            val isValid = rectEntry?.let { validByRect.getValue(it.value) } ?: false
            AreaRectCell(
                cell = cell,
                clue = clue,
                isAnchor = cell == anchor,
                rectEntry = rectEntry,
                isValid = isValid,
            )
        }
    }
}

@Composable
private fun AreaRectHeader(
    moves: Int,
    onUndo: () -> Unit,
    onGiveUp: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.area_rect_counter, moves),
            style = MaterialTheme.typography.titleMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(BUTTON_GAP_DP.dp)) {
            OutlinedButton(onClick = onUndo) {
                Text(stringResource(R.string.area_rect_undo))
            }
            OutlinedButton(onClick = onGiveUp) {
                Text(stringResource(R.string.area_rect_give_up))
            }
        }
    }
}

private fun handleCellTap(
    cell: Cell,
    anchor: Cell?,
    insideRectangle: Boolean,
    onAction: (AreaRectAction) -> Unit,
): Cell? =
    when {
        anchor == null && insideRectangle -> {
            onAction(AreaRectAction.Remove(cell))
            null
        }

        anchor == null -> {
            cell
        }

        anchor == cell -> {
            null
        }

        else -> {
            onAction(AreaRectAction.Place(anchor, cell))
            null
        }
    }

@Composable
private fun AreaRectCell(
    cell: Cell,
    clue: Int?,
    isAnchor: Boolean,
    rectEntry: IndexedValue<Rect>?,
    isValid: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val description = cellDescription(clue = clue, isAnchor = isAnchor, rect = rectEntry?.value, valid = isValid)
    val paletteColor = rectEntry?.let { RECT_PALETTE[it.index % RECT_PALETTE.size] }
    val fillColor =
        when {
            isAnchor -> colors.primaryContainer
            rectEntry != null && !isValid -> colors.errorContainer.copy(alpha = RECT_ALPHA)
            paletteColor != null -> paletteColor.copy(alpha = RECT_ALPHA)
            else -> colors.surface
        }
    val cellModifier =
        if (rectEntry != null) {
            val borderColor = if (isValid) colors.onSurface else colors.error
            Modifier.rectBorders(cell = cell, rect = rectEntry.value, color = borderColor)
        } else {
            val outlineColor = if (isAnchor) colors.primary else colors.outlineVariant
            val outlineWidth = if (isAnchor) ANCHOR_BORDER_DP.dp else CELL_BORDER_DP.dp
            Modifier.border(outlineWidth, outlineColor)
        }
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(fillColor)
                .then(cellModifier)
                .semantics {
                    stateDescription = description
                    selected = isAnchor
                },
        contentAlignment = Alignment.Center,
    ) {
        if (clue != null) {
            Text(
                text = clue.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (rectEntry != null && !isValid) colors.error else colors.onSurface,
            )
        }
    }
}

@Composable
private fun cellDescription(
    clue: Int?,
    isAnchor: Boolean,
    rect: Rect?,
    valid: Boolean,
): String =
    when {
        isAnchor -> {
            clue?.let { stringResource(R.string.area_rect_anchor_clue, it) }
                ?: stringResource(R.string.area_rect_anchor)
        }

        rect != null && valid -> {
            clue?.let { stringResource(R.string.area_rect_rect_clue, rect.area, it) }
                ?: stringResource(R.string.area_rect_rect, rect.area)
        }

        rect != null -> {
            clue?.let { stringResource(R.string.area_rect_invalid_clue, it) }
                ?: stringResource(R.string.area_rect_invalid)
        }

        else -> {
            clue?.let { stringResource(R.string.area_rect_clue, it) }
                ?: stringResource(R.string.area_rect_free)
        }
    }

private fun Modifier.rectBorders(
    cell: Cell,
    rect: Rect,
    color: Color,
): Modifier {
    val sides = rectSides(cell, rect)
    return drawBehind {
        val gap = BORDER_GAP_DP.dp.toPx()
        val outer = Size(size.width + 2 * gap, size.height + 2 * gap)

        fun at(corner: Offset) = Offset(corner.x * outer.width - gap, corner.y * outer.height - gap)

        sides.forEach { (from, to) -> drawLine(color, at(from), at(to), RECT_BORDER_DP.dp.toPx()) }
    }
}

private fun rectSides(
    cell: Cell,
    rect: Rect,
): List<Pair<Offset, Offset>> {
    val topLeft = Offset(0f, 0f)
    val topRight = Offset(1f, 0f)
    val bottomLeft = Offset(0f, 1f)
    val bottomRight = Offset(1f, 1f)
    return listOfNotNull(
        (topLeft to bottomLeft).takeIf { cell.col == rect.left },
        (topLeft to topRight).takeIf { cell.row == rect.top },
        (topRight to bottomRight).takeIf { cell.col == rect.right },
        (bottomLeft to bottomRight).takeIf { cell.row == rect.bottom },
    )
}

@Composable
private fun areaRectSolution(params: AreaRectParams): String {
    val labels = ('A'..'Z') + ('a'..'z')
    val rows =
        params.clues
            .map { cell, _ ->
                val index = params.solution.indexOfFirst { cell in it }
                labels[index].toString()
            }.toRows()
            .joinToString("\n") { it.joinToString(" ") }
    return stringResource(R.string.area_rect_reveal, rows)
}

private const val SECTION_GAP_DP = 12
private const val BUTTON_GAP_DP = 8
private const val CELL_BORDER_DP = 1
private const val ANCHOR_BORDER_DP = 2
private const val BORDER_GAP_DP = 2
private const val RECT_BORDER_DP = 3
private const val RECT_ALPHA = 0.28f

private const val RECT_BLUE = 0xFF1E88E5
private const val RECT_GREEN = 0xFF43A047
private const val RECT_ORANGE = 0xFFFB8C00
private const val RECT_PURPLE = 0xFF8E24AA
private const val RECT_CYAN = 0xFF00ACC1
private const val RECT_PINK = 0xFFD81B60

private val RECT_PALETTE =
    listOf(
        Color(RECT_BLUE),
        Color(RECT_GREEN),
        Color(RECT_ORANGE),
        Color(RECT_PURPLE),
        Color(RECT_CYAN),
        Color(RECT_PINK),
    )
