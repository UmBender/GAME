package dev.game.core.games.blindjugs

/** Pure jug transitions and BFS reachability/shortest-path solvers for blind jugs. */
object BlindJugsRules {
    /** Returns the new volumes after filling jug [index] to [capacities]`[index]`. */
    fun fill(
        volumes: List<Int>,
        capacities: List<Int>,
        index: Int,
    ): List<Int> {
        require(volumes.size == capacities.size && index in capacities.indices) {
            "jug index out of bounds: $index"
        }
        return volumes.toMutableList().apply { this[index] = capacities[index] }
    }

    /** Returns the new volumes after emptying jug [index] to zero. */
    fun empty(
        volumes: List<Int>,
        index: Int,
    ): List<Int> {
        require(index in volumes.indices) { "jug index out of bounds: $index" }
        return volumes.toMutableList().apply { this[index] = 0 }
    }

    /** Returns the new volumes after pouring from [from] into [to]. */
    fun pour(
        volumes: List<Int>,
        capacities: List<Int>,
        from: Int,
        to: Int,
    ): List<Int> {
        require(volumes.size == capacities.size && from in capacities.indices && to in capacities.indices) {
            "jug index out of bounds: $from -> $to"
        }
        if (from == to) return volumes
        val amount = minOf(volumes[from], capacities[to] - volumes[to])
        return volumes.toMutableList().apply {
            this[from] -= amount
            this[to] += amount
        }
    }

    /**
     * Runs BFS from all-empty jugs and returns every reachable non-zero volume
     * not already in [capacities], mapped to its minimum operation count.
     */
    fun reachableTargets(capacities: List<Int>): Map<Int, Int> = bfs(capacities, stopAtTarget = null).minDistances

    /** Returns a shortest sequence of [BlindJugsStep] reaching [target], or `null` if unreachable. */
    fun shortestPath(
        capacities: List<Int>,
        target: Int,
    ): List<BlindJugsStep>? = bfs(capacities, stopAtTarget = target).targetPath

    private data class BfsResult(
        val minDistances: Map<Int, Int>,
        val targetPath: List<BlindJugsStep>?,
    )

    private fun bfs(
        capacities: List<Int>,
        stopAtTarget: Int?,
    ): BfsResult {
        val initial = List(capacities.size) { 0 }
        val visited = hashSetOf(initial)
        val queue = ArrayDeque<List<Int>>().apply { addLast(initial) }
        val depth = hashMapOf(initial to 0)
        val parent = HashMap<List<Int>, Pair<List<Int>, BlindJugsStep>>()
        val minDistances = HashMap<Int, Int>()
        val steps = stepsFor(capacities.size)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val currentDist = depth.getValue(current)
            if (stopAtTarget != null && stopAtTarget in current) {
                return BfsResult(minDistances, reconstructPath(current, parent))
            }
            for (step in steps) {
                val next = applyStep(current, capacities, step)
                if (!visited.add(next)) continue
                val nextDist = currentDist + 1
                depth[next] = nextDist
                parent[next] = current to step
                recordVolumes(next, capacities, nextDist, minDistances)
                queue.addLast(next)
            }
        }
        return BfsResult(minDistances, null)
    }

    private fun recordVolumes(
        volumes: List<Int>,
        capacities: List<Int>,
        distance: Int,
        minDistances: MutableMap<Int, Int>,
    ) {
        for (volume in volumes) {
            if (volume > 0 && volume !in capacities) {
                minDistances.putIfAbsent(volume, distance)
            }
        }
    }

    private fun stepsFor(jugCount: Int): List<BlindJugsStep> =
        buildList {
            for (i in 0 until jugCount) {
                add(BlindJugsStep.Fill(i))
                add(BlindJugsStep.Empty(i))
                for (j in 0 until jugCount) {
                    if (j != i) add(BlindJugsStep.Pour(i, j))
                }
            }
        }

    private fun applyStep(
        volumes: List<Int>,
        capacities: List<Int>,
        step: BlindJugsStep,
    ): List<Int> =
        when (step) {
            is BlindJugsStep.Fill -> fill(volumes, capacities, step.index)
            is BlindJugsStep.Empty -> empty(volumes, step.index)
            is BlindJugsStep.Pour -> pour(volumes, capacities, step.from, step.to)
        }

    private fun reconstructPath(
        endState: List<Int>,
        parent: Map<List<Int>, Pair<List<Int>, BlindJugsStep>>,
    ): List<BlindJugsStep> {
        val reversed = ArrayList<BlindJugsStep>()
        var cursor = endState
        while (cursor in parent) {
            val (prev, step) = parent.getValue(cursor)
            reversed.add(step)
            cursor = prev
        }
        return reversed.asReversed()
    }
}
