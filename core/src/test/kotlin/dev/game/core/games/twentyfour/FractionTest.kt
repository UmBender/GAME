package dev.game.core.games.twentyfour

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class FractionTest {
    @Test
    fun `fractions stay reduced through every operation`() {
        val half = Fraction.of(2, 4)
        val third = Fraction.of(-3, -9)

        half shouldBe Fraction(1, 2)
        third shouldBe Fraction(1, 3)
        Fraction.of(3, -6) shouldBe Fraction(-1, 2)
        Fraction.of(0, 5) shouldBe Fraction(0, 1)
        half + half shouldBe Fraction(1, 1)
        half - third shouldBe Fraction(1, 6)
        third - half shouldBe Fraction(-1, 6)
        Fraction.of(3, 4) * Fraction.of(2, 3) shouldBe half
        half.dividedBy(Fraction.of(-3, 4)) shouldBe Fraction(-2, 3)
        Fraction.of(8, 3).toString() shouldBe "8/3"
        Fraction.of(12, 2).toString() shouldBe "6"
        Fraction.of(6).isInteger shouldBe true
        half.isInteger shouldBe false
        shouldThrow<IllegalArgumentException> { Fraction(2, 4) }
        shouldThrow<IllegalArgumentException> { Fraction(1, -2) }
    }

    @Test
    fun `dividing by zero is refused`() {
        Fraction.of(5).dividedBy(Fraction.of(0)).shouldBeNull()
        combine(listOf(Fraction.of(5), Fraction.of(0)), Combination(0, Operator.DIVIDE, 1)).shouldBeNull()
        shouldThrow<IllegalArgumentException> { Fraction.of(1, 0) }
    }
}
