package dev.game.app.ui.games.lamps

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.lamps.LampsAction
import dev.game.core.games.lamps.LampsGame
import dev.game.core.games.lamps.LampsParams
import dev.game.core.games.lamps.LampsState

/** Light up and its screen; the result reveals one solution (ADR-T10-1). */
val lampsPlayable: PlayableGame<LampsParams, LampsState, LampsAction> =
    PlayableGame(
        LampsGame(),
        icon = R.drawable.ic_game_lamps,
        reveal = { TODO() },
    ) { state, onAction -> LampsScreen(state, onAction) }

/** The tap counter and give-up button above the board; each cell tells the screen reader its state. */
@Composable
fun LampsScreen(
    state: LampsState,
    onAction: (LampsAction) -> Unit,
) {
    TODO()
}
