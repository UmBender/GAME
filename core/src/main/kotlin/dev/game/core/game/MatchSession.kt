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
    private val startedAt: Long = clock.nowMillis()
    private var endedAt: Long = startedAt
    private var result: MatchResult? = null

    var state: S = params.initialState
        private set

    val isOver: Boolean get() = result != null

    /** Applies [action]; throws if the match is over. */
    fun play(action: A): S {
        check(!isOver) { "the match is over" }
        state = game.apply(state, action)
        when (game.outcome(state)) {
            Outcome.Playing -> Unit
            Outcome.Won -> end(MatchResult.Won)
            Outcome.Lost -> end(MatchResult.Lost)
        }
        return state
    }

    /** Ends the match as abandoned; throws if it is already over. */
    fun abandon() {
        check(!isOver) { "the match is over" }
        end(MatchResult.Abandoned)
    }

    /** The record of the finished match; throws while it is still being played. */
    fun record(): MatchRecord {
        val result = checkNotNull(result) { "the match is still being played" }
        return MatchRecord(
            gameId = game.info.id,
            level = params.level,
            seed = params.seed,
            durationMillis = endedAt - startedAt,
            result = result,
            metrics = game.metrics(state),
        )
    }

    private fun end(result: MatchResult) {
        endedAt = clock.nowMillis()
        this.result = result
    }
}
