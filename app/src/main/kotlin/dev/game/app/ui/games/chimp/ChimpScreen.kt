package dev.game.app.ui.games.chimp

import androidx.compose.runtime.Composable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.chimp.ChimpGame
import dev.game.core.games.chimp.ChimpParams
import dev.game.core.games.chimp.ChimpState
import dev.game.core.games.chimp.ChimpTap

/** The chimp test and its screen. */
val chimpPlayable: PlayableGame<ChimpParams, ChimpState, ChimpTap> =
    PlayableGame(ChimpGame()) { state, onAction -> ChimpScreen(state, onAction) }

/**
 * The board of numbers while memorizing; after the 1, the numbers not yet
 * tapped are covered (ADR-T04-1, ADR-T07-1).
 */
@Composable
fun ChimpScreen(
    state: ChimpState,
    onTap: (ChimpTap) -> Unit,
): Unit = TODO()
