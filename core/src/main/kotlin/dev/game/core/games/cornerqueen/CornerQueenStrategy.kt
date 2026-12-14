package dev.game.core.games.cornerqueen

/** The app's deterministic perfect play. */
object CornerQueenStrategy {
    /**
     * From a hot position, returns the reachable cold position choosing in order:
     * left, down, diagonal. From a nonzero cold position, steps 1 square left.
     * Throws when [pos] is `(0, 0)`.
     */
    fun reply(pos: QueenPos): QueenPos {
        require(pos != QueenPos(0, 0)) { "cannot reply from the corner (0, 0)" }
        return CornerQueenRules.reachableMoves(pos).firstOrNull { CornerQueenTheory.isCold(it) }
            ?: QueenPos(pos.x - 1, pos.y)
    }
}
