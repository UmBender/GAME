package dev.game.core.game

import dev.game.core.games.binary.BinaryBlitzGame
import dev.game.core.games.chimp.ChimpGame
import dev.game.core.games.digitspan.DigitSpanGame
import dev.game.core.games.hiddencode.HiddenCodeGame
import dev.game.core.games.lightsout.LightsOutGame
import dev.game.core.games.nback.NBackGame
import dev.game.core.games.nim.NimGame
import dev.game.core.games.pattern.VisualPatternGame
import dev.game.core.games.sliding.SlidingGame
import dev.game.core.games.sums.SumsGame
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class GameOptionsRegistryTest {
    private val games: List<Game<*, *, *>> =
        listOf(
            HiddenCodeGame(),
            DigitSpanGame(),
            ChimpGame(),
            BinaryBlitzGame(),
            NimGame(),
            LightsOutGame(),
            SlidingGame(),
            SumsGame(),
            VisualPatternGame(),
            NBackGame(),
        )

    private val seeds = listOf(0L, 1L, 42L, -7L, 123_456_789L)

    private fun levelOptions(
        info: GameInfo,
        level: Int,
    ): Map<String, Int> = info.options.associate { it.id to it.fromLevel(level) }

    @Test
    fun `every game declares the options of the first wave table`() {
        val declared = games.associate { game -> game.info.id to game.info.options.associate { it.id to it.exposed } }
        declared shouldBe
            mapOf(
                "hidden-code" to emptyMap(),
                "digit-span" to emptyMap(),
                "chimp-test" to emptyMap(),
                "binary-blitz" to mapOf("minutes" to true),
                "nim" to mapOf("piles" to false),
                "lights-out" to mapOf("side" to true),
                "sliding" to mapOf("side" to false),
                "sums" to mapOf("side" to false),
                "visual-pattern" to mapOf("side" to false),
                "dual-n-back" to mapOf("steps" to false),
            )
    }

    @Test
    fun `every option gives an allowed value for every level of every game`() {
        for (game in games) {
            for (option in game.info.options) {
                for (level in 1..game.info.maxLevel) {
                    (option.fromLevel(level) in option.values) shouldBe true
                }
            }
        }
    }

    @Test
    fun `same level seed and options give the same params for every game`() {
        for (game in games) {
            for (level in 1..game.info.maxLevel) {
                for (seed in seeds) {
                    val options = resolveOptions(game.info, level, emptyMap())
                    game.generate(level, seed, options) shouldBe game.generate(level, seed, options)
                }
            }
        }
    }

    @Test
    fun `hidden options reproduce the level table for every game`() {
        for (game in games) {
            for (level in 1..game.info.maxLevel) {
                for (seed in seeds) {
                    game.generate(level, seed, levelOptions(game.info, level)) shouldBe game.generate(level, seed)
                }
            }
        }
    }
}
