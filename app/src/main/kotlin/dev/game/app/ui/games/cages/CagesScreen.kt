package dev.game.app.ui.games.cages

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.cages.CagesAction
import dev.game.core.games.cages.CagesGame
import dev.game.core.games.cages.CagesParams
import dev.game.core.games.cages.CagesState

/** Arithmetic cages and its screen; the result screen shows the solution. */
val cagesPlayable: PlayableGame<CagesParams, CagesState, CagesAction> =
    PlayableGame(
        CagesGame(),
        icon = R.drawable.ic_game_cages,
        reveal = { params -> cagesSolution(params) },
    ) { state, onAction -> CagesScreen(state, onAction) }

/** The move counter and give-up button, the board with its cages, and the digit pad. */
@Composable
fun CagesScreen(
    state: CagesState,
    onAction: (CagesAction) -> Unit,
): Unit = TODO()

/** The solution of [params] as text, one line per row. */
@Composable
private fun cagesSolution(params: CagesParams): String = TODO()
