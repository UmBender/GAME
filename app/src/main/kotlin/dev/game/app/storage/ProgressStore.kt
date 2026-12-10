package dev.game.app.storage

import android.util.AtomicFile
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.progress.GameProgress
import dev.game.core.progress.ProgressBook
import dev.game.core.progress.ProgressStorage
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

/**
 * The progress book in [file], as versioned JSON (ADR-T03-1). Bad or
 * unknown data loads as an empty book and is copied to `<file>.bad`.
 */
class ProgressStore(
    private val file: File,
    /** The options a game gave at a level before T22, to migrate version 1 records (ADR-T22-1). */
    private val optionsFromLevel: (gameId: String, level: Int) -> Map<String, Int> = { _, _ -> emptyMap() },
) : ProgressStorage {
    private val atomic = AtomicFile(file)
    private val badFile = File(file.path + BAD_SUFFIX)

    override fun load(): ProgressBook {
        if (!file.exists()) return ProgressBook()
        val text = atomic.readFully().decodeToString()
        return try {
            decode(text)
        } catch (
            // Bad data is the expected case here, not an error to report: it is
            // kept in the .bad file. SerializationException is an
            // IllegalArgumentException, and so is a value the core types refuse.
            @Suppress("SwallowedException") error: IllegalArgumentException,
        ) {
            badFile.writeText(text)
            ProgressBook()
        }
    }

    override fun save(book: ProgressBook) {
        val bytes = json.encodeToString(StoredFileV2.serializer(), book.toStored()).encodeToByteArray()
        val stream = atomic.startWrite()
        try {
            stream.write(bytes)
            atomic.finishWrite(stream)
        } catch (error: IOException) {
            atomic.failWrite(stream)
            throw error
        }
    }

    private fun decode(text: String): ProgressBook {
        val version = lenient.decodeFromString(StoredVersion.serializer(), text).version
        return when (version) {
            VERSION -> json.decodeFromString(StoredFileV2.serializer(), text).toBook()
            VERSION_1 -> json.decodeFromString(StoredFileV1.serializer(), text).toBook(optionsFromLevel)
            else -> throw IllegalArgumentException("unknown progress format version: $version")
        }
    }

    private companion object {
        const val BAD_SUFFIX = ".bad"
        val json = Json
        val lenient = Json { ignoreUnknownKeys = true }
    }
}

private const val VERSION = 2
private const val VERSION_1 = 1

private fun ProgressBook.toStored() =
    StoredFileV2(
        version = VERSION,
        progress = progress.mapValues { (_, p) -> StoredProgress(p.level, p.best, p.lossStreak) },
        history =
            history.map {
                StoredRecordV2(it.gameId, it.level, it.seed, it.durationMillis, it.result.name, it.metrics, it.options)
            },
        chosen = chosen,
    )

private fun StoredFileV2.toBook() =
    ProgressBook(
        progress = progress.mapValues { (_, p) -> GameProgress(p.level, p.best, p.lossStreak) },
        history =
            history.map {
                MatchRecord(
                    it.gameId,
                    it.level,
                    it.seed,
                    it.durationMillis,
                    MatchResult.valueOf(it.result),
                    it.metrics,
                    it.options,
                )
            },
        chosen = chosen,
    )

/** Migrates version 1: each record gets the options its game gave at its level. */
private fun StoredFileV1.toBook(optionsFromLevel: (gameId: String, level: Int) -> Map<String, Int>) =
    ProgressBook(
        progress = progress.mapValues { (_, p) -> GameProgress(p.level, p.best, p.lossStreak) },
        history =
            history.map {
                MatchRecord(it.gameId, it.level, it.seed, it.durationMillis, MatchResult.valueOf(it.result), it.metrics)
                    .copy(options = optionsFromLevel(it.gameId, it.level))
            },
    )
