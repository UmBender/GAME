package dev.game.core.rules

import java.io.File

/** Reads repository files for the source-rule tests, rooted at `game.rootDir`. */
object RepoSources {
    val root: File =
        File(
            requireNotNull(System.getProperty("game.rootDir")) {
                "game.rootDir is not set; run the tests through Gradle"
            },
        )

    fun kotlinFiles(vararg dirs: String): List<SourceFile> =
        dirs
            .map { File(root, it) }
            .filter { it.isDirectory }
            .flatMap { dir -> dir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList() }
            .sortedBy { it.path }
            .map { SourceFile(it.relativeTo(root).invariantSeparatorsPath, it.readText()) }

    fun text(path: String): String = File(root, path).readText()
}
