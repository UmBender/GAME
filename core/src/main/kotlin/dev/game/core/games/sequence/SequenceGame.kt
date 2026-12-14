package dev.game.core.games.sequence

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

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
    ): SequenceParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): SequenceParams = TODO()

    override fun apply(
        state: SequenceState,
        action: SequenceAction,
    ): SequenceState = TODO()

    override fun outcome(state: SequenceState): Outcome = TODO()

    override fun metrics(state: SequenceState): Map<String, Int> = TODO()

    companion object {
        const val INITIAL_LENGTH = 2
        const val DEFAULT_TARGET = 8
        const val TARGET_OPTION = "target"
        private const val MAX_LEVEL = 6
        private const val MIN_TARGET = 4
        private const val MAX_TARGET = 12
        val TARGET_VALUES = (MIN_TARGET..MAX_TARGET).toList()
    }
}
