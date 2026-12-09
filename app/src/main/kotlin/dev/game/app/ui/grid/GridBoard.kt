package dev.game.app.ui.grid

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

private val CellGap = 2.dp

/**
 * Draws [grid] as square cells as large as fit the available width and
 * height, each with [cell] inside and described as "Linha L, coluna C";
 * a tap calls [onTap] with its cell unless the board is not [enabled]
 * (ADR-T05-1).
 */
@Composable
fun <T> GridBoard(
    grid: Grid<T>,
    onTap: (Cell) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cell: @Composable (cell: Cell, value: T) -> Unit,
) {
    BoxWithConstraints(modifier = modifier) {
        val side = cellSide(maxWidth / grid.cols, maxHeight / grid.rows)
        Column {
            for (row in 0 until grid.rows) {
                Row {
                    for (col in 0 until grid.cols) {
                        val position = Cell(row, col)
                        val description = stringResource(R.string.grid_cell, row + 1, col + 1)
                        Box(
                            modifier =
                                Modifier
                                    .size(side)
                                    .semantics(mergeDescendants = true) { contentDescription = description }
                                    .clickable(enabled = enabled) { onTap(position) }
                                    .padding(CellGap),
                            contentAlignment = Alignment.Center,
                        ) {
                            cell(position, grid[position])
                        }
                    }
                }
            }
        }
    }
}

/** The side of a square cell: the smaller fit, or the width's when the height has no limit. */
private fun cellSide(
    byWidth: Dp,
    byHeight: Dp,
): Dp = if (byHeight == Dp.Infinity) byWidth else minOf(byWidth, byHeight)
