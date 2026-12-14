package dev.game.core.games.cornerqueen

/** Movement rules of Corner Queen: left, down, or diagonal down-left toward `(0, 0)`. */
object CornerQueenRules {
    /** Whether moving from [from] to [to] goes 1+ steps left, down, or diagonal down-left. */
    fun isValidMove(
        from: QueenPos,
        to: QueenPos,
    ): Boolean {
        val dx = from.x - to.x
        val dy = from.y - to.y
        return (dx > 0 && dy == 0) || (dx == 0 && dy > 0) || (dx > 0 && dx == dy)
    }

    /** All positions reachable in one valid move from [from]. */
    fun reachableMoves(from: QueenPos): List<QueenPos> =
        buildList {
            for (step in 1..from.x) add(QueenPos(from.x - step, from.y))
            for (step in 1..from.y) add(QueenPos(from.x, from.y - step))
            for (step in 1..minOf(from.x, from.y)) add(QueenPos(from.x - step, from.y - step))
        }
}
