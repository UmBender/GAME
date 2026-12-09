package dev.game.core.progress

import dev.game.core.PropConfig
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class LevelLadderPropTest {
    /** A max level and a valid progress for it. */
    private val maxAndProgress =
        Arb.int(1, 30).flatMap { max ->
            Arb.bind(Arb.int(1, max), Arb.int(0, max), Arb.int(0, 1)) { level, extra, streak ->
                max to GameProgress(level = level, best = minOf(max, level + extra), lossStreak = streak)
            }
        }

    private val results = Arb.list(Arb.enum<MatchResult>(), 0..60)

    private fun record(
        level: Int,
        result: MatchResult,
    ) = MatchRecord("fake", level, seed = 0L, durationMillis = 0L, result = result, metrics = emptyMap())

    private fun play(
        max: Int,
        start: GameProgress,
        sequence: List<MatchResult>,
        check: (GameProgress) -> Unit,
    ) {
        var progress = start
        for (result in sequence) {
            progress = LevelLadder.next(progress, record(progress.level, result), max)
            check(progress)
        }
    }

    @Test
    fun `level stays within one and max for any results`() {
        runBlocking {
            checkAll(PropConfig.config(), maxAndProgress, results) { (max, start), sequence ->
                play(max, start, sequence) { it.level shouldBeInRange 1..max }
            }
        }
    }

    @Test
    fun `best never drops below the level for any results`() {
        runBlocking {
            checkAll(PropConfig.config(), maxAndProgress, results) { (max, start), sequence ->
                var best = start.best
                play(max, start, sequence) {
                    it.best shouldBeGreaterThanOrEqual it.level
                    it.best shouldBeGreaterThanOrEqual best
                    best = it.best
                }
            }
        }
    }

    @Test
    fun `abandon never changes progress`() {
        runBlocking {
            checkAll(PropConfig.config(), maxAndProgress) { (max, progress) ->
                LevelLadder.next(progress, record(progress.level, MatchResult.Abandoned), max) shouldBe progress
            }
        }
    }
}
