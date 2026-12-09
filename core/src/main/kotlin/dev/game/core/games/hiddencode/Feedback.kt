package dev.game.core.games.hiddencode

/**
 * What a guess learns: [exact] symbols in the right place and [misplaced]
 * symbols that are in the secret but somewhere else.
 */
data class Feedback(
    val exact: Int,
    val misplaced: Int,
)

/**
 * The feedback of [guess] against [secret], which must have the same
 * length. Repeated symbols count once per match: `1122` against `1212`
 * gives two exact and two misplaced. Swapping the two codes gives the same.
 */
fun feedback(
    secret: List<Int>,
    guess: List<Int>,
): Feedback = TODO()
