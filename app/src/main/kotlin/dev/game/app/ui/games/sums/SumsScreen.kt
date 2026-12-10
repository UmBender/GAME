package dev.game.app.ui.games.sums

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.sums.SumsAction
import dev.game.core.games.sums.SumsGame
import dev.game.core.games.sums.SumsParams
import dev.game.core.games.sums.SumsRules
import dev.game.core.games.sums.SumsState
import dev.game.core.grid.Grid

/** Row and column sums and its screen; the result screen shows one solution. */
val sumsPlayable: PlayableGame<SumsParams, SumsState, SumsAction> =
    PlayableGame(
        SumsGame(),
        icon = R.drawable.ic_game_sums,
        reveal = { params -> sumsSolution(params) },
    ) { state, onAction -> SumsScreen(state, onAction) }

/** The toggle counter and the give-up button above the board and its targets. */
@Composable
fun SumsScreen(
    state: SumsState,
    onAction: (SumsAction) -> Unit,
) {
    val side = state.numbers.rows
    val rowSums = SumsRules.rowSums(state.numbers, state.on)
    val colSums = SumsRules.colSums(state.numbers, state.on)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.sums_counter, state.toggles),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(SumsAction.GiveUp) }) {
                Text(stringResource(R.string.sums_give_up))
            }
        }
        GridBoard(
            grid = Grid.of(side + 1, side + 1) { it },
            onTap = { if (it in state.numbers) onAction(SumsAction.Toggle(it)) },
            modifier = Modifier.fillMaxWidth(),
        ) { cell, _ ->
            when {
                cell in state.numbers -> NumberCell(state.numbers[cell], state.on[cell])
                cell.row < side -> TargetCell(rowSums[cell.row], state.rowTargets[cell.row])
                cell.col < side -> TargetCell(colSums[cell.col], state.colTargets[cell.col])
            }
        }
    }
}

/** A number of the board, faded when it is turned off. */
@Composable
private fun NumberCell(
    number: Int,
    on: Boolean,
) {
    val description = stringResource(if (on) R.string.sums_on else R.string.sums_off)
    val colors = MaterialTheme.colorScheme
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .alpha(if (on) 1f else OFF_ALPHA)
                .clip(RoundedCornerShape(TILE_CORNER.dp))
                .background(if (on) colors.primaryContainer else colors.surfaceVariant)
                .semantics { stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number.toString(),
            color = if (on) colors.onPrimaryContainer else colors.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

/** A target with the current [sum] under it, highlighted once they match. */
@Composable
private fun TargetCell(
    sum: Int,
    target: Int,
) {
    val met = sum == target
    val description =
        stringResource(if (met) R.string.sums_target_met else R.string.sums_target, sum, target)
    val colors = MaterialTheme.colorScheme
    val textColor = if (met) colors.onTertiary else colors.onSurface
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(TILE_CORNER.dp))
                .background(if (met) colors.tertiary else Color.Transparent)
                .semantics { stateDescription = description },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = target.toString(),
            color = textColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = sum.toString(),
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

/** The solution of [params] as text, one line per row, with "·" for the cells off. */
@Composable
private fun sumsSolution(params: SumsParams): String {
    val rows =
        params.numbers
            .map { cell, number -> if (params.solution[cell]) number.toString() else "·" }
            .toRows()
            .joinToString("\n") { it.joinToString(" ") }
    return stringResource(R.string.sums_reveal, rows)
}

private const val TILE_CORNER = 6
private const val OFF_ALPHA = 0.38f
