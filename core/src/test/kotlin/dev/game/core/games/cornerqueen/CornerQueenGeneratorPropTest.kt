package dev.game.core.games.cornerqueen

import dev.game.core.PropConfig
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class CornerQueenGeneratorPropTest {
    private val game = CornerQueenGame()
    private val levelArb = Arb.int(1, game.info.maxLevel)

    @Test
    fun `start is hot and fits the board for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), levelArb, Arb.long()) { level, seed ->
                val params = game.generate(level, seed)

                params.side shouldBe EXPECTED_SIDES[level - 1]
                params.start.x shouldBeInRange (0 until params.side)
                params.start.y shouldBeInRange (0 until params.side)
                (params.start.x + params.start.y) shouldBeGreaterThanOrEqual (params.side / 2)
                CornerQueenTheory.isCold(params.start) shouldBe false
            }
        }
    }

    @Test
    fun `same seed yields same start for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), levelArb, Arb.long()) { level, seed ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    private companion object {
        val EXPECTED_SIDES = listOf(8, 12, 16, 20, 25)
    }
}
