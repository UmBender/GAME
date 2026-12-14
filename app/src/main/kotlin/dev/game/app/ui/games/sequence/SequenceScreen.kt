package dev.game.app.ui.games.sequence

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.sequence.SequenceAction
import dev.game.core.games.sequence.SequenceGame
import dev.game.core.games.sequence.SequenceParams
import dev.game.core.games.sequence.SequenceState

/** Transformed sequence game and its screen; reveals expected sequence on result (ADR-T10-1). */
val transformedSequencePlayable: PlayableGame<SequenceParams, SequenceState, SequenceAction> =
    PlayableGame(
        SequenceGame(),
        icon = R.drawable.ic_game_transformed_sequence,
        reveal = { params -> sequenceReveal(params) },
    ) { state, onAction -> SequenceScreen(state, onAction) }

/** Displays the transform prompt, round progress, give-up button, and the flashing grid. */
@Composable
fun SequenceScreen(
    state: SequenceState,
    onAction: (SequenceAction) -> Unit,
) {
    TODO()
}

@Composable
private fun sequenceReveal(params: SequenceParams): String = TODO()
