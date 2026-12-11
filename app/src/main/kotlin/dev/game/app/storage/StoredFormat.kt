package dev.game.app.storage

import kotlinx.serialization.Serializable

/** Version 1 of `progress.json` (ADR-T03-1); independent of the core types. */
@Serializable
internal data class StoredFileV1(
    val version: Int,
    val progress: Map<String, StoredProgress>,
    val history: List<StoredRecord>,
)

@Serializable
internal data class StoredProgress(
    val level: Int,
    val best: Int,
    val lossStreak: Int,
)

@Serializable
internal data class StoredRecord(
    val gameId: String,
    val level: Int,
    val seed: Long,
    val durationMillis: Long,
    val result: String,
    val metrics: Map<String, Int>,
)

/** Read first, ignoring everything else, to pick the format. */
@Serializable
internal data class StoredVersion(
    val version: Int? = null,
)

/** Version 2 of `progress.json` (ADR-T22-1): records keep their options, and the chosen options are saved. */
@Serializable
internal data class StoredFileV2(
    val version: Int,
    val progress: Map<String, StoredProgress>,
    val history: List<StoredRecordV2>,
    val chosen: Map<String, Map<String, Int>>,
)

/** A match record of version 2: version 1 plus the resolved options. */
@Serializable
internal data class StoredRecordV2(
    val gameId: String,
    val level: Int,
    val seed: Long,
    val durationMillis: Long,
    val result: String,
    val metrics: Map<String, Int>,
    val options: Map<String, Int>,
)
