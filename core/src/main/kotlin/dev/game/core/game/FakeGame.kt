package dev.game.core.game

/** A move of [FakeGame]: adds [amount] (at least 1) to the total. */
data class FakeAction(
    val amount: Int,
)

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
    override val initialState: FakeState get() = TODO()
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
    ): FakeParams = TODO()

    override fun apply(
        state: FakeState,
        action: FakeAction,
    ): FakeState = TODO()

    override fun outcome(state: FakeState): Outcome = TODO()

    override fun metrics(state: FakeState): Map<String, Int> = TODO()

    companion object {
        /** The canonical answer: one move with the whole target. */
        fun solution(params: FakeParams): List<FakeAction> = TODO()
    }
}
