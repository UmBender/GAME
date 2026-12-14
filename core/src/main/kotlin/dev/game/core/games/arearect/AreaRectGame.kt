package dev.game.core.games.arearect

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Area Rectangles (Shikaku): partition the grid into rectangles whose areas match their single clue (T45). */
class AreaRectGame : Game<AreaRectParams, AreaRectState, AreaRectAction> {
    override val info: GameInfo =
        GameInfo(
            id = "area_rectangles",
            name = "Retângulos de área",
            category = Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE,
                        label = "Lado",
                        values = SIDES,
                        exposed = true,
                        fromLevel = { LEVELS[it - 1].side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): AreaRectParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): AreaRectParams {
        val maxArea = maxAreaForLevel(level)
        options[SIDE]?.let { chosen ->
            require(chosen in SIDES) { "side ($chosen) must be in $SIDES" }
        }
        val side = resolveOptions(info, level, options).getValue(SIDE)
        val rng = Rng(seed)
        val solution = partition(Rect(0, 0, side - 1, side - 1), maxArea, rng)
        val clueByCell =
            solution.associate { rect ->
                val cell = Cell(rng.nextInt(rect.top, rect.bottom), rng.nextInt(rect.left, rect.right))
                cell to rect.area
            }
        val clues = Grid.of(side, side) { clueByCell[it] }
        return AreaRectParams(level = level, seed = seed, clues = clues, solution = solution)
    }

    override fun apply(
        state: AreaRectState,
        action: AreaRectAction,
    ): AreaRectState {
        require(outcome(state) == Outcome.Playing) { "match has already ended" }
        return when (action) {
            is AreaRectAction.Place -> {
                require(action.a in state.clues && action.b in state.clues) {
                    "corners (${action.a}, ${action.b}) must be inside ${state.side} × ${state.side}"
                }
                val placed = Rect.fromCorners(action.a, action.b)
                val kept = state.rectangles.filterNot { it.overlaps(placed) }
                state.copy(rectangles = kept + placed, moves = state.moves + 1)
            }

            is AreaRectAction.Remove -> {
                val kept = state.rectangles.filterNot { action.cell in it }
                if (kept.size == state.rectangles.size) {
                    state
                } else {
                    state.copy(rectangles = kept, moves = state.moves + 1)
                }
            }

            AreaRectAction.Undo -> {
                if (state.rectangles.isEmpty()) {
                    state
                } else {
                    state.copy(rectangles = state.rectangles.dropLast(1), moves = state.moves + 1)
                }
            }

            AreaRectAction.GiveUp -> {
                state.copy(gaveUp = true)
            }
        }
    }

    override fun outcome(state: AreaRectState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            AreaRectRules.solves(state.clues, state.rectangles) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: AreaRectState): Map<String, Int> =
        mapOf(
            "Lado" to state.side,
            "Jogadas" to state.moves,
            "Retângulos" to state.rectangleCount,
        )

    private fun partition(
        rect: Rect,
        maxArea: Int,
        rng: Rng,
    ): List<Rect> {
        if (rect.area <= maxArea) return listOf(rect)
        val cuts = allCuts(rect)
        val preferred = cuts.filter { (first, second) -> first.area >= 2 && second.area >= 2 }
        val candidates = preferred.ifEmpty { cuts }
        val (first, second) = candidates[rng.nextInt(0, candidates.lastIndex)]
        return partition(first, maxArea, rng) + partition(second, maxArea, rng)
    }

    private fun allCuts(rect: Rect): List<Pair<Rect, Rect>> {
        val horizontal =
            (rect.top until rect.bottom).map { row ->
                Rect(rect.top, rect.left, row, rect.right) to Rect(row + 1, rect.left, rect.bottom, rect.right)
            }
        val vertical =
            (rect.left until rect.right).map { col ->
                Rect(rect.top, rect.left, rect.bottom, col) to Rect(rect.top, col + 1, rect.bottom, rect.right)
            }
        return horizontal + vertical
    }

    private data class AreaRectLevel(
        val side: Int,
        val maxArea: Int,
    )

    companion object {
        /** The id of the grid side option (ADR-T22-1). */
        const val SIDE = "side"

        private val SIDES = listOf(5, 6, 7, 8)
        private val LEVELS =
            listOf(
                AreaRectLevel(side = 5, maxArea = 6),
                AreaRectLevel(side = 5, maxArea = 9),
                AreaRectLevel(side = 6, maxArea = 12),
                AreaRectLevel(side = 7, maxArea = 15),
                AreaRectLevel(side = 8, maxArea = 18),
            )

        /** Maximum allowed rectangle area for [level] in `1..5`. */
        fun maxAreaForLevel(level: Int): Int {
            require(level in 1..LEVELS.size) { "level ($level) must be in 1..${LEVELS.size}" }
            return LEVELS[level - 1].maxArea
        }
    }
}
