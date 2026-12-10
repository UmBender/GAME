package dev.game.core.games.minesweeper

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/** Minesweeper that never needs a guess (T34, ADR-T34-1). */
class MinesGame : Game<MinesParams, MinesState, MinesAction> {
    override val info: GameInfo =
        GameInfo(
            "minesweeper",
            "Campo minado",
            Category.LOGIC,
            maxLevel = 1,
            options =
                listOf(
                    GameOption(
                        id = BOARD,
                        label = "Campo",
                        values = listOf(1, 2, 3),
                        valueTexts = mapOf(1 to "9 × 9, 10 minas", 2 to "16 × 16, 40 minas", 3 to "16 × 30, 99 minas"),
                        exposed = true,
                        fromLevel = { 1 },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): MinesParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): MinesParams = TODO()

    override fun apply(
        state: MinesState,
        action: MinesAction,
    ): MinesState = TODO()

    override fun outcome(state: MinesState): Outcome = TODO()

    override fun metrics(state: MinesState): Map<String, Int> = TODO()

    companion object {
        const val BOARD = "board"
    }
}
