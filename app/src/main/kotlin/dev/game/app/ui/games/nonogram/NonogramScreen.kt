package dev.game.app.ui.games.nonogram

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.nonogram.NonogramAction
import dev.game.core.games.nonogram.NonogramGame
import dev.game.core.games.nonogram.NonogramParams
import dev.game.core.games.nonogram.NonogramState

/** Nonogram and its screen; the result screen shows the answer the clues came from. */
val nonogramPlayable: PlayableGame<NonogramParams, NonogramState, NonogramAction> =
    PlayableGame(
        NonogramGame(),
        icon = R.drawable.ic_game_nonogram,
        reveal = { params -> nonogramSolution(params) },
    ) { state, onAction -> NonogramScreen(state, onAction) }

/** The tap counter and the give-up button above the grid and its clues. */
@Composable
fun NonogramScreen(
    state: NonogramState,
    onAction: (NonogramAction) -> Unit,
) {
    TODO()
}

/** The answer of [params] as text, one line per row, with "#" filled and "·" empty. */
@Composable
private fun nonogramSolution(params: NonogramParams): String = TODO()
