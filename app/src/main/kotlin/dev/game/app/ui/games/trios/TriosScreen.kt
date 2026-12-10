package dev.game.app.ui.games.trios

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.trios.TriosAction
import dev.game.core.games.trios.TriosGame
import dev.game.core.games.trios.TriosParams
import dev.game.core.games.trios.TriosState

/** The trios game and its screen. */
val triosPlayable: PlayableGame<TriosParams, TriosState, TriosAction> =
    PlayableGame(
        TriosGame(),
        icon = R.drawable.ic_game_trios,
    ) { state, onAction -> TriosScreen(state, onAction) }

/** Time left, trios found and target, the table in three columns and the give up button. */
@Composable
fun TriosScreen(
    state: TriosState,
    onAction: (TriosAction) -> Unit,
) {
    TODO()
}
