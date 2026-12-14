package dev.game.app.ui.games.inequalities

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.inequalities.InequalitiesAction
import dev.game.core.games.inequalities.InequalitiesGame
import dev.game.core.games.inequalities.InequalitiesParams
import dev.game.core.games.inequalities.InequalitiesState

/** Inequalities game and its screen; the result screen shows the solution. */
val inequalitiesPlayable: PlayableGame<InequalitiesParams, InequalitiesState, InequalitiesAction> =
    PlayableGame(
        InequalitiesGame(),
        icon = R.drawable.ic_game_inequalities,
        reveal = { params -> inequalitiesSolution(params) },
    ) { state, onAction -> InequalitiesScreen(state, onAction) }

/** The move counter and give-up button, the board with inequality clues, and the digit pad. */
@Composable
fun InequalitiesScreen(
    state: InequalitiesState,
    onAction: (InequalitiesAction) -> Unit,
) {
    TODO()
}

/** The solution of [params] as text, one line per row. */
@Composable
private fun inequalitiesSolution(params: InequalitiesParams): String = TODO()
