package dev.game.app.ui.games.bridges

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.bridges.BridgesAction
import dev.game.core.games.bridges.BridgesGame
import dev.game.core.games.bridges.BridgesParams
import dev.game.core.games.bridges.BridgesState

/** Bridges and its screen; the result screen lists one solution. */
val bridgesPlayable: PlayableGame<BridgesParams, BridgesState, BridgesAction> =
    PlayableGame(
        BridgesGame(),
        icon = R.drawable.ic_game_bridges,
        reveal = { params -> bridgesSolution(params) },
    ) { state, onAction -> BridgesScreen(state, onAction) }

/** The tap counter and the give-up button above the islands and their bridges. */
@Composable
fun BridgesScreen(
    state: BridgesState,
    onAction: (BridgesAction) -> Unit,
): Unit = TODO()

/** The solution of [params] as a list of bridges, by the line and column of their ends. */
@Composable
private fun bridgesSolution(params: BridgesParams): String = TODO()
