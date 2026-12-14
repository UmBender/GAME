package dev.game.app.ui.games.cornerqueen

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.cornerqueen.CornerQueenAction
import dev.game.core.games.cornerqueen.CornerQueenGame
import dev.game.core.games.cornerqueen.CornerQueenParams
import dev.game.core.games.cornerqueen.CornerQueenState

/** Corner Queen against the app and its screen; reveals a winning initial move (ADR-T10-1). */
val cornerQueenPlayable: PlayableGame<CornerQueenParams, CornerQueenState, CornerQueenAction> =
    PlayableGame(
        CornerQueenGame(),
        icon = R.drawable.ic_game_corner_queen,
        reveal = { params -> cornerQueenReveal(params) },
    ) { state, onAction -> CornerQueenScreen(state, onAction) }

/** How long the app pauses before its reply shows, read from the match clock (ADR-T14-1). */
const val APP_REPLY_PAUSE_MILLIS = 800L

/** How long cold cells stay highlighted at the start of levels 1 and 2, read from the match clock. */
const val HINT_DURATION_MILLIS = 3_000L

/** Displays the queen board, reachable squares, cold-cell hint on early levels, and turn banner. */
@Composable
fun CornerQueenScreen(
    state: CornerQueenState,
    onAction: (CornerQueenAction) -> Unit,
) {
    TODO()
}

@Composable
private fun cornerQueenReveal(params: CornerQueenParams): String = TODO()
