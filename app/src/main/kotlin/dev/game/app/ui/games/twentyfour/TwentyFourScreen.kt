package dev.game.app.ui.games.twentyfour

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.twentyfour.TwentyFourAction
import dev.game.core.games.twentyfour.TwentyFourGame
import dev.game.core.games.twentyfour.TwentyFourParams
import dev.game.core.games.twentyfour.TwentyFourState

/** The 24 game and its screen; the result screen shows a solution of every round. */
val twentyFourPlayable: PlayableGame<TwentyFourParams, TwentyFourState, TwentyFourAction> =
    PlayableGame(
        TwentyFourGame(),
        icon = R.drawable.ic_game_twenty_four,
        reveal = { params -> twentyFourSolutions(params) },
    ) { state, onAction -> TwentyFourScreen(state, onAction) }

/**
 * The round counter, the cards in a row, the four operators and the undo,
 * restart, skip and give-up buttons.
 */
@Composable
fun TwentyFourScreen(
    state: TwentyFourState,
    onAction: (TwentyFourAction) -> Unit,
) {
    TODO()
}

@Composable
private fun twentyFourSolutions(params: TwentyFourParams): String = TODO()
