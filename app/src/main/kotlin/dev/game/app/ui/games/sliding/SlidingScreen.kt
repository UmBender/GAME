package dev.game.app.ui.games.sliding

import androidx.compose.runtime.Composable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.sliding.SlidingAction
import dev.game.core.games.sliding.SlidingGame
import dev.game.core.games.sliding.SlidingParams
import dev.game.core.games.sliding.SlidingState

/** The sliding puzzle and its screen. */
val slidingPlayable: PlayableGame<SlidingParams, SlidingState, SlidingAction> =
    PlayableGame(SlidingGame()) { state, onAction -> SlidingScreen(state, onAction) }

/** The move counter and the give-up button above the board of numbered tiles. */
@Composable
fun SlidingScreen(
    state: SlidingState,
    onAction: (SlidingAction) -> Unit,
) {
    TODO("$state $onAction")
}
