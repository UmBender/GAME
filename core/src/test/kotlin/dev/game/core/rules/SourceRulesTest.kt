package dev.game.core.rules

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/*
 * Samples are written with "\n" escapes so that no annotation or call in
 * them starts a line of this file: FocusedTest scans this file too.
 */
class SourceRulesTest {
    private fun file(
        name: String,
        text: String,
    ) = SourceFile("core/src/main/kotlin/$name", text)

    @Test
    fun `purity rule flags system randomness and time`() {
        val samples =
            listOf(
                "val r = Random(1)",
                "val r = kotlin.random.Random.nextInt()",
                "val r = java.util.Random()",
                "val r = ThreadLocalRandom.current()",
                "val r = SecureRandom()",
                "val x = Math.random()",
                "val t = System.currentTimeMillis()",
                "val t = System.nanoTime()",
                "val t = Instant.now()",
                "val t = LocalDateTime.now()",
                "val t = SystemClock.elapsedRealtime()",
                "val t = Date()",
                "val x = listOf(1, 2).random()",
                "val x = listOf(1, 2).shuffled()",
            )

        val flaggedLines =
            samples.map { line ->
                SourceRules.purityViolations(listOf(file("Game.kt", "package x\n$line\n")), emptySet()).map { it.line }
            }

        flaggedLines shouldBe samples.map { listOf(2) }
    }

    @Test
    fun `purity rule ignores allowed files and comments`() {
        val allowed = file("Rng.kt", "val t = System.nanoTime()\n")
        val commented = file("Game.kt", "// System.nanoTime() is forbidden\n/* Random() */\nval s = \"Random()\"\n")
        val clean = file("Board.kt", "val rng = Rng(seed)\nval n = rng.nextInt(1, 6)\nval rows = list.shuffled(rng)\n")

        val violations = SourceRules.purityViolations(listOf(allowed, commented, clean), setOf("Rng.kt"))

        violations.shouldBeEmpty()
    }

    @Test
    fun `focus rule flags disabled and focused tests`() {
        val samples =
            listOf(
                "@Disabled\nfun `a`() {}",
                "@Disabled(\"later\")\nfun `a`() {}",
                "@Ignore\nfun a() {}",
                "@org.junit.Ignore\nfun a() {}",
                "@org.junit.jupiter.api.Disabled\nfun a() {}",
                "test(\"f:only this\") {}",
                "context(\"f:only this\") {}",
                "xtest(\"skipped\") {}",
                "xcontext(\"skipped\") {}",
                "test(\"a\").config(enabled = false) {}",
                "@EnabledIf(\"never\")\nfun a() {}",
            )

        val flagged =
            samples.map { text ->
                SourceRules.focusViolations(listOf(SourceFile("core/src/test/kotlin/ATest.kt", text))).size
            }

        flagged shouldBe samples.map { 1 }
    }

    @Test
    fun `focus rule accepts plain tests`() {
        val text =
            "class ATest {\n    @Test\n    fun `checker accepts digits`() {}\n" +
                "    val note = \"@Disabled in a string\"\n    // @Ignore in a comment\n}\n"

        val violations = SourceRules.focusViolations(listOf(SourceFile("core/src/test/kotlin/ATest.kt", text)))

        violations.shouldBeEmpty()
    }

    @Test
    fun `boundary rule flags android plugins and dependencies`() {
        val pure = "plugins {\n    kotlin(\"jvm\")\n    alias(libs.plugins.kover)\n}\n// no android here\n"
        val androidPlugin = "plugins {\n    id(\"com.android.library\")\n}\n"
        val androidAlias = "plugins {\n    kotlin(\"jvm\")\n    alias(libs.plugins.android.application)\n}\n"
        val androidDependency =
            "plugins {\n    kotlin(\"jvm\")\n}\n" +
                "dependencies {\n    implementation(\"androidx.core:core:1.0\")\n}\n"

        SourceRules.appliedPlugins(pure) shouldContainExactly listOf("kotlin(\"jvm\")", "alias(libs.plugins.kover)")
        SourceRules.androidBoundaryViolations(pure).shouldBeEmpty()
        SourceRules.androidBoundaryViolations(androidPlugin).map { it.line } shouldBe listOf(2)
        SourceRules.androidBoundaryViolations(androidAlias).map { it.line } shouldBe listOf(3)
        SourceRules.androidBoundaryViolations(androidDependency).map { it.line } shouldBe listOf(5)
    }
}
