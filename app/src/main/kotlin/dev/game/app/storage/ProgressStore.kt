package dev.game.app.storage

import dev.game.core.progress.ProgressBook
import dev.game.core.progress.ProgressStorage
import java.io.File

/**
 * The progress book in [file], as versioned JSON (ADR-T03-1). Bad or
 * unknown data loads as an empty book and is copied to `<file>.bad`.
 */
class ProgressStore(
    private val file: File,
) : ProgressStorage {
    override fun load(): ProgressBook = TODO()

    override fun save(book: ProgressBook): Unit = TODO()
}
