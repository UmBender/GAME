package dev.game.core

import io.kotest.common.ExperimentalKotest
import io.kotest.property.PropTestConfig

/**
 * Property-test settings shared by every `*PropTest` (ADR-T01-1).
 *
 * `./gradlew check` runs a fixed seed and [CHECK_ITERATIONS]. `-Pfuzz` runs
 * [FUZZ_ITERATIONS] with a fresh seed, printed so a failure can be
 * reproduced with `-PpropSeed=<seed>`.
 */
object PropConfig {
    const val CHECK_SEED = 20261208L
    const val CHECK_ITERATIONS = 1_000
    const val FUZZ_ITERATIONS = 100_000

    private val fuzz: Boolean = System.getProperty("game.fuzz").toBoolean()

    val seed: Long by lazy {
        val seed =
            System.getProperty("game.propSeed")?.toLong()
                ?: if (fuzz) java.util.Random().nextLong() else CHECK_SEED
        if (fuzz) println("property seed: $seed (reproduce with -PpropSeed=$seed)")
        seed
    }

    val iterations: Int = if (fuzz) FUZZ_ITERATIONS else CHECK_ITERATIONS

    @OptIn(ExperimentalKotest::class)
    fun config(): PropTestConfig = PropTestConfig(seed = seed, iterations = iterations)
}
