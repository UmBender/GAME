package dev.game.app.ui.games.lightsout

import androidx.compose.runtime.Composable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.lightsout.LightsOutAction
import dev.game.core.games.lightsout.LightsOutGame
import dev.game.core.games.lightsout.LightsOutParams
import dev.game.core.games.lightsout.LightsOutState

/** Lights out and its screen. */
val lightsOutPlayable: PlayableGame<LightsOutParams, LightsOutState, LightsOutAction> =
    PlayableGame(LightsOutGame()) { state, onAction -> LightsOutScreen(state, onAction) }

/** The tap counter against the par, the give-up button and the board of lights. */
@Composable
fun LightsOutScreen(
    state: LightsOutState,
    onAction: (LightsOutAction) -> Unit,
): Unit = TODO()
