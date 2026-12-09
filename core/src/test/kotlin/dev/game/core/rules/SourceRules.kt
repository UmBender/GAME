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
    internal fun codeLines(
        text: String,
        keepStrings: Boolean,
    ): List<String> = CodeScanner(text, keepStrings).scan().split('\n')
}

/** Blanks comments (and string contents) of Kotlin source, keeping newlines. */
private class CodeScanner(
    private val text: String,
    private val keepStrings: Boolean,
) {
    private enum class Mode { CODE, LINE_COMMENT, BLOCK_COMMENT, STRING, RAW_STRING, CHAR }

    private val out = StringBuilder(text.length)
    private var i = 0
    private var mode = Mode.CODE
    private var blockDepth = 0

    fun scan(): String {
        while (i < text.length) {
            when (mode) {
                Mode.CODE -> code()
                Mode.STRING -> quoted('"')
                Mode.CHAR -> quoted('\'')
                Mode.RAW_STRING -> rawString()
                Mode.LINE_COMMENT -> lineComment()
                Mode.BLOCK_COMMENT -> blockComment()
            }
        }
        return out.toString()
    }

    private fun at(token: String) = text.startsWith(token, i)

    private fun emit(
        token: String,
        next: Mode,
    ) {
        out.append(token)
        i += token.length
        mode = next
    }

    private fun blank(c: Char) {
        out.append(if (c == '\n') '\n' else ' ')
        i++
    }

    private fun keep(c: Char) {
        if (keepStrings) {
            out.append(c)
            i++
        } else {
            blank(c)
        }
    }

    private fun code() {
        when {
            at("//") -> {
                mode = Mode.LINE_COMMENT
            }

            at("/*") -> {
                blockDepth = 1
                emit("  ", Mode.BLOCK_COMMENT)
            }

            at("\"\"\"") -> {
                emit("\"\"\"", Mode.RAW_STRING)
            }

            at("\"") -> {
                emit("\"", Mode.STRING)
            }

            at("'") -> {
                emit("'", Mode.CHAR)
            }

            else -> {
                out.append(text[i])
                i++
            }
        }
    }

    private fun quoted(quote: Char) {
        val c = text[i]
        when (c) {
            '\\' -> {
                keep(c)
                if (i < text.length) keep(text[i])
            }

            quote -> {
                emit(c.toString(), Mode.CODE)
            }

            else -> {
                keep(c)
            }
        }
    }

    private fun rawString() {
        if (at("\"\"\"")) emit("\"\"\"", Mode.CODE) else keep(text[i])
    }

    private fun lineComment() {
        if (text[i] == '\n') mode = Mode.CODE else blank(text[i])
    }

    private fun blockComment() {
        when {
            at("/*") -> {
                blockDepth++
                blank(text[i])
            }

            at("*/") && blockDepth == 1 -> {
                blockDepth = 0
                i += 2
                out.append("  ")
                mode = Mode.CODE
            }

            at("*/") -> {
                blockDepth--
                blank(text[i])
            }

            else -> {
                blank(text[i])
            }
        }
    }
}
