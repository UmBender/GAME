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
    private val impurePatterns =
        listOf(
            Regex("""\b\w*Random\b"""),
            Regex("""Math\.random"""),
            Regex("""System\.(currentTimeMillis|nanoTime)"""),
            Regex("""\.now\("""),
            Regex("""\bSystemClock\b|\belapsedRealtime\b|\buptimeMillis\b"""),
            Regex("""\bDate\(\)"""),
            Regex("""\.(random|shuffled|shuffle)\(\s*\)"""),
        )

    private val focusPatterns =
        listOf(
            Regex("""@(\w+\.)*(Disabled\w*|Ignore|Enabled(If|On|For)\w*)\b"""),
            Regex("""\bx(test|context|describe|it|should|feature|scenario|given|`when`|then|expect)\s*\("""),
            Regex("""\bf(context|describe|it)\s*\("""),
            Regex("""\benabled\s*=\s*false\b"""),
        )

    // Kotest focus lives inside the test name: test("f:...").
    private val focusedName = Regex("""\(\s*"f:""")

    private val androidReference = Regex("""(?i)android""")

    /** System randomness or time outside the files named in [allowedFileNames]. */
    fun purityViolations(
        sources: List<SourceFile>,
        allowedFileNames: Set<String>,
    ): List<Violation> =
        sources
            .filterNot { source -> source.path.substringAfterLast('/') in allowedFileNames }
            .flatMap { source -> matches(source.path, codeLines(source.text, keepStrings = false), impurePatterns) }

    /** Disabled or focused tests (JUnit and Kotest). */
    fun focusViolations(sources: List<SourceFile>): List<Violation> =
        sources.flatMap { source ->
            val code = matches(source.path, codeLines(source.text, keepStrings = false), focusPatterns)
            val names = matches(source.path, codeLines(source.text, keepStrings = true), listOf(focusedName))
            (code + names).distinctBy { it.line }.sortedBy { it.line }
        }

    /** Entries of the `plugins { }` block of a Gradle Kotlin script. */
    fun appliedPlugins(script: String): List<String> {
        val lines = codeLines(script, keepStrings = true)
        val start = lines.indexOfFirst { it.trim().startsWith("plugins") && it.contains('{') }
        if (start < 0) return emptyList()
        val end = (start until lines.size).first { lines[it].contains('}') }
        return lines
            .subList(start + 1, end)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    /** Lines of a Gradle Kotlin script that bring in an Android plugin or dependency. */
    fun androidBoundaryViolations(script: String): List<Violation> =
        matches("build.gradle.kts", codeLines(script, keepStrings = true), listOf(androidReference))

    private fun matches(
        path: String,
        lines: List<String>,
        patterns: List<Regex>,
    ): List<Violation> =
        lines.mapIndexedNotNull { index, line ->
            patterns
                .firstNotNullOfOrNull { it.find(line) }
                ?.let { Violation(path, index + 1, it.value) }
        }

    /**
     * The lines of [text] with comments blanked out, and string contents too
     * unless [keepStrings]. Line numbers are preserved.
     */
    @Suppress("CyclomaticComplexMethod", "LoopWithTooManyJumpStatements")
    internal fun codeLines(
        text: String,
        keepStrings: Boolean,
    ): List<String> {
        val out = StringBuilder(text.length)
        var i = 0
        var mode = Mode.CODE
        var blockDepth = 0
        fun blank(c: Char) = out.append(if (c == '\n') '\n' else ' ')

        fun keep(c: Char) = if (keepStrings) out.append(c) else blank(c)
        while (i < text.length) {
            val c = text[i]
            val next = text.getOrNull(i + 1)
            when (mode) {
                Mode.CODE ->
                    when {
                        c == '/' && next == '/' -> mode = Mode.LINE_COMMENT
                        c == '/' && next == '*' -> {
                            mode = Mode.BLOCK_COMMENT
                            blockDepth = 1
                            out.append("  ")
                            i += 2
                            continue
                        }
                        text.startsWith("\"\"\"", i) -> {
                            mode = Mode.RAW_STRING
                            out.append("\"\"\"")
                            i += 3
                            continue
                        }
                        c == '"' -> {
                            mode = Mode.STRING
                            out.append(c)
                            i++
                            continue
                        }
                        c == '\'' -> {
                            mode = Mode.CHAR
                            out.append(c)
                            i++
                            continue
                        }
                    }
                Mode.STRING, Mode.CHAR -> {
                    val quote = if (mode == Mode.STRING) '"' else '\''
                    when (c) {
                        '\\' -> {
                            keep(c)
                            if (next != null) keep(next)
                            i += 2
                            continue
                        }
                        quote -> {
                            mode = Mode.CODE
                            out.append(c)
                            i++
                            continue
                        }
                    }
                }
                Mode.RAW_STRING ->
                    if (text.startsWith("\"\"\"", i)) {
                        mode = Mode.CODE
                        out.append("\"\"\"")
                        i += 3
                        continue
                    }
                Mode.LINE_COMMENT -> if (c == '\n') mode = Mode.CODE
                Mode.BLOCK_COMMENT ->
                    when {
                        c == '/' && next == '*' -> blockDepth++
                        c == '*' && next == '/' -> {
                            blockDepth--
                            if (blockDepth == 0) {
                                mode = Mode.CODE
                                out.append("  ")
                                i += 2
                                continue
                            }
                        }
                    }
            }
            when (mode) {
                Mode.CODE -> out.append(c)
                Mode.STRING, Mode.CHAR, Mode.RAW_STRING -> keep(c)
                Mode.LINE_COMMENT, Mode.BLOCK_COMMENT -> blank(c)
            }
            i++
        }
        return out.toString().split('\n')
    }

    private enum class Mode { CODE, LINE_COMMENT, BLOCK_COMMENT, STRING, RAW_STRING, CHAR }
}
