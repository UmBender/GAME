package dev.game.app.ui.games.tents

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.tents.TentsAction
import dev.game.core.games.tents.TentsGame
import dev.game.core.games.tents.TentsParams
import dev.game.core.games.tents.TentsState

/** Tents and Trees game and its screen; the result screen reveals the solution. */
val tentsPlayable: PlayableGame<TentsParams, TentsState, TentsAction> =
    PlayableGame(
        TentsGame(),
        icon = R.drawable.ic_game_tents,
        reveal = { params -> tentsSolution(params) },
    ) { state, onAction -> TentsScreen(state, onAction) }

/** The move counter, give-up button, board with top/left targets and cells for trees, tents and grass. */
@Composable
fun TentsScreen(
    state: TentsState,
    onAction: (TentsAction) -> Unit,
) {
    TODO()
}

/** The solution of [params] as text, one line per row. */
@Composable
private fun tentsSolution(params: TentsParams): String = TODO()
