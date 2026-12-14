package dev.game.core.games.sequence

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell

/** Transformed sequence: cells light up in sequence and must be repeated transformed (T32). */
class SequenceGame : Game<SequenceParams, SequenceState, SequenceAction> {
    override val info: GameInfo =
        GameInfo(
            id = "transformed_sequence",
            name = "Sequência transformada",
            category = Category.MEMORY,
            maxLevel = MAX_LEVEL,
            options =
                listOf(
                    GameOption(
                        id = TARGET_OPTION,
                        label = "Comprimento",
                        values = TARGET_VALUES,
                        exposed = false,
                        fromLevel = { DEFAULT_TARGET },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): SequenceParams = generate(level, seed, resolveOptions(info, level, emptyMap()))

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): SequenceParams {
        val row = levelRow(level)
        val target = resolveOptions(info, level, options).getValue(TARGET_OPTION)
        val rng = Rng(seed)
        val sequence = drawSequence(rng, row.side, target)
        val rounds = target - INITIAL_LENGTH + 1
        val roundTransforms =
            List(rounds) {
                row.transform ?: SequenceTransform.entries[rng.nextInt(0, SequenceTransform.entries.lastIndex)]
            }
        return SequenceParams(
            level = level,
            seed = seed,
            side = row.side,
            sequence = sequence,
            roundTransforms = roundTransforms,
            onMillis = row.onMillis,
            gapMillis = row.gapMillis,
        )
    }

    override fun apply(
        state: SequenceState,
        action: SequenceAction,
    ): SequenceState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is SequenceAction.Tap -> applyTap(state, action)
            SequenceAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    override fun outcome(state: SequenceState): Outcome =
        when {
            state.gaveUp || state.failedCell != null -> Outcome.Lost
            state.completedRounds == state.rounds -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: SequenceState): Map<String, Int> =
        mapOf(
            "Rodadas" to state.completedRounds,
            "Comprimento" to state.longestCompleted,
        )

    private fun applyTap(
        state: SequenceState,
        action: SequenceAction.Tap,
    ): SequenceState {
        require(action.atMillis >= 0) { "tap time cannot be negative: ${action.atMillis}" }
        require(action.cell.row in 0 until state.side && action.cell.col in 0 until state.side) {
            "cell (${action.cell.row}, ${action.cell.col}) is outside the ${state.side} × ${state.side} grid"
        }
        val expected = state.currentExpected[state.enteredCount]
        val nextEntered = state.enteredCount + 1
        return when {
            action.atMillis < state.currentDisplayMillis -> {
                state
            }

            action.cell != expected -> {
                state.copy(failedCell = action.cell)
            }

            nextEntered == state.currentExpected.size -> {
                val nextCompleted = state.completedRounds + 1
                state.copy(
                    completedRounds = nextCompleted,
                    roundIndex = minOf(nextCompleted, state.rounds - 1),
                    enteredCount = 0,
                )
            }

            else -> {
                state.copy(enteredCount = nextEntered)
            }
        }
    }

    private fun drawSequence(
        rng: Rng,
        side: Int,
        length: Int,
    ): List<Cell> {
        val totalCells = side * side
        val indices = mutableListOf(rng.nextInt(0, totalCells - 1))
        repeat(length - 1) {
            val prev = indices.last()
            val drawn = rng.nextInt(0, totalCells - 2)
            indices += if (drawn >= prev) drawn + 1 else drawn
        }
        return indices.map { Cell(it / side, it % side) }
    }

    private fun levelRow(level: Int): LevelRow {
        require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
        return LEVELS[level - 1]
    }

    private class LevelRow(
        val side: Int,
        val transform: SequenceTransform?,
        val onMillis: Long,
        val gapMillis: Long,
    )

    companion object {
        const val INITIAL_LENGTH = 2
        const val DEFAULT_TARGET = 8
        const val TARGET_OPTION = "target"
        private const val MAX_LEVEL = 6
        private const val MIN_TARGET = 4
        private const val MAX_TARGET = 12
        private val TARGET_VALUES = (MIN_TARGET..MAX_TARGET).toList()

        private const val SMALL_SIDE = 3
        private const val LARGE_SIDE = 4
        private const val SLOW_ON_MILLIS = 600L
        private const val SLOW_GAP_MILLIS = 250L
        private const val FAST_ON_MILLIS = 500L
        private const val FAST_GAP_MILLIS = 200L

        private val LEVELS =
            listOf(
                LevelRow(SMALL_SIDE, SequenceTransform.NONE, SLOW_ON_MILLIS, SLOW_GAP_MILLIS),
                LevelRow(SMALL_SIDE, SequenceTransform.REVERSE, SLOW_ON_MILLIS, SLOW_GAP_MILLIS),
                LevelRow(SMALL_SIDE, SequenceTransform.MIRROR_HORIZONTAL, SLOW_ON_MILLIS, SLOW_GAP_MILLIS),
                LevelRow(LARGE_SIDE, SequenceTransform.ROTATE_90_CW, SLOW_ON_MILLIS, SLOW_GAP_MILLIS),
                LevelRow(LARGE_SIDE, SequenceTransform.MIRROR_AND_REVERSE, FAST_ON_MILLIS, FAST_GAP_MILLIS),
                LevelRow(LARGE_SIDE, null, FAST_ON_MILLIS, FAST_GAP_MILLIS),
            )
    }
}
