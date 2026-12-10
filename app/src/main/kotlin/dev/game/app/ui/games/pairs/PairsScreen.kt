package dev.game.app.ui.games.pairs

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.pairs.HiddenPairsGame
import dev.game.core.games.pairs.PairsAction
import dev.game.core.games.pairs.PairsParams
import dev.game.core.games.pairs.PairsState

/** Hidden pairs and its screen. */
val hiddenPairsPlayable: PlayableGame<PairsParams, PairsState, PairsAction> =
    PlayableGame(HiddenPairsGame(), icon = R.drawable.ic_game_hidden_pairs) { state, onAction ->
        PairsScreen(state, onAction)
    }

/** The cards face up during the peek; then the board to turn two at a time, the mistakes and "Desistir". */
@Composable
fun PairsScreen(
    state: PairsState,
    onAction: (PairsAction) -> Unit,
): Unit = TODO()
