package dev.game.app.ui.grid

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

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
    TODO("$grid $onTap $modifier $enabled $cell")
}
