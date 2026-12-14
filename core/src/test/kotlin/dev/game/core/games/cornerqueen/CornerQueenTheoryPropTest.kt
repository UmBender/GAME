package dev.game.core.games.cornerqueen

import dev.game.core.PropConfig
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class CornerQueenTheoryPropTest {
    private val coord = Arb.int(0, MAX_COORD)

    @Test
    fun `no move joins two cold positions for any position`() {
        runBlocking {
            checkAll(PropConfig.config(), coord, coord) { x, y ->
                val pos = QueenPos(x, y)
                if (CornerQueenTheory.isCold(pos)) {
                    CornerQueenRules.reachableMoves(pos).forEach { next ->
                        CornerQueenTheory.isCold(next) shouldBe false
                    }
                }
            }
        }
    }

    @Test
    fun `every hot position reaches a cold one for any position`() {
        runBlocking {
            checkAll(PropConfig.config(), coord, coord) { x, y ->
                val pos = QueenPos(x, y)
                if (!CornerQueenTheory.isCold(pos)) {
                    CornerQueenRules.reachableMoves(pos).any { CornerQueenTheory.isCold(it) } shouldBe true
                }
            }
        }
    }

    private companion object {
        const val MAX_COORD = 29
    }
}
