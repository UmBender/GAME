package dev.game.core

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Test

class RngTest {
    private fun Rng.take(n: Int): List<Long> = List(n) { nextLong() }

    @Test
    fun `rng with same seed yields same sequence`() {
        val first = Rng(42L).take(32)
        val second = Rng(42L).take(32)

        first shouldBe second
    }

    @Test
    fun `rng with different seeds yields different sequences`() {
        val first = Rng(1L).take(8)
        val second = Rng(2L).take(8)

        first shouldNotBe second
    }

    @Test
    fun `rng with a known seed yields the pinned SplitMix64 values`() {
        // Reference values of SplitMix64 for seed 0; pinning them keeps
        // recorded seeds reproducible across versions.
        val values = Rng(0L).take(3)

        values shouldBe
            listOf(
                -2152535657050944081L,
                7960286522194355700L,
                487617019471545679L,
            )
    }

    @Test
    fun `nextInt with equal bounds returns that bound`() {
        val rng = Rng(7L)

        val values = List(10) { rng.nextInt(5, 5) }

        values shouldBe List(10) { 5 }
    }

    @Test
    fun `nextInt with inverted bounds throws`() {
        val rng = Rng(7L)

        shouldThrow<IllegalArgumentException> { rng.nextInt(3, 2) }
    }

    @Test
    fun `nextInt over a small range hits every value`() {
        val rng = Rng(99L)

        val seen = List(200) { rng.nextInt(1, 6) }.toSet()

        seen shouldContainExactlyInAnyOrder (1..6).toList()
    }

    @Test
    fun `nextInt over the full int range stays within bounds`() {
        val rng = Rng(3L)

        repeat(100) {
            val value = rng.nextInt(Int.MIN_VALUE, Int.MAX_VALUE)
            (value in Int.MIN_VALUE..Int.MAX_VALUE) shouldBe true
        }
    }

    @Test
    fun `split child differs from parent continuation`() {
        val parent = Rng(42L)

        val child = parent.split()

        child.take(16) shouldNotBe parent.take(16)
    }
}
