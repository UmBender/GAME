package dev.game.app.ui.games.lightsout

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.lightsout.LightsOutAction
import dev.game.core.games.lightsout.LightsOutGame
import dev.game.core.games.lightsout.LightsOutParams
import dev.game.core.games.lightsout.LightsOutState

/** Lights out and its screen. */
val lightsOutPlayable: PlayableGame<LightsOutParams, LightsOutState, LightsOutAction> =
    PlayableGame(
        LightsOutGame(),
        icon = R.drawable.ic_game_lights_out,
    ) { state, onAction -> LightsOutScreen(state, onAction) }

/**
 * The tap counter against the par and the give-up button above the board
 * of lights; each cell tells the screen reader whether it is lit.
 */
@Composable
fun LightsOutScreen(
    state: LightsOutState,
    onAction: (LightsOutAction) -> Unit,
) {
    val lit = MaterialTheme.colorScheme.primary
    val off = MaterialTheme.colorScheme.surfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.lights_out_counter, state.taps, state.par),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(LightsOutAction.GiveUp) }) {
                Text(stringResource(R.string.lights_out_give_up))
            }
        }
        GridBoard(
            grid = state.board,
            onTap = { onAction(LightsOutAction.Tap(it)) },
            modifier = Modifier.fillMaxWidth(),
        ) { _, on ->
            val description = stringResource(if (on) R.string.lights_out_lit else R.string.lights_out_off)
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(LIGHT_CORNER.dp))
                        .background(if (on) lit else off)
                        .semantics { stateDescription = description },
            )
        }
    }
}

private const val LIGHT_CORNER = 6
