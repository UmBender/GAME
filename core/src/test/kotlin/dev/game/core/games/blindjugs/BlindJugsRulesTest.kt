package dev.game.core.games.blindjugs

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BlindJugsRulesTest {
    @Test
    fun `fill empty and pour update volumes accurately`() {
        val capacities = listOf(5, 3, 8)

        data class Case(
            val name: String,
            val start: List<Int>,
            val op: (List<Int>) -> List<Int>,
            val expected: List<Int>,
        )

        val cases =
            listOf(
                Case(
                    "fill empty jug",
                    listOf(0, 0, 0),
                    { v -> BlindJugsRules.fill(v, capacities, 0) },
                    listOf(5, 0, 0),
                ),
                Case(
                    "fill already full jug",
                    listOf(5, 2, 0),
                    { v -> BlindJugsRules.fill(v, capacities, 0) },
                    listOf(5, 2, 0),
                ),
                Case("empty filled jug", listOf(5, 2, 0), { v -> BlindJugsRules.empty(v, 0) }, listOf(0, 2, 0)),
                Case("empty already empty jug", listOf(0, 2, 0), { v -> BlindJugsRules.empty(v, 0) }, listOf(0, 2, 0)),
                Case(
                    "pour partial overflow into target",
                    listOf(5, 0, 0),
                    { v -> BlindJugsRules.pour(v, capacities, 0, 1) },
                    listOf(2, 3, 0),
                ),
                Case(
                    "pour total drain into larger jug",
                    listOf(0, 3, 4),
                    { v -> BlindJugsRules.pour(v, capacities, 1, 2) },
                    listOf(0, 0, 7),
                ),
                Case(
                    "pour from empty jug",
                    listOf(0, 2, 0),
                    { v -> BlindJugsRules.pour(v, capacities, 0, 1) },
                    listOf(0, 2, 0),
                ),
                Case(
                    "pour into already full jug",
                    listOf(4, 3, 0),
                    { v -> BlindJugsRules.pour(v, capacities, 0, 1) },
                    listOf(4, 3, 0),
                ),
                Case(
                    "pour jug into itself",
                    listOf(4, 2, 0),
                    { v -> BlindJugsRules.pour(v, capacities, 0, 0) },
                    listOf(4, 2, 0),
                ),
            )

        cases.forEach { case ->
            case.op(case.start) shouldBe case.expected
        }
    }

    @Test
    fun `shortest path finds minimal steps and returns null when unreachable`() {
        BlindJugsRules.shortestPath(listOf(5, 3), target = 4) shouldBe
            listOf(
                BlindJugsStep.Fill(0),
                BlindJugsStep.Pour(0, 1),
                BlindJugsStep.Empty(1),
                BlindJugsStep.Pour(0, 1),
                BlindJugsStep.Fill(0),
                BlindJugsStep.Pour(0, 1),
            )
        BlindJugsRules.shortestPath(listOf(4, 6), target = 3).shouldBeNull()
    }

    @Test
    fun `rule helpers reject out of bounds jug indices`() {
        val capacities = listOf(5, 3)
        val volumes = listOf(0, 0)

        shouldThrow<IllegalArgumentException> { BlindJugsRules.fill(volumes, capacities, -1) }
        shouldThrow<IllegalArgumentException> { BlindJugsRules.empty(volumes, 2) }
        shouldThrow<IllegalArgumentException> { BlindJugsRules.pour(volumes, capacities, 0, 2) }
    }
}
