package dev.game.app.ui.games.arearect

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.arearect.AreaRectAction
import dev.game.core.games.arearect.AreaRectGame
import dev.game.core.games.arearect.AreaRectParams
import dev.game.core.games.arearect.AreaRectState

/** Area Rectangles game and its screen; the result screen reveals the solution partition. */
val areaRectanglesPlayable: PlayableGame<AreaRectParams, AreaRectState, AreaRectAction> =
    PlayableGame(
        AreaRectGame(),
        icon = R.drawable.ic_game_area_rectangles,
        reveal = { TODO("reveal area rectangles solution") },
    ) { state, onAction -> AreaRectScreen(state, onAction) }

/** The move counter, undo and give-up buttons, and grid board with rectangles and area clues. */
@Composable
fun AreaRectScreen(
    state: AreaRectState,
    onAction: (AreaRectAction) -> Unit,
) {
    TODO("render AreaRectScreen")
}
