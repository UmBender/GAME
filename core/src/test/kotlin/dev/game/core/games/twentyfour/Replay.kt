package dev.game.core.games.twentyfour

/** The single card left after playing [steps] on [numbers]. */
internal fun replay(
    numbers: List<Int>,
    steps: List<Combination>,
): List<Fraction> =
    steps.fold(numbers.map { Fraction.of(it.toLong()) }) { cards, step ->
        checkNotNull(combine(cards, step)) { "division by zero in $steps for $numbers" }
    }
