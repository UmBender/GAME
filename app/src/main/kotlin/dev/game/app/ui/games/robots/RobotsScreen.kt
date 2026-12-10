package dev.game.app.ui.games.robots

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.robots.RobotsAction
import dev.game.core.games.robots.RobotsGame
import dev.game.core.games.robots.RobotsParams
import dev.game.core.games.robots.RobotsState

/** Sliding robots and its screen; the result screen lists a minimal solution. */
val robotsPlayable: PlayableGame<RobotsParams, RobotsState, RobotsAction> =
    PlayableGame(
        RobotsGame(),
        icon = R.drawable.ic_game_sliding_robots,
        reveal = { TODO() },
    ) { state, onAction -> RobotsScreen(state, onAction) }

/** The move counter, the board, the direction arrows and the match buttons. */
@Composable
fun RobotsScreen(
    state: RobotsState,
    onAction: (RobotsAction) -> Unit,
) {
    TODO()
}
