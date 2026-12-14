package dev.game.app.ui.games.skyscrapers

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.skyscrapers.SkyscrapersAction
import dev.game.core.games.skyscrapers.SkyscrapersGame
import dev.game.core.games.skyscrapers.SkyscrapersParams
import dev.game.core.games.skyscrapers.SkyscrapersState

/** Skyscrapers game and its screen; the result screen shows the solution. */
val skyscrapersPlayable: PlayableGame<SkyscrapersParams, SkyscrapersState, SkyscrapersAction> =
    PlayableGame(
        SkyscrapersGame(),
        icon = R.drawable.ic_game_skyscrapers,
        reveal = { params -> skyscrapersSolution(params) },
    ) { state, onAction -> SkyscrapersScreen(state, onAction) }

/** The move counter and give-up button, the board with four-sided clues, and the digit pad. */
@Composable
fun SkyscrapersScreen(
    state: SkyscrapersState,
    onAction: (SkyscrapersAction) -> Unit,
) {
    TODO()
}

/** The solution of [params] as text, one line per row. */
@Composable
private fun skyscrapersSolution(params: SkyscrapersParams): String = TODO()
