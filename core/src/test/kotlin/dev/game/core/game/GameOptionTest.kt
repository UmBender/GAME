package dev.game.core.game

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class GameOptionTest {
    private fun side(
        values: List<Int> = listOf(3, 4, 5),
        texts: Map<Int, String> = emptyMap(),
    ) = GameOption(id = "side", label = "Lado", values = values, valueTexts = texts, fromLevel = { 3 })

    @Test
    fun `value text must belong to an allowed value`() {
        shouldThrow<IllegalArgumentException> { side(texts = mapOf(9 to "9 × 9")) }
        val option = side(texts = mapOf(4 to "4 × 4"))
        option.textOf(4) shouldBe "4 × 4"
        option.textOf(5) shouldBe "5"
    }

    @Test
    fun `option rejects empty or repeated values`() {
        shouldThrow<IllegalArgumentException> { side(values = emptyList()) }
        shouldThrow<IllegalArgumentException> { side(values = listOf(3, 4, 3)) }
        shouldThrow<IllegalArgumentException> {
            GameOption(id = " ", label = "Lado", values = listOf(3), fromLevel = { 3 })
        }
        shouldThrow<IllegalArgumentException> {
            GameOption(id = "side", label = "", values = listOf(3), fromLevel = { 3 })
        }
    }

    @Test
    fun `game rejects two options with the same id`() {
        shouldThrow<IllegalArgumentException> {
            GameInfo("g", "Jogo", Category.LOGIC, maxLevel = 2, options = listOf(side(), side()))
        }
    }

    @Test
    fun `game rejects an option whose level value is not allowed`() {
        val bad = GameOption(id = "side", label = "Lado", values = listOf(3, 4), fromLevel = { it + 2 })
        shouldThrow<IllegalArgumentException> {
            GameInfo("g", "Jogo", Category.LOGIC, maxLevel = 3, options = listOf(bad))
        }
    }
}
