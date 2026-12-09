package dev.game.core.game

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test

class GameRegistryTest {
    private val pairs = FakeGame(GameInfo("pairs", "Pares", Category.MEMORY, maxLevel = 4))
    private val sums = FakeGame(GameInfo("sums", "Somas", Category.LOGIC, maxLevel = 9))
    private val span = FakeGame(GameInfo("span", "Span", Category.MEMORY, maxLevel = 12))

    @Test
    fun `registry lists games in the given order`() {
        val registry = GameRegistry(listOf(sums, pairs, span))

        registry.games.map { it.info } shouldBe listOf(sums.info, pairs.info, span.info)
    }

    @Test
    fun `registry groups games by category memory first`() {
        val registry = GameRegistry(listOf(sums, pairs, span))

        val groups = registry.byCategory()

        groups.keys.toList() shouldBe listOf(Category.MEMORY, Category.LOGIC)
        groups[Category.MEMORY] shouldBe listOf(pairs.info, span.info)
        groups[Category.LOGIC] shouldBe listOf(sums.info)
    }

    @Test
    fun `registry leaves out categories without games`() {
        val registry = GameRegistry(listOf(sums))

        registry.byCategory().keys.toList() shouldBe listOf(Category.LOGIC)
    }

    @Test
    fun `registry rejects duplicate ids`() {
        val copy = FakeGame(GameInfo("sums", "Outra", Category.MEMORY, maxLevel = 2))

        val error = shouldThrow<IllegalArgumentException> { GameRegistry(listOf(sums, pairs, copy)) }

        error.message shouldContain "sums"
    }

    @Test
    fun `registry finds a game by id`() {
        val registry = GameRegistry(listOf(sums, pairs))

        registry["pairs"] shouldBe pairs
    }

    @Test
    fun `registry returns null for an unknown id`() {
        val registry = GameRegistry(listOf(sums, pairs))

        registry["nope"].shouldBeNull()
    }

    @Test
    fun `game info rejects blank id or name`() {
        shouldThrow<IllegalArgumentException> { GameInfo(" ", "Nome", Category.LOGIC, maxLevel = 1) }
        shouldThrow<IllegalArgumentException> { GameInfo("id", "", Category.LOGIC, maxLevel = 1) }
    }

    @Test
    fun `game info rejects max level below one`() {
        shouldThrow<IllegalArgumentException> { GameInfo("id", "Nome", Category.LOGIC, maxLevel = 0) }
    }
}
