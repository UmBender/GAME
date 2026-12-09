package dev.game.app.ui.match

import androidx.compose.runtime.Composable
import dev.game.core.game.Game
import dev.game.core.game.GameParams

/** A [game] and the composable that draws its state and emits its actions (ADR-T02-1). */
class PlayableGame<P : GameParams<S>, S, A>(
    val game: Game<P, S, A>,
    val content: @Composable (state: S, onAction: (A) -> Unit) -> Unit,
)
