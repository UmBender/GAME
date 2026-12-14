package dev.game.app.ui.games.tents

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.tents.CellMark
import dev.game.core.games.tents.ClueStatus
import dev.game.core.games.tents.TentsAction
import dev.game.core.games.tents.TentsGame
import dev.game.core.games.tents.TentsParams
import dev.game.core.games.tents.TentsRules
import dev.game.core.games.tents.TentsState

/** Tents and Trees game and its screen; the result screen reveals the solution. */
val tentsPlayable: PlayableGame<TentsParams, TentsState, TentsAction> =
    PlayableGame(
        TentsGame(),
        icon = R.drawable.ic_game_tents,
        reveal = { params -> tentsSolution(params) },
    ) { state, onAction -> TentsScreen(state, onAction) }

/** The move counter, give-up button, board with top/left targets and cells for trees, tents and grass. */
@Composable
fun TentsScreen(
    state: TentsState,
    onAction: (TentsAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SECTION_GAP_DP.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.tents_counter, state.moves),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.tents_tents_left, state.tentCount, state.treeCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(onClick = { onAction(TentsAction.GiveUp) }) {
                Text(stringResource(R.string.tents_give_up))
            }
        }
        CluedBoard(
            state = state,
            onAction = onAction,
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
        )
    }
}

