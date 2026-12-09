package dev.game.app.ui

import androidx.compose.runtime.Composable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.Clock
import dev.game.core.game.MatchRecord

/**
 * Navigation between home, match and result (ADR-T02-1). Matches start at
 * [levelOf] the game with [nextSeed]; every finished match goes to [onRecord].
 */
@Composable
fun GameApp(
    games: List<PlayableGame<*, *, *>>,
    clock: Clock,
    nextSeed: () -> Long,
    levelOf: (gameId: String) -> Int = { 1 },
    onRecord: (MatchRecord) -> Unit = {},
): Unit = TODO()
