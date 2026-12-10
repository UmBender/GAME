package dev.game.core.games.nim

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/**
 * Nim against the app: take sticks from one pile per move, and whoever
 * takes the last one wins. The match starts with a nonzero xor, so the
 * player can always win by leaving the xor zero (T14).
 */
class NimGame : Game<NimParams, NimState, NimAction> {
    override val info: GameInfo =
        GameInfo(
            "nim",
            "Nim contra o app",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = "piles",
                        label = "Pilhas",
                        values = (3..6).toList(),
                        fromLevel = { levelFor(it).piles },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): NimParams {
        val rules = levelFor(level)
        val rng = Rng(seed)
        var piles: List<Int>
        do {
            piles = List(rules.piles) { rng.nextInt(1, rules.maxSize) }
        } while (NimRules.nimSum(piles) == 0)
        return NimParams(level, seed, piles, replySeed = rng.nextLong())
    }

    override fun apply(
        state: NimState,
        action: NimAction,
    ): NimState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is NimAction.Take -> take(state, action.move)
            NimAction.Reply -> reply(state)
        }
    }

    private fun take(
        state: NimState,
        move: NimMove,
    ): NimState {
        require(state.turn == Turn.PLAYER) { "it is the app's turn" }
        val piles = NimRules.after(state.piles, move)
        val moves = state.playerMoves + 1
        val mistake = state.firstMistakeAt == 0 && NimRules.nimSum(piles) != 0
        return state.copy(
            piles = piles,
            turn = Turn.APP,
            playerMoves = moves,
            firstMistakeAt = if (mistake) moves else state.firstMistakeAt,
        )
    }

    /** The app's move, drawn from the seed in the state, which then moves on (ADR-T14-1). */
    private fun reply(state: NimState): NimState {
        require(state.turn == Turn.APP) { "it is the player's turn" }
        val rng = Rng(state.replySeed)
        val move = NimStrategy.reply(state.piles, rng)
        return state.copy(
            piles = NimRules.after(state.piles, move),
            turn = Turn.PLAYER,
            replySeed = rng.nextLong(),
            lastReply = move,
        )
    }

    /** Whoever made the last move took the last stick and won. */
    override fun outcome(state: NimState): Outcome =
        when {
            state.piles.any { it > 0 } -> Outcome.Playing
            state.turn == Turn.APP -> Outcome.Won
            else -> Outcome.Lost
        }

    override fun metrics(state: NimState): Map<String, Int> =
        mapOf(
            "Pilhas" to state.piles.size,
            "Lances" to state.playerMoves,
            "Primeiro erro" to state.firstMistakeAt,
        )

    companion object {
        /** Level `n` is `LEVELS[n - 1]` (table in the T14 note). */
        private val LEVELS =
            listOf(
                NimLevel(piles = 3, maxSize = 7),
                NimLevel(piles = 4, maxSize = 7),
                NimLevel(piles = 4, maxSize = 15),
                NimLevel(piles = 5, maxSize = 15),
                NimLevel(piles = 5, maxSize = 31),
                NimLevel(piles = 6, maxSize = 31),
            )

        /** The piles of [level], in `1..6`. */
        fun levelFor(level: Int): NimLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
