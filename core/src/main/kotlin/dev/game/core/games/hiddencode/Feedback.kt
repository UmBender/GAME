package dev.game.core.games.hiddencode

/**
 * What a guess learns: [exact] symbols in the right place and [misplaced]
 * symbols that are in the secret but somewhere else.
 */
data class Feedback(
    val exact: Int,
    val misplaced: Int,
) {
    init {
        require(exact >= 0 && misplaced >= 0) { "feedback counts must not be negative: $exact, $misplaced" }
    }
}

/**
 * The feedback of [guess] against [secret], which must have the same
 * length. Repeated symbols count once per match: `1122` against `1212`
 * gives two exact and two misplaced. Swapping the two codes gives the same.
 */
fun feedback(
    secret: List<Int>,
    guess: List<Int>,
): Feedback {
    require(secret.size == guess.size) { "codes must have the same length: ${secret.size} and ${guess.size}" }
    val exact = secret.indices.count { secret[it] == guess[it] }
    val inGuess = guess.groupingBy { it }.eachCount()
    val shared =
        secret
            .groupingBy { it }
            .eachCount()
            .entries
            .sumOf { (symbol, count) -> minOf(count, inGuess[symbol] ?: 0) }
    return Feedback(exact = exact, misplaced = shared - exact)
}
