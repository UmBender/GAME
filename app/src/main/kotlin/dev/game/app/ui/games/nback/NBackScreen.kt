package dev.game.app.ui.games.nback

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.nback.NBackAction
import dev.game.core.games.nback.NBackChannel
import dev.game.core.games.nback.NBackGame
import dev.game.core.games.nback.NBackParams
import dev.game.core.games.nback.NBackState
import dev.game.core.games.nback.stepAt
import dev.game.core.grid.Grid

/** Dual N-Back and its screen. */
val nBackPlayable: PlayableGame<NBackParams, NBackState, NBackAction> =
    PlayableGame(NBackGame(), icon = R.drawable.ic_game_nback) { state, onAction ->
        NBackScreen(state, onAction)
    }

/**
 * N, the step number, the 3 × 3 grid with the lit digit and the "Posição"
 * and "Dígito" buttons; the steps follow the match clock (ADR-T15-1).
 */
@Composable
fun NBackScreen(
    state: NBackState,
    onAction: (NBackAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val startedAt = remember(state.n, state.seed) { clock.nowMillis() }
    val elapsed = { clock.nowMillis() - startedAt }
    val act by rememberUpdatedState(onAction)
    val steps = state.stimuli.size
    var step by remember(startedAt) { mutableIntStateOf(stepAt(elapsed(), steps)) }
    var lit by remember(startedAt) { mutableStateOf(isLit(elapsed())) }

    // Follows the clock frame by frame while the steps run, then ends the match.
    LaunchedEffect(startedAt) {
        var now = elapsed()
        while (now < steps * NBackGame.STEP_MILLIS) {
            now = withFrameNanos { elapsed() }
            step = stepAt(now, steps)
            lit = isLit(now)
        }
        act(NBackAction.Tick(now))
    }

    val stimulus = state.stimuli[step]
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(text = stringResource(R.string.nback_level, state.n))
            Text(text = stringResource(R.string.nback_step, step + 1, steps))
        }
        GridBoard(
            grid = Grid.of(SIDE, SIDE) { lit && it.row * SIDE + it.col == stimulus.position },
            onTap = {},
            modifier = Modifier.widthIn(max = BOARD_WIDTH.dp).fillMaxWidth(),
            enabled = false,
        ) { _, on -> NBackCell(stimulus.digit.takeIf { on }) }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChannelButton(R.string.nback_position, marked = step in state.positionPresses) {
                act(NBackAction.Press(NBackChannel.POSITION, elapsed()))
            }
            ChannelButton(R.string.nback_digit, marked = step in state.digitPresses) {
                act(NBackAction.Press(NBackChannel.DIGIT, elapsed()))
            }
        }
    }
}

private fun isLit(elapsedMillis: Long): Boolean = elapsedMillis % NBackGame.STEP_MILLIS < NBackGame.LIT_MILLIS

/** A cell of the grid, lit when it has a [digit] to show. */
@Composable
private fun NBackCell(digit: Int?) {
    val colors = MaterialTheme.colorScheme
    val description =
        if (digit == null) {
            stringResource(R.string.nback_dark)
        } else {
            stringResource(R.string.nback_lit, digit)
        }
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(CELL_CORNER.dp))
                .background(if (digit == null) colors.surfaceVariant else colors.primary)
                .semantics { stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (digit != null) {
            Text(text = digit.toString(), color = colors.onPrimary, style = MaterialTheme.typography.displaySmall)
        }
    }
}

/** A channel's button; [marked] says it was tapped in this step, not whether that was right. */
@Composable
private fun ChannelButton(
    @StringRes label: Int,
    marked: Boolean,
    onClick: () -> Unit,
) {
    val description = stringResource(if (marked) R.string.nback_marked else R.string.nback_unmarked)
    Button(
        onClick = onClick,
        modifier =
            Modifier
                .size(width = BUTTON_WIDTH.dp, height = BUTTON_HEIGHT.dp)
                .semantics { stateDescription = description },
        colors = if (marked) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
    ) {
        Text(stringResource(label))
    }
}

private const val SIDE = 3
private const val BOARD_WIDTH = 300
private const val CELL_CORNER = 6
private const val BUTTON_WIDTH = 140
private const val BUTTON_HEIGHT = 64
