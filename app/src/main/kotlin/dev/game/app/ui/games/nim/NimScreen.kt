package dev.game.app.ui.games.nim

import androidx.compose.runtime.Composable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.nim.NimAction
import dev.game.core.games.nim.NimGame
import dev.game.core.games.nim.NimParams
import dev.game.core.games.nim.NimState

/** Nim against the app and its screen. */
val nimPlayable: PlayableGame<NimParams, NimState, NimAction> =
    PlayableGame(NimGame()) { state, onAction -> NimScreen(state, onAction) }

/** How long the app "thinks" before its reply shows, read from the match clock (ADR-T14-1). */
const val APP_REPLY_PAUSE_MILLIS = 800L

/**
 * One row of sticks per pile; tapping the k-th stick takes it and the
 * rest of its row. After the player's move the sticks are off until the
 * app replies, [APP_REPLY_PAUSE_MILLIS] later.
 */
@Composable
fun NimScreen(
    state: NimState,
    onAction: (NimAction) -> Unit,
) {
    TODO()
}
