package dev.game.core.rules

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import org.junit.jupiter.api.Test

class PurityTest {
    @Test
    fun `core sources use only Rng and Clock`() {
        val sources = RepoSources.kotlinFiles("core/src/main")
        sources.shouldNotBeEmpty()

        val violations = SourceRules.purityViolations(sources, allowedFileNames = setOf("Rng.kt", "Clock.kt"))

        violations.shouldBeEmpty()
    }

    @Test
    fun `app sources create the system clock in one place`() {
        val sources = RepoSources.kotlinFiles("app/src/main")
        sources.shouldNotBeEmpty()

        val violations = SourceRules.purityViolations(sources, allowedFileNames = setOf("RealClock.kt"))

        violations.shouldBeEmpty()
    }
}
