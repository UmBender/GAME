package dev.game.core.game

import dev.game.core.Clock

/**
 * The match engine: plays actions on [game] from [params] and times the
 * match with [clock], from creation until it is won, lost or abandoned.
 */
class MatchSession<P : GameParams<S>, S, A>(
    val game: Game<P, S, A>,
    val params: P,
    private val clock: Clock,
) {
    val state: S get() = TODO()

    val isOver: Boolean get() = TODO()

    /** Applies [action]; throws if the match is over. */
    fun play(action: A): S = TODO()

    /** Ends the match as abandoned; throws if it is already over. */
    fun abandon(): Unit = TODO()

    /** The record of the finished match; throws while it is still being played. */
    fun record(): MatchRecord = TODO()
}
