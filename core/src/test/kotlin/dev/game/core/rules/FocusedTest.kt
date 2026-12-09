package dev.game.core.rules

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import org.junit.jupiter.api.Test

class FocusedTest {
    @Test
    fun `no disabled or focused tests are committed`() {
        val sources = RepoSources.kotlinFiles("core/src/test", "app/src/test", "app/src/androidTest")
        sources.shouldNotBeEmpty()

        val violations = SourceRules.focusViolations(sources)

        violations.shouldBeEmpty()
    }
}
