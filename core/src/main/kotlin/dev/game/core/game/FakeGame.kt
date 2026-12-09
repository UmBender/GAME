package dev.game.core.game

import dev.game.core.Rng

/** A move of [FakeGame]: adds [amount] (at least 1) to the total. */
data class FakeAction(
    val amount: Int,
) {
    init {
        require(amount >= 1) { "a move adds at least 1: $amount" }
    }
}

data class FakeState(
    val target: Int,
    val total: Int,
    val moves: Int,
)

data class FakeParams(
    override val level: Int,
    override val seed: Long,
    val target: Int,
) : GameParams<FakeState> {
    override val initialState: FakeState get() = FakeState(target, total = 0, moves = 0)
}

/**
 * Example game for tests only, like `FakeClock` (ADR-T02-1); never in the
 * app's game list. Reach a target in `[level, 10 * level]` exactly: going
 * over loses.
 */
class FakeGame(
    override val info: GameInfo = GameInfo("fake", "Jogo de teste", Category.LOGIC, maxLevel = 5),
) : Game<FakeParams, FakeState, FakeAction> {
    override fun generate(
        level: Int,
        seed: Long,
    ): FakeParams {
        require(level in 1..info.maxLevel) { "level must be in 1..${info.maxLevel}: $level" }
        return FakeParams(level, seed, target = Rng(seed).nextInt(level, level * TARGET_SPREAD))
    }

    override fun apply(
        state: FakeState,
        action: FakeAction,
    ): FakeState = state.copy(total = state.total + action.amount, moves = state.moves + 1)

    override fun outcome(state: FakeState): Outcome =
        when {
            state.total < state.target -> Outcome.Playing
            state.total == state.target -> Outcome.Won
            else -> Outcome.Lost
        }

    override fun metrics(state: FakeState): Map<String, Int> = mapOf("Jogadas" to state.moves)

    companion object {
        /** The canonical answer: one move with the whole target. */
        fun solution(params: FakeParams): List<FakeAction> = listOf(FakeAction(params.target))

        private const val TARGET_SPREAD = 10
    }
}