@Composable
private fun CluedBoard(
    state: TentsState,
    onAction: (TentsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowCounts = TentsRules.rowTentCounts(state.marks)
    val colCounts = TentsRules.colTentCounts(state.marks)
    val touching = TentsRules.touchingTents(state.marks)
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val available = if (maxHeight == Dp.Infinity) maxWidth else minOf(maxWidth, maxHeight)
        val cellSide = available / (state.side + CLUE_BAND_RATIO)
        val clueBand = cellSide * CLUE_BAND_RATIO
        val boardSide = cellSide * state.side
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.size(clueBand))
                state.colTargets.forEachIndexed { col, target ->
                    ClueCell(
                        label = target?.let { stringResource(R.string.tents_clue_col, col + 1, it) },
                        target = target,
                        actual = colCounts[col],
                        modifier = Modifier.width(cellSide).height(clueBand),
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    state.rowTargets.forEachIndexed { row, target ->
                        ClueCell(
                            label = target?.let { stringResource(R.string.tents_clue_row, row + 1, it) },
                            target = target,
                            actual = rowCounts[row],
                            modifier = Modifier.width(clueBand).height(cellSide),
                        )
                    }
                }
                GridBoard(
                    grid = state.marks,
                    onTap = { onAction(TentsAction.Tap(it)) },
                    modifier = Modifier.size(boardSide),
                ) { cell, mark ->
                    TentsCell(
                        hasTree = state.trees[cell],
                        mark = mark,
                        conflict = cell in touching,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClueCell(
    label: String?,
    target: Int?,
    actual: Int,
    modifier: Modifier = Modifier,
) {
    val status = TentsRules.clueStatus(actual, target)
    if (target == null || label == null || status == null) {
        Box(modifier = modifier)
        return
    }
    val style = clueStyle(status)
    val shape = RoundedCornerShape(CLUE_CORNER_DP.dp)
    Box(
        modifier =
            modifier
                .padding(CLUE_PAD_DP.dp)
                .background(style.background, shape)
                .border(CELL_BORDER_DP.dp, style.border, shape)
                .semantics(mergeDescendants = true) {
                    contentDescription = label
                    stateDescription = style.stateText
                },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = target.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = style.textColor,
        )
    }
}

private data class ClueStyle(
    val background: Color,
    val border: Color,
    val textColor: Color,
    val stateText: String,
)

@Composable
private fun clueStyle(status: ClueStatus): ClueStyle {
    val colors = MaterialTheme.colorScheme
    return when (status) {
        ClueStatus.OPEN -> {
            ClueStyle(
                background = colors.surfaceVariant,
                border = colors.outlineVariant,
                textColor = colors.onSurfaceVariant,
                stateText = stringResource(R.string.tents_clue_open),
            )
        }

        ClueStatus.SATISFIED -> {
            ClueStyle(
                background = colors.secondaryContainer,
                border = colors.secondary,
                textColor = colors.onSecondaryContainer,
                stateText = stringResource(R.string.tents_clue_satisfied),
            )
        }

        ClueStatus.VIOLATED -> {
            ClueStyle(
                background = colors.errorContainer,
                border = colors.error,
                textColor = colors.onErrorContainer,
                stateText = stringResource(R.string.tents_clue_violated),
            )
        }
    }
}

@Composable
private fun TentsCell(
    hasTree: Boolean,
    mark: CellMark,
    conflict: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val description = cellDescription(hasTree, mark, conflict)
    val background =
        when {
            conflict -> colors.errorContainer
            hasTree -> TreeField
            mark == CellMark.GRASS -> GrassField
            else -> colors.surface
        }
    val borderColor = if (conflict) colors.error else colors.outlineVariant
    val shape = RoundedCornerShape(CELL_CORNER_DP.dp)
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(shape)
                .background(background)
                .border(CELL_BORDER_DP.dp, borderColor, shape)
                .semantics { stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        when {
            hasTree -> {
                Canvas(modifier = Modifier.fillMaxSize()) { drawTree() }
            }

            mark == CellMark.TENT -> {
                val tentColor = if (conflict) colors.error else TentBrown
                Canvas(modifier = Modifier.fillMaxSize()) { drawTent(tentColor) }
            }

            mark == CellMark.GRASS -> {
                Canvas(modifier = Modifier.fillMaxSize()) { drawGrass() }
            }
        }
    }
}

@Composable
private fun cellDescription(
    hasTree: Boolean,
    mark: CellMark,
    conflict: Boolean,
): String =
    stringResource(
        when {
            hasTree -> R.string.tents_tree
            mark == CellMark.TENT && conflict -> R.string.tents_tent_conflict
            mark == CellMark.TENT -> R.string.tents_tent
            mark == CellMark.GRASS -> R.string.tents_grass
            else -> R.string.tents_empty
        },
    )

private fun DrawScope.drawTree() {
    val w = size.width
    val h = size.height
    val trunkW = w * TRUNK_WIDTH_FRAC
    val trunkH = h * TRUNK_HEIGHT_FRAC
    drawRect(
        color = TrunkBrown,
        topLeft = Offset((w - trunkW) / 2f, h * TRUNK_TOP_FRAC),
        size = Size(trunkW, trunkH),
    )
    val crown =
        Path().apply {
            moveTo(w * HALF, h * CROWN_TOP_FRAC)
            lineTo(w * (1f - CROWN_SIDE_PAD), h * CROWN_BOTTOM_FRAC)
            lineTo(w * CROWN_SIDE_PAD, h * CROWN_BOTTOM_FRAC)
            close()
        }
    drawPath(path = crown, color = PineGreen)
}

private fun DrawScope.drawTent(color: Color) {
    val w = size.width
    val h = size.height
    val outer =
        Path().apply {
            moveTo(w * HALF, h * TENT_TOP_FRAC)
            lineTo(w * (1f - TENT_SIDE_PAD), h * TENT_BOTTOM_FRAC)
            lineTo(w * TENT_SIDE_PAD, h * TENT_BOTTOM_FRAC)
            close()
        }
    drawPath(path = outer, color = color)
    val door =
        Path().apply {
            moveTo(w * HALF, h * DOOR_TOP_FRAC)
            lineTo(w * (HALF + DOOR_HALF_WIDTH), h * TENT_BOTTOM_FRAC)
            lineTo(w * (HALF - DOOR_HALF_WIDTH), h * TENT_BOTTOM_FRAC)
            close()
        }
    drawPath(path = door, color = TentDoor)
}

private fun DrawScope.drawGrass() {
    val w = size.width
    val h = size.height
    val stroke = w * GRASS_STROKE_FRAC
    drawLine(
        color = GrassGreen,
        start = Offset(w * GRASS_LEFT_START, h * GRASS_BOTTOM_FRAC),
        end = Offset(w * GRASS_LEFT_END, h * GRASS_TOP_FRAC),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = GrassGreen,
        start = Offset(w * HALF, h * GRASS_BOTTOM_FRAC),
        end = Offset(w * HALF, h * GRASS_MID_TOP_FRAC),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = GrassGreen,
        start = Offset(w * GRASS_RIGHT_START, h * GRASS_BOTTOM_FRAC),
        end = Offset(w * GRASS_RIGHT_END, h * GRASS_TOP_FRAC),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
}

/** The solution of [params] as text, one line per row. */
@Composable
private fun tentsSolution(params: TentsParams): String {
    val rows =
        params.trees
            .map { cell, hasTree ->
                when {
                    cell in params.solution -> "B"
                    hasTree -> "A"
                    else -> "·"
                }
            }.toRows()
            .joinToString("\n") { it.joinToString(" ") }
    return stringResource(R.string.tents_reveal, rows)
}

private val PineGreen = Color(color = 0xFF2E7D32)
private val TrunkBrown = Color(color = 0xFF6D4C41)
private val TreeField = Color(color = 0xFFE8F5E9)
private val TentBrown = Color(color = 0xFFD84315)
private val TentDoor = Color(color = 0xFF3E2723)
private val GrassGreen = Color(color = 0xFF558B2F)
private val GrassField = Color(color = 0xFFF1F8E9)

private const val SECTION_GAP_DP = 12
private const val CELL_BORDER_DP = 1
private const val CELL_CORNER_DP = 4
private const val CLUE_CORNER_DP = 6
private const val CLUE_PAD_DP = 2
private const val CLUE_BAND_RATIO = 0.72f
private const val HALF = 0.5f
private const val TRUNK_WIDTH_FRAC = 0.16f
private const val TRUNK_HEIGHT_FRAC = 0.2f
private const val TRUNK_TOP_FRAC = 0.68f
private const val CROWN_TOP_FRAC = 0.14f
private const val CROWN_BOTTOM_FRAC = 0.72f
private const val CROWN_SIDE_PAD = 0.18f
private const val TENT_TOP_FRAC = 0.2f
private const val TENT_BOTTOM_FRAC = 0.82f
private const val TENT_SIDE_PAD = 0.14f
private const val DOOR_TOP_FRAC = 0.52f
private const val DOOR_HALF_WIDTH = 0.12f
private const val GRASS_STROKE_FRAC = 0.08f
private const val GRASS_BOTTOM_FRAC = 0.68f
private const val GRASS_TOP_FRAC = 0.36f
private const val GRASS_MID_TOP_FRAC = 0.30f
private const val GRASS_LEFT_START = 0.36f
private const val GRASS_LEFT_END = 0.26f
private const val GRASS_RIGHT_START = 0.64f
private const val GRASS_RIGHT_END = 0.74f
