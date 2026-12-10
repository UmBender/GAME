package dev.game.app.ui.games.latinblocks

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.latinblocks.LatinBlocksAction
import dev.game.core.games.latinblocks.LatinBlocksGame
import dev.game.core.games.latinblocks.LatinBlocksParams
import dev.game.core.games.latinblocks.LatinBlocksState

/** Latin square with blocks and its screen. */
val latinBlocksPlayable: PlayableGame<LatinBlocksParams, LatinBlocksState, LatinBlocksAction> =
    PlayableGame(
        LatinBlocksGame(),
        icon = R.drawable.ic_game_latin_blocks,
    ) { state, onAction -> LatinBlocksScreen(state, onAction) }

/** The move counter and give-up button, the board with its blocks, and the digit pad. */
@Composable
fun LatinBlocksScreen(
    state: LatinBlocksState,
    onAction: (LatinBlocksAction) -> Unit,
): Unit = TODO()
