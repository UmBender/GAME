package dev.game.app.ui.games.blindjugs

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.blindjugs.BlindJugsAction
import dev.game.core.games.blindjugs.BlindJugsGame
import dev.game.core.games.blindjugs.BlindJugsParams
import dev.game.core.games.blindjugs.BlindJugsState

/** Blind jugs game and its screen; reveals the shortest BFS solution on result (ADR-T10-1). */
val blindJugsPlayable: PlayableGame<BlindJugsParams, BlindJugsState, BlindJugsAction> =
    PlayableGame(
        BlindJugsGame(),
        icon = R.drawable.ic_game_blind_jugs,
        reveal = { params -> blindJugsReveal(params) },
    ) { state, onAction -> BlindJugsScreen(state, onAction) }

/** Displays the target volume, hidden-volume jug cards, and fill/empty/pour/declare controls. */
@Composable
fun BlindJugsScreen(
    @Suppress("UNUSED_PARAMETER") state: BlindJugsState,
    @Suppress("UNUSED_PARAMETER") onAction: (BlindJugsAction) -> Unit,
) {
    TODO("T40 step 5")
}

@Composable
internal fun blindJugsReveal(
    @Suppress("UNUSED_PARAMETER") params: BlindJugsParams,
): String? = TODO("T40 step 5")
