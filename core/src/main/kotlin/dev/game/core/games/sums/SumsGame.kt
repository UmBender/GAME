package dev.game.core.games.sums

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Grid

/**
 * Row and column sums: the player turns cells off until the numbers left
 * on add up to the target of every row and column (T13).
 */
class SumsGame : Game<SumsParams, SumsState, SumsAction> {
    override val info: GameInfo =
        GameInfo(
            "sums",
            "Somas de linha e coluna",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = "side",
                        label = "Lado",
                        values = (4..7).toList(),
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    /** Draws numbers and a solution with [seed], drawing again while the board starts solved. */
    override fun generate(
        level: Int,
        seed: Long,
    ): SumsParams {
        val rules = levelFor(level)
        val rng = Rng(seed)
        var params: SumsParams
        do {
            val numbers = Grid.of(rules.side, rules.side) { draw(rng, rules) }
            val solution = Grid.of(rules.side, rules.side) { rng.nextInt(0, 1) == 1 }
            params = SumsParams(level, seed, numbers, solution)
        } while (outcome(params.initialState) != Outcome.Playing)
        return params
    }

    override fun apply(
        state: SumsState,
        action: SumsAction,
    ): SumsState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is SumsAction.Toggle -> {
                state.copy(
                    on = state.on.set(action.cell, !state.on[action.cell]),
                    toggles = state.toggles + 1,
                )
            }

            SumsAction.GiveUp -> {
                state.copy(gaveUp = true)
            }
        }
    }

    /** Lost once the player gave up (ADR-T11-1), won once every target is reached. */
    override fun outcome(state: SumsState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            SumsRules.solves(state.numbers, state.on, state.rowTargets, state.colTargets) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: SumsState): Map<String, Int> =
        mapOf(
            "Lado" to state.numbers.rows,
            "Toques" to state.toggles,
        )

    companion object {
        /** Level `n` is `LEVELS[n - 1]` (table in the T13 note). */
        private val LEVELS =
            listOf(
                SumsLevel(side = 4, maxNumber = 9, negatives = false),
                SumsLevel(side = 5, maxNumber = 9, negatives = false),
                SumsLevel(side = 5, maxNumber = 19, negatives = false),
                SumsLevel(side = 6, maxNumber = 19, negatives = true),
                SumsLevel(side = 7, maxNumber = 19, negatives = true),
            )

        /** The board of [level], in `1..5`. */
        fun levelFor(level: Int): SumsLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }

        /** A number in the range of [rules], never zero; with negatives, either sign. */
        private fun draw(
            rng: Rng,
            rules: SumsLevel,
        ): Int {
            val number = rng.nextInt(1, rules.maxNumber)
            return if (rules.negatives && rng.nextInt(0, 1) == 1) -number else number
        }
    }
}
