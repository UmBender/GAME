package dev.game.app.ui.games.flashmines

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.flash.FlashHost
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.flash.FlashInput
import dev.game.core.flash.FlashPhase
import dev.game.core.flash.FlashPhases
import dev.game.core.games.flashmines.FlashMinesAction
import dev.game.core.games.flashmines.FlashMinesGame
import dev.game.core.games.flashmines.FlashMinesParams
import dev.game.core.games.flashmines.FlashMinesState
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Flash mines game and its screen; reveals mine coordinates on result (ADR-T10-1). */
val flashMinesPlayable: PlayableGame<FlashMinesParams, FlashMinesState, FlashMinesAction> =
    PlayableGame(
        FlashMinesGame(),
        icon = R.drawable.ic_game_flash_mines,
        reveal = { params -> flashMinesReveal(params) },
    ) { state, onAction -> FlashMinesScreen(state, onAction) }

/** Displays the mine flash phase, then the hidden traversal grid with player position and trail. */
@Composable
fun FlashMinesScreen(
    state: FlashMinesState,
    onAction: (FlashMinesAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val phases =
        remember(state.mines, state.start, state.displayMillis) {
            FlashPhases(state.flashConfig, clock)
        }
    val startedAt = remember(phases) { clock.nowMillis() }
    val lost = state.steppedMine != null || state.gaveUp
    val finished = lost || state.current.row == state.side - 1

    FlashHost(phases) { phase, onInput ->
        val memorizing = phase is FlashPhase.Memorize
        val showMines = memorizing || lost
        val boardEnabled = !memorizing && !finished

        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(HEADER_SPACING_DP.dp),
        ) {
            Header(
                state = state,
                memorizing = memorizing,
                finished = finished,
                onGiveUp = { onAction(FlashMinesAction.GiveUp) },
            )
            GridBoard(
                grid = Grid.of(state.side, state.side) { lookAt(state, it, showMines) },
                onTap = { cell ->
                    if (onInput() == FlashInput.Accepted && !finished) {
                        onAction(FlashMinesAction.Tap(cell = cell, atMillis = clock.nowMillis() - startedAt))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = boardEnabled,
            ) { cell, look ->
                FlashMinesCell(
                    look = look,
                    isGoalRow = cell.row == state.side - 1,
                )
            }
        }
    }
}

@Composable
private fun Header(
    state: FlashMinesState,
    memorizing: Boolean,
    finished: Boolean,
    onGiveUp: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            val statusText =
                if (memorizing) {
                    stringResource(R.string.flash_mines_memorize)
                } else {
                    stringResource(R.string.flash_mines_steps, state.steps)
                }
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.flash_mines_count, state.mines.size),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        OutlinedButton(onClick = onGiveUp, enabled = !finished) {
            Text(stringResource(R.string.flash_mines_give_up))
        }
    }
}

private enum class CellLook(
    @param:StringRes val description: Int,
    val mark: String = "",
) {
    CURRENT(R.string.flash_mines_cell_current, "●"),
    VISITED(R.string.flash_mines_cell_visited, "•"),
    MINE(R.string.flash_mines_cell_mine, "✕"),
    STEPPED_MINE(R.string.flash_mines_cell_stepped_mine, "✕"),
    HIDDEN(R.string.flash_mines_cell_hidden),
}

private fun lookAt(
    state: FlashMinesState,
    cell: Cell,
    showMines: Boolean,
): CellLook =
    when {
        showMines && cell == state.steppedMine -> CellLook.STEPPED_MINE
        showMines && cell in state.mines -> CellLook.MINE
        cell == state.current -> CellLook.CURRENT
        cell in state.visited -> CellLook.VISITED
        else -> CellLook.HIDDEN
    }

@Composable
private fun FlashMinesCell(
    look: CellLook,
    isGoalRow: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val (fill, ink) =
        when (look) {
            CellLook.CURRENT -> colors.primary to colors.onPrimary
            CellLook.VISITED -> colors.primaryContainer to colors.onPrimaryContainer
            CellLook.MINE -> colors.errorContainer to colors.onErrorContainer
            CellLook.STEPPED_MINE -> colors.error to colors.onError
            CellLook.HIDDEN -> colors.surfaceVariant to colors.onSurfaceVariant
        }
    val borderColor =
        if (isGoalRow && look == CellLook.HIDDEN) {
            colors.primary.copy(alpha = GOAL_ROW_BORDER_ALPHA)
        } else {
            Color.Transparent
        }
    val description = stringResource(look.description)
    val shape = RoundedCornerShape(CELL_CORNER_DP.dp)

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(shape)
                .background(fill)
                .border(GOAL_ROW_BORDER_DP.dp, borderColor, shape)
                .semantics { stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (look.mark.isNotEmpty()) {
            Text(
                text = look.mark,
                color = ink,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun flashMinesReveal(params: FlashMinesParams): String {
    val coordinates =
        params.mines
            .sortedWith(compareBy({ it.row }, { it.col }))
            .joinToString(", ") { "(${it.row + 1}, ${it.col + 1})" }
    return stringResource(R.string.flash_mines_reveal, coordinates)
}

private const val HEADER_SPACING_DP = 12
private const val CELL_CORNER_DP = 6
private const val GOAL_ROW_BORDER_DP = 1
private const val GOAL_ROW_BORDER_ALPHA = 0.45f
