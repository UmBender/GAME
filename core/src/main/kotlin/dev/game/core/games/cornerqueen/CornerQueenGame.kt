package dev.game.core.games.cornerqueen

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions

/**
 * Rainha no canto contra o app (Wythoff's game, T33): move the queen left,
 * down, or diagonally down-left; whoever reaches `(0, 0)` wins.
 */
class CornerQueenGame : Game<CornerQueenParams, CornerQueenState, CornerQueenAction> {
    override val info: GameInfo =
        GameInfo(
            id = "corner_queen",
            name = "Rainha no canto",
            category = Category.LOGIC,
            maxLevel = LEVEL_SIDES.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE_OPTION,
                        label = "Lado",
                        values = LEVEL_SIDES,
                        exposed = false,
                        fromLevel = ::levelFor,
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): CornerQueenParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): CornerQueenParams {
        val side = resolveOptions(info, level, options).getValue(SIDE_OPTION)
        val cold = CornerQueenTheory.coldPositions(side)
        val minDistance = side / 2
        val candidates =
            buildList {
                for (x in 0 until side) {
                    for (y in 0 until side) {
                        if (x + y >= minDistance) {
                            val pos = QueenPos(x, y)
                            if (pos !in cold) add(pos)
                        }
                    }
                }
            }
        val start = candidates[Rng(seed).nextInt(0, candidates.lastIndex)]
        return CornerQueenParams(
            level = level,
            seed = seed,
            side = side,
            start = start,
            showHint = level <= HINT_MAX_LEVEL,
        )
    }

    override fun apply(
        state: CornerQueenState,
        action: CornerQueenAction,
    ): CornerQueenState {
        require(outcome(state) == Outcome.Playing) { "match has already finished" }
        return when (action) {
            CornerQueenAction.GiveUp -> state.copy(gaveUp = true)
            is CornerQueenAction.Move -> applyMove(state, action.to)
            CornerQueenAction.Reply -> applyReply(state)
        }
    }

    private fun applyMove(
        state: CornerQueenState,
        to: QueenPos,
    ): CornerQueenState {
        require(state.turn == Turn.PLAYER) { "not player's turn" }
        require(CornerQueenRules.isValidMove(state.queen, to)) {
            "invalid move from ${state.queen} to $to"
        }
        val moveNumber = state.playerMoves + 1
        val isFirstMistake = state.firstMistakeAt == 0 && !CornerQueenTheory.isCold(to)
        val mistake =
            if (isFirstMistake) {
                CornerQueenMistake(
                    from = state.queen,
                    played = to,
                    best = CornerQueenStrategy.reply(state.queen),
                )
            } else {
                state.firstMistake
            }
        return state.copy(
            queen = to,
            turn = Turn.APP,
            playerMoves = moveNumber,
            firstMistakeAt = if (isFirstMistake) moveNumber else state.firstMistakeAt,
            firstMistake = mistake,
        )
    }

    private fun applyReply(state: CornerQueenState): CornerQueenState {
        require(state.turn == Turn.APP) { "not app's turn" }
        val next = CornerQueenStrategy.reply(state.queen)
        return state.copy(queen = next, turn = Turn.PLAYER, lastReply = next)
    }

    override fun outcome(state: CornerQueenState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            state.queen == QueenPos(0, 0) -> if (state.turn == Turn.APP) Outcome.Won else Outcome.Lost
            else -> Outcome.Playing
        }

    override fun metrics(state: CornerQueenState): Map<String, Int> =
        mapOf(
            "Lado" to state.side,
            "Lances" to state.playerMoves,
            "Primeiro erro" to state.firstMistakeAt,
        )

    companion object {
        const val SIDE_OPTION = "side"
        const val HINT_MAX_LEVEL = 2
        private val LEVEL_SIDES = listOf(8, 12, 16, 20, 25)

        /** Board side for [level] in `1..5`. */
        fun levelFor(level: Int): Int {
            require(level in 1..LEVEL_SIDES.size) { "level must be in 1..${LEVEL_SIDES.size}: $level" }
            return LEVEL_SIDES[level - 1]
        }
    }
}
