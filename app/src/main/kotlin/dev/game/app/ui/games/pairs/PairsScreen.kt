package dev.game.app.ui.games.pairs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.flash.FlashHost
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.flash.FlashPhase
import dev.game.core.flash.FlashPhases
import dev.game.core.games.pairs.HiddenPairsGame
import dev.game.core.games.pairs.PairsAction
import dev.game.core.games.pairs.PairsParams
import dev.game.core.games.pairs.PairsState
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Hidden pairs and its screen. */
val hiddenPairsPlayable: PlayableGame<PairsParams, PairsState, PairsAction> =
    PlayableGame(HiddenPairsGame(), icon = R.drawable.ic_game_hidden_pairs) { state, onAction ->
        PairsScreen(state, onAction)
    }

/** The cards face up during the peek; then the board to turn two at a time, the mistakes and "Desistir". */
@Composable
fun PairsScreen(
    state: PairsState,
    onAction: (PairsAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val phases =
        remember(state.cards) {
            FlashPhases(FlashConfig(Exposure.Whole(state.peekMillis)), clock)
        }
    FlipBackTimer(state.faceUp, onAction)

    FlashHost(phases) { phase, _ ->
        val peeking = phase is FlashPhase.Memorize
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.pairs_mistakes, state.mistakes, state.allowedMistakes),
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(onClick = { onAction(PairsAction.GiveUp) }) {
                    Text(stringResource(R.string.pairs_give_up))
                }
            }
            GridBoard(
                grid = Grid.of(state.rows, state.cols) { faceAt(state, it, peeking) },
                onTap = { onAction(PairsAction.Flip(it)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !peeking,
            ) { _, symbol -> PairsCard(symbol) }
        }
    }
}

/** Sends [PairsAction.FlipBack] once the match clock has shown a wrong pair long enough. */
@Composable
private fun FlipBackTimer(
    faceUp: List<Cell>,
    onAction: (PairsAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val act by rememberUpdatedState(onAction)
    LaunchedEffect(faceUp) {
        if (faceUp.size == 2) {
            val until = clock.nowMillis() + HiddenPairsGame.FLIP_BACK_MILLIS
            while (clock.nowMillis() < until) {
                withFrameNanos { }
            }
            act(PairsAction.FlipBack)
        }
    }
}

/** The symbol showing at [cell], or null while its card is face down. */
private fun faceAt(
    state: PairsState,
    cell: Cell,
    peeking: Boolean,
): Int? =
    if (peeking || cell in state.matched || cell in state.faceUp) {
        state.symbolAt(cell)
    } else {
        null
    }
