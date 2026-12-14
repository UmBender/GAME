package dev.game.app.ui.games.blindmaze

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.blindmaze.BlindMazeAction
import dev.game.core.games.blindmaze.BlindMazeGame
import dev.game.core.games.blindmaze.BlindMazeParams
import dev.game.core.games.blindmaze.BlindMazeState

/** Blind maze game and its screen; reveals the solution path on result (ADR-T10-1). */
val blindMazePlayable: PlayableGame<BlindMazeParams, BlindMazeState, BlindMazeAction> =
    PlayableGame(
        BlindMazeGame(),
        icon = R.drawable.ic_game_blind_maze,
        reveal = { params -> blindMazeReveal(params) },
    ) { state, onAction -> BlindMazeScreen(state, onAction) }

/** Displays the maze flash phase, then navigation with hidden interior walls and bump counter. */
@Composable
fun BlindMazeScreen(
    state: BlindMazeState,
    onAction: (BlindMazeAction) -> Unit,
) {
    TODO()
}

@Composable
private fun blindMazeReveal(params: BlindMazeParams): String = TODO()
