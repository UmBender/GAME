package dev.game.app.ui.games.flashmines

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.flashmines.FlashMinesAction
import dev.game.core.games.flashmines.FlashMinesGame
import dev.game.core.games.flashmines.FlashMinesParams
import dev.game.core.games.flashmines.FlashMinesState

/** Flash mines game and its screen; reveals mine coordinates on result (ADR-T10-1). */
val flashMinesPlayable: PlayableGame<FlashMinesParams, FlashMinesState, FlashMinesAction> =
    PlayableGame(
        FlashMinesGame(),
        icon = R.drawable.ic_game_flash_mines,
        reveal = { params -> flashMinesReveal(params) },
    ) { state, onAction -> FlashMinesScreen(state, onAction) }

/** Displays the mine flash phase, then the hidden traversal grid with player position and trail. */
@Composable
fun FlashMinesScreen(
    state: FlashMinesState,
    onAction: (FlashMinesAction) -> Unit,
) {
    TODO()
}

@Composable
private fun flashMinesReveal(params: FlashMinesParams): String = TODO()
