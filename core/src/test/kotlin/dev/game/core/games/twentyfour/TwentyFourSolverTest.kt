package dev.game.core.games.twentyfour

import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class TwentyFourSolverTest {
    private data class Case(
        val numbers: List<Int>,
        val solvable: Boolean,
        val solvableInIntegers: Boolean,
    )

    @Test
    fun `solver finds or rules out a solution`() {
        val cases =
            listOf(
                Case(listOf(1, 1, 1, 1), solvable = false, solvableInIntegers = false),
                Case(listOf(3, 3, 8, 8), solvable = true, solvableInIntegers = false),
                Case(listOf(4, 6, 1, 1), solvable = true, solvableInIntegers = true),
                Case(listOf(12, 12, 1, 1), solvable = true, solvableInIntegers = true),
            )
        for (case in cases) {
            val any = TwentyFourSolver.solve(case.numbers)
            val integer = TwentyFourSolver.solve(case.numbers, integersOnly = true)

            (any != null) shouldBe case.solvable
            (integer != null) shouldBe case.solvableInIntegers
            listOfNotNull(any, integer).forEach { replay(case.numbers, it) shouldBe listOf(Fraction.of(24)) }
        }
    }

    @Test
    fun `solver uses only the operators it is given`() {
        val operators = setOf(Operator.ADD, Operator.SUBTRACT, Operator.MULTIPLY)

        val steps = TwentyFourSolver.solve(listOf(4, 6, 1, 1), operators).shouldNotBeNull()

        steps.all { it.operator in operators } shouldBe true
        TwentyFourSolver.solve(listOf(3, 3, 8, 8), operators) shouldBe null
    }

    @Test
    fun `expression brackets every inner operation`() {
        // 8 3 8 3: 8/3, then 3 - 8/3, then 8 / (1/3). The result takes the first card's place.
        val steps =
            listOf(
                Combination(0, Operator.DIVIDE, 1),
                Combination(2, Operator.SUBTRACT, 0),
                Combination(0, Operator.DIVIDE, 1),
            )

        TwentyFourSolver.expression(listOf(8, 3, 8, 3), steps) shouldBe "8 ÷ (3 − (8 ÷ 3))"
    }
}
