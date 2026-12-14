package dev.game.core.games.cornerqueen

/** Movement rules of Corner Queen: left, down, or diagonal down-left toward `(0, 0)`. */
object CornerQueenRules {
    /** Whether moving from [from] to [to] goes 1+ steps left, down, or diagonal down-left. */
    fun isValidMove(
        from: QueenPos,
        to: QueenPos,
    ): Boolean = TODO()

    /** All positions reachable in one valid move from [from]. */
    fun reachableMoves(from: QueenPos): List<QueenPos> = TODO()
}
