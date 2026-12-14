package dev.game.core.games.blindjugs

/** Pure jug transitions and BFS reachability/shortest-path solvers for blind jugs. */
object BlindJugsRules {
    /** Returns the new volumes after filling jug [index] to [capacities]`[index]`. */
    fun fill(
        volumes: List<Int>,
        capacities: List<Int>,
        index: Int,
    ): List<Int> = TODO("T40 step 5")

    /** Returns the new volumes after emptying jug [index] to zero. */
    fun empty(
        volumes: List<Int>,
        index: Int,
    ): List<Int> = TODO("T40 step 5")

    /** Returns the new volumes after pouring from [from] into [to]. */
    fun pour(
        volumes: List<Int>,
        capacities: List<Int>,
        from: Int,
        to: Int,
    ): List<Int> = TODO("T40 step 5")

    /**
     * Runs BFS from all-empty jugs and returns every reachable non-zero volume
     * not already in [capacities], mapped to its minimum operation count.
     */
    fun reachableTargets(capacities: List<Int>): Map<Int, Int> = TODO("T40 step 5")

    /** Returns a shortest sequence of [BlindJugsStep] reaching [target], or `null` if unreachable. */
    fun shortestPath(
        capacities: List<Int>,
        target: Int,
    ): List<BlindJugsStep>? = TODO("T40 step 5")
}
