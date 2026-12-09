package dev.game.core.rules

/** A source file, by its path relative to the repository root. */
data class SourceFile(
    val path: String,
    val text: String,
)

/** A rule broken at a 1-based [line] of [path]. */
data class Violation(
    val path: String,
    val line: Int,
    val match: String,
)

/** Text rules behind PurityTest, FocusedTest and ModuleBoundaryTest. */
object SourceRules {
    /** System randomness or time outside the files named in [allowedFileNames]. */
    fun purityViolations(
        sources: List<SourceFile>,
        allowedFileNames: Set<String>,
    ): List<Violation> = TODO()

    /** Disabled or focused tests (JUnit and Kotest). */
    fun focusViolations(sources: List<SourceFile>): List<Violation> = TODO()

    /** Entries of the `plugins { }` block of a Gradle Kotlin script. */
    fun appliedPlugins(script: String): List<String> = TODO()

    /** Lines of a Gradle Kotlin script that bring in an Android plugin or dependency. */
    fun androidBoundaryViolations(script: String): List<Violation> = TODO()
}
