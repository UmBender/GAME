package dev.game.core.rules

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import org.junit.jupiter.api.Test

class ModuleBoundaryTest {
    @Test
    fun `core build applies no android plugin`() {
        val script = RepoSources.text("core/build.gradle.kts")

        SourceRules.appliedPlugins(script) shouldContain "kotlin(\"jvm\")"
        SourceRules.androidBoundaryViolations(script).shouldBeEmpty()
    }
}
