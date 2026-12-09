package dev.game.app.ui.games.hiddencode

import androidx.compose.runtime.Composable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.hiddencode.HiddenCodeGame
import dev.game.core.games.hiddencode.HiddenCodeGuess
import dev.game.core.games.hiddencode.HiddenCodeParams
import dev.game.core.games.hiddencode.HiddenCodeState

/** The hidden code game and its screen; the result reveals the secret (ADR-T10-1). */
val hiddenCodePlayable: PlayableGame<HiddenCodeParams, HiddenCodeState, HiddenCodeGuess> =
    PlayableGame(HiddenCodeGame(), reveal = { TODO() }) { state, onAction -> HiddenCodeScreen(state, onAction) }

/**
 * The rules of the level, the guesses left, the last guess with its
 * feedback, the code being typed and a keypad of one colored key per
 * symbol. Earlier guesses are never drawn.
 */
@Composable
fun HiddenCodeScreen(
    state: HiddenCodeState,
    onGuess: (HiddenCodeGuess) -> Unit,
): Unit = TODO()
