package dev.game.app.ui.games.nback

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.nback.NBackAction
import dev.game.core.games.nback.NBackGame
import dev.game.core.games.nback.NBackParams
import dev.game.core.games.nback.NBackState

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
): Unit = TODO()
