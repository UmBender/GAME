package dev.game.core.game

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class OptionResolutionTest {
    private val info =
        GameInfo(
            "g",
            "Jogo",
            Category.LOGIC,
            maxLevel = 3,
            options =
                listOf(
                    GameOption("side", "Lado", listOf(3, 4, 5), exposed = true, fromLevel = { it + 2 }),
                    GameOption("piles", "Pilhas", listOf(3, 4, 5), fromLevel = { it + 2 }),
                ),
        )

    @Test
    fun `hidden option follows the level even when chosen`() {
        resolveOptions(info, level = 2, chosen = mapOf("piles" to 5))["piles"] shouldBe 4
    }

    @Test
    fun `exposed option uses an allowed choice`() {
        resolveOptions(info, level = 1, chosen = mapOf("side" to 5)) shouldBe mapOf("side" to 5, "piles" to 3)
    }

    @Test
    fun `exposed option without a valid choice follows the level`() {
        resolveOptions(info, level = 3, chosen = emptyMap())["side"] shouldBe 5
        resolveOptions(info, level = 2, chosen = mapOf("side" to 9))["side"] shouldBe 4
    }

    @Test
    fun `unknown chosen ids are ignored`() {
        resolveOptions(info, level = 1, chosen = mapOf("other" to 1)) shouldBe mapOf("side" to 3, "piles" to 3)
    }
}
