package dev.game.core.games.bridges

import dev.game.core.Rng
import dev.game.core.grid.Cell
import kotlin.math.abs

/** The steps up, down, left and right. */
private val DIRECTIONS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

/**
 * Draws the answer of a board of [side] under [rules]: a tree of islands
 * grown one at a time, then the extra bridges of the level and the doubles.
 * The islands are the ends of its bridges.
 */
internal class BridgesGenerator(
    private val rng: Rng,
    private val rules: BridgesLevel,
    private val side: Int,
) {
    /** A solution with [target] islands, or at least 80 % of them, drawing again below that. */
    fun solution(target: Int): Map<Link, Int> {
        val enough = (target * MIN_NUMERATOR + MIN_DENOMINATOR - 1) / MIN_DENOMINATOR
        var tree: List<Link>
        do {
            tree = grow(target)
        } while (tree.size + 1 < enough)
        return withExtras(tree).associateWith { draw() }
    }

    /** Joins new islands to old ones until there are [target] or the attempts run out. */
    private fun grow(target: Int): List<Link> {
        val islands = mutableListOf(Cell(rng.nextInt(0, side - 1), rng.nextInt(0, side - 1)))
        val links = mutableListOf<Link>()
        var attempts = side * side * ATTEMPTS_PER_CELL
        while (islands.size < target && attempts-- > 0) {
            val from = islands[rng.nextInt(0, islands.lastIndex)]
            val (rowStep, colStep) = DIRECTIONS[rng.nextInt(0, DIRECTIONS.lastIndex)]
            val distance = rng.nextInt(2, side - 1)
            val to = Cell(from.row + rowStep * distance, from.col + colStep * distance)
            val link = Link.of(from, to)
            if (isFree(to, link, islands, links)) {
                islands += to
                links += link
            }
        }
        return links
    }

    /** Whether the new island [to] and its [link] fit: inside, apart from the others and crossing nothing. */
    private fun isFree(
        to: Cell,
        link: Link,
        islands: List<Cell>,
        links: List<Link>,
    ): Boolean =
        to.row in 0 until side &&
            to.col in 0 until side &&
            islands.none { abs(it.row - to.row) + abs(it.col - to.col) <= 1 } &&
            BridgesRules.between(link).none { it in islands } &&
            links.none { to in BridgesRules.between(it) || BridgesRules.crosses(it, link) }

    /** [tree] with the level's share of extra bridges between islands that see each other. */
    private fun withExtras(tree: List<Link>): List<Link> {
        val islands = tree.flatMap { listOf(it.a, it.b) }.distinct()
        val cells = islands.toSet()
        val links = tree.toMutableList()
        var candidates =
            islands
                .flatMapIndexed { index, a -> islands.drop(index + 1).map { b -> Link.of(a, b) } }
                .filter { BridgesRules.canConnect(cells, it.a, it.b) && it !in tree }
        var extras = (tree.size * rules.extraPercent + HALF) / PERCENT
        while (extras-- > 0) {
            candidates = candidates.filter { link -> links.none { BridgesRules.crosses(it, link) } && link !in links }
            if (candidates.isEmpty()) break
            links += candidates[rng.nextInt(0, candidates.lastIndex)]
        }
        return links
    }

    /** One bridge, or one or two when the level has doubles. */
    private fun draw(): Int = if (rules.doubles) rng.nextInt(1, BridgesRules.MAX_PER_PAIR) else 1

    private companion object {
        const val ATTEMPTS_PER_CELL = 20
        const val MIN_NUMERATOR = 4
        const val MIN_DENOMINATOR = 5
        const val HALF = 50
        const val PERCENT = 100
    }
}
