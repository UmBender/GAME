package dev.game.app.ui.match

import androidx.compose.runtime.Composable
import dev.game.core.Clock
import dev.game.core.game.GameParams
import dev.game.core.game.MatchRecord

/**
 * A match of [playable] at [level] from [seed], timed by [clock]. Back asks
 * before abandoning; [onFinished] gets the record once it is won, lost or
 * abandoned.
 */
@Composable
fun <P : GameParams<S>, S, A> MatchScreen(
    playable: PlayableGame<P, S, A>,
    level: Int,
    seed: Long,
    clock: Clock,
    onFinished: (MatchRecord) -> Unit,
): Unit = TODO()
