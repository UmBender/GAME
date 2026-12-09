package dev.game.core.games.nim

/** The rules of nim: who empties the last pile wins. */
object NimRules {
    /** Whether [move] takes 1 to all sticks of a non-empty pile of [piles]. */
    fun isValid(
        piles: List<Int>,
        move: NimMove,
    ): Boolean = move.pile in piles.indices && move.count in 1..piles[move.pile]

    /** [piles] after [move]; throws if the move is not valid. */
    fun after(
        piles: List<Int>,
        move: NimMove,
    ): List<Int> {
        require(isValid(piles, move)) { "invalid move $move on $piles" }
        return piles.mapIndexed { index, sticks -> if (index == move.pile) sticks - move.count else sticks }
    }

    /** The xor of all piles: zero means the player to move loses against perfect play. */
    fun nimSum(piles: List<Int>): Int = piles.fold(0) { sum, sticks -> sum xor sticks }
}
