package dev.game.core

import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class RngPropTest {
    private fun Rng.take(n: Int): List<Long> = List(n) { nextLong() }

    @Test
    fun `same seed yields same sequence for any seed`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long()) { seed ->
                Rng(seed).take(8) shouldBe Rng(seed).take(8)
            }
        }
    }

    @Test
    fun `nextInt stays within inclusive bounds for any range`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), Arb.int(), Arb.int()) { seed, x, y ->
                val low = minOf(x, y)
                val high = maxOf(x, y)
                val rng = Rng(seed)

                repeat(8) {
                    val value = rng.nextInt(low, high)
                    value shouldBeGreaterThanOrEqual low
                    value shouldBeLessThanOrEqual high
                }
            }
        }
    }

    @Test
    fun `split is deterministic and independent of the parent`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long()) { seed ->
                val parentA = Rng(seed)
                val parentB = Rng(seed)

                val childA = parentA.split()
                val childB = parentB.split()

                val childValues = childA.take(8)
                val parentValues = parentA.take(8)
                childValues shouldBe childB.take(8)
                parentValues shouldBe parentB.take(8)
                childValues shouldNotBe parentValues
            }
        }
    }
}
