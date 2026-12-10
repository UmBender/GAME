package dev.game.app.ui.games.sums

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.sums.SumsAction
import dev.game.core.games.sums.SumsGame
import dev.game.core.games.sums.SumsParams
import dev.game.core.games.sums.SumsState

/** Row and column sums and its screen; the result screen shows one solution. */
val sumsPlayable: PlayableGame<SumsParams, SumsState, SumsAction> =
    PlayableGame(
        SumsGame(),
        icon = R.drawable.ic_game_sums,
        reveal = { params -> sumsSolution(params) },
    ) { state, onAction -> SumsScreen(state, onAction) }

/** The toggle counter and the give-up button above the board and its targets. */
@Composable
fun SumsScreen(
    state: SumsState,
    onAction: (SumsAction) -> Unit,
): Unit = TODO()

/** The solution of [params] as text, one line per row, with "·" for the cells off. */
@Composable
private fun sumsSolution(params: SumsParams): String = TODO()
