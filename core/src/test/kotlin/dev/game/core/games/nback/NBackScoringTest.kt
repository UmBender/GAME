package dev.game.core.games.nback

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NBackScoringTest {
    /** With n = 1 the targets are the steps 1, 3 and 5. */
    private val values = listOf(4, 4, 7, 7, 2, 2, 9)

    private fun score(vararg presses: Int) = scoreChannel(values, n = 1, presses = presses.toList())

    @Test
    fun `all right is 100 percent`() {
        val score = score(1, 3, 5)

        score shouldBe ChannelScore(hits = 3, falseAlarms = 0, misses = 0)
        score.accuracy shouldBe 100
    }

    @Test
    fun `only misses is 0 percent`() {
        val score = score()

        score shouldBe ChannelScore(hits = 0, falseAlarms = 0, misses = 3)
        score.accuracy shouldBe 0
    }

    @Test
    fun `only false alarms is 0 percent`() {
        val score = score(2, 4)

        score shouldBe ChannelScore(hits = 0, falseAlarms = 2, misses = 3)
        score.accuracy shouldBe 0
    }

    @Test
    fun `accuracy is hits over hits false alarms and misses rounded down`() {
        val score = score(1, 3, 4)

        score shouldBe ChannelScore(hits = 2, falseAlarms = 1, misses = 1)
        score.accuracy shouldBe 50
        score(1, 3).accuracy shouldBe 66
    }

    @Test
    fun `double tap on the same step counts once`() {
        score(1, 1, 2, 2) shouldBe ChannelScore(hits = 1, falseAlarms = 1, misses = 2)
    }

    @Test
    fun `tap on one of the first n steps is a false alarm`() {
        score(0) shouldBe ChannelScore(hits = 0, falseAlarms = 1, misses = 3)
    }

    @Test
    fun `targets are n steps back and not the previous step`() {
        val score = scoreChannel(listOf(1, 2, 1, 1), n = 2, presses = listOf(2))

        score shouldBe ChannelScore(hits = 1, falseAlarms = 0, misses = 0)
    }

    @Test
    fun `nothing to find and nothing tapped is 100 percent`() {
        scoreChannel(listOf(1, 2, 3), n = 1, presses = emptyList()).accuracy shouldBe 100
    }
}
