package dev.game.app.ui.games.pattern

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.pattern.VisualPatternAction
import dev.game.core.games.pattern.VisualPatternGame
import dev.game.core.games.pattern.VisualPatternParams
import dev.game.core.games.pattern.VisualPatternState

/** Visual pattern and its screen. */
val visualPatternPlayable: PlayableGame<VisualPatternParams, VisualPatternState, VisualPatternAction> =
    PlayableGame(VisualPatternGame(), icon = R.drawable.ic_game_pattern) { state, onAction ->
        VisualPatternScreen(state, onAction)
    }

/**
 * The pattern while memorizing; then the board to paint and "Pronto"; after
 * a wrong answer, the right cells over the painted ones and "Continuar".
 */
@Composable
fun VisualPatternScreen(
    state: VisualPatternState,
    onAction: (VisualPatternAction) -> Unit,
) {
    TODO("draw $state, sending to $onAction")
}
