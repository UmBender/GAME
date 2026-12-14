package dev.game.core.games.cornerqueen

/** The app's deterministic perfect play. */
object CornerQueenStrategy {
    /**
     * From a hot position, returns the reachable cold position choosing in order:
     * left, down, diagonal. From a nonzero cold position, steps 1 square left.
     * Throws when [pos] is `(0, 0)`.
     */
    fun reply(pos: QueenPos): QueenPos = TODO()
}
