package dev.game.core.games.blindmaze

import dev.game.core.FakeClock
import dev.game.core.flash.Exposure
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BlindMazeGameTest {
    private val game = BlindMazeGame()

    // 5x5 snake perfect maze: horizontal rows open;
    // vertical passages at (0,4)-(1,4), (1,0)-(2,0), (2,4)-(3,4), (3,0)-(4,0).
    private val literalWalls =
        setOf(
            MazeWall.between(Cell(0, 0), Cell(1, 0)),
            MazeWall.between(Cell(0, 1), Cell(1, 1)),
            MazeWall.between(Cell(0, 2), Cell(1, 2)),
            MazeWall.between(Cell(0, 3), Cell(1, 3)),
            MazeWall.between(Cell(1, 1), Cell(2, 1)),
            MazeWall.between(Cell(1, 2), Cell(2, 2)),
            MazeWall.between(Cell(1, 3), Cell(2, 3)),
            MazeWall.between(Cell(1, 4), Cell(2, 4)),
            MazeWall.between(Cell(2, 0), Cell(3, 0)),
            MazeWall.between(Cell(2, 1), Cell(3, 1)),
            MazeWall.between(Cell(2, 2), Cell(3, 2)),
            MazeWall.between(Cell(2, 3), Cell(3, 3)),
            MazeWall.between(Cell(3, 1), Cell(4, 1)),
            MazeWall.between(Cell(3, 2), Cell(4, 2)),
            MazeWall.between(Cell(3, 3), Cell(4, 3)),
            MazeWall.between(Cell(3, 4), Cell(4, 4)),
        )

    private val literalParams =
        BlindMazeParams(
            level = 1,
            seed = 0L,
            side = 5,
            walls = literalWalls,
            displayMillis = 4500L,
            bumpLimit = 5,
        )

    private val snakePath =
        listOf(
            Cell(0, 1),
            Cell(0, 2),
            Cell(0, 3),
            Cell(0, 4),
            Cell(1, 4),
            Cell(1, 3),
            Cell(1, 2),
            Cell(1, 1),
            Cell(1, 0),
            Cell(2, 0),
            Cell(2, 1),
            Cell(2, 2),
            Cell(2, 3),
            Cell(2, 4),
            Cell(3, 4),
            Cell(3, 3),
            Cell(3, 2),
            Cell(3, 1),
            Cell(3, 0),
            Cell(4, 0),
            Cell(4, 1),
            Cell(4, 2),
            Cell(4, 3),
            Cell(4, 4),
        )

    private fun tap(
        cell: Cell,
        atMillis: Long = literalParams.displayMillis,
    ): BlindMazeAction.Tap = BlindMazeAction.Tap(cell, atMillis)

    @Test
    fun `game is a memory game named blind maze with exposed side option`() {
        game.info.id shouldBe "blind_maze"
        game.info.name shouldBe "Labirinto invisível"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 5
        game.info.options.map { it.id to it.exposed } shouldBe listOf("side" to true)
        game.info.options
            .single()
            .values shouldBe listOf(5, 6, 7, 8)
        (1..5).map { resolveOptions(game.info, it, emptyMap()).getValue("side") } shouldBe listOf(5, 5, 6, 7, 8)
        (1..5).map(BlindMazeGame::displayMillisFor) shouldBe listOf(4500L, 4000L, 3500L, 3000L, 2500L)
        (1..5).map(BlindMazeGame::bumpLimitFor) shouldBe listOf(5, 4, 3, 2, 1)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 6, seed = 1L) }
    }

    @Test
    fun `moves during flash phase are ignored`() {
        val start = literalParams.initialState
        val duringFlash = tap(Cell(0, 1), atMillis = start.displayMillis - 1L)

        val afterTap = game.apply(start, duringFlash)

        afterTap shouldBe start
        game.outcome(afterTap) shouldBe Outcome.Playing
    }

    @Test
    fun `non adjacent moves are ignored and out of bounds throws`() {
        val start = literalParams.initialState

        game.apply(start, tap(Cell(0, 0))) shouldBe start
        game.apply(start, tap(Cell(1, 1))) shouldBe start
        game.apply(start, tap(Cell(0, 2))) shouldBe start
        shouldThrow<IllegalArgumentException> { game.apply(start, tap(Cell(-1, 0))) }
        shouldThrow<IllegalArgumentException> { game.apply(start, tap(Cell(5, 0))) }
    }

    @Test
    fun `moving through open passage advances`() {
        val start = literalParams.initialState

        val moved = game.apply(start, tap(Cell(0, 1)))

        moved.current shouldBe Cell(0, 1)
        moved.steps shouldBe 1
        moved.bumps shouldBe 0
        moved.revealedWalls shouldBe emptySet()
        game.outcome(moved) shouldBe Outcome.Playing
    }

    @Test
    fun `hitting a wall reveals it and counts a bump`() {
        val start = literalParams.initialState
        val wall = MazeWall.between(Cell(0, 0), Cell(1, 0))

        val afterBump = game.apply(start, tap(Cell(1, 0)))

        afterBump.current shouldBe Cell(0, 0)
        afterBump.steps shouldBe 0
        afterBump.bumps shouldBe 1
        afterBump.revealedWalls shouldBe setOf(wall)
        game.outcome(afterBump) shouldBe Outcome.Playing
    }

    @Test
    fun `hitting an already revealed wall still counts a bump`() {
        val start = literalParams.initialState
        val wall = MazeWall.between(Cell(0, 0), Cell(1, 0))

        val firstBump = game.apply(start, tap(Cell(1, 0)))
        val secondBump = game.apply(firstBump, tap(Cell(1, 0)))

        secondBump.current shouldBe Cell(0, 0)
        secondBump.steps shouldBe 0
        secondBump.bumps shouldBe 2
        secondBump.revealedWalls shouldBe setOf(wall)
        game.outcome(secondBump) shouldBe Outcome.Playing
    }

    @Test
    fun `exceeding bump limit loses`() {
        val tightParams = literalParams.copy(level = 5, bumpLimit = 1, displayMillis = 2500L)
        val firstBump = game.apply(tightParams.initialState, BlindMazeAction.Tap(Cell(1, 0), 2500L))
        game.outcome(firstBump) shouldBe Outcome.Playing

        val secondBump = game.apply(firstBump, BlindMazeAction.Tap(Cell(1, 0), 2500L))
        secondBump.bumps shouldBe 2
        game.outcome(secondBump) shouldBe Outcome.Lost
    }

    @Test
    fun `reaching the exit wins`() {
        val end = snakePath.fold(literalParams.initialState) { state, cell -> game.apply(state, tap(cell)) }

        end.current shouldBe Cell(4, 4)
        end.steps shouldBe snakePath.size
        end.bumps shouldBe 0
        game.outcome(end) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        val afterMove = game.apply(literalParams.initialState, tap(Cell(0, 1)))
        val end = game.apply(afterMove, BlindMazeAction.GiveUp)

        end.gaveUp shouldBe true
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `record carries side steps and bumps`() {
        val clock = FakeClock()
        val session = MatchSession(game, literalParams, clock)
        clock.advance(literalParams.displayMillis)
        session.play(tap(Cell(1, 0)))
        snakePath.forEach { session.play(tap(it)) }

        val record = session.record()
        record.result shouldBe MatchResult.Won
        record.metrics shouldBe
            mapOf(
                "Lado" to 5,
                "Passos" to snakePath.size,
                "Batidas" to 1,
            )
    }

    @Test
    fun `actions after match ends are ignored`() {
        val start = literalParams.initialState
        start.flashConfig.exposure shouldBe Exposure.Whole(literalParams.displayMillis)

        val lost = game.apply(start, BlindMazeAction.GiveUp)
        game.apply(lost, tap(Cell(0, 1))) shouldBe lost
    }

    @Test
    fun `rules validate perfect maze and shortest path edge cases`() {
        BlindMazeRules.isPerfectMaze(5, literalWalls) shouldBe true
        BlindMazeRules.isPerfectMaze(0, emptySet()) shouldBe false
        BlindMazeRules.isPerfectMaze(1, emptySet()) shouldBe true
        BlindMazeRules.isPerfectMaze(5, literalWalls.drop(1).toSet()) shouldBe false
        BlindMazeRules.hasWall(literalWalls, Cell(0, 0), Cell(1, 0)) shouldBe true
        BlindMazeRules.hasWall(literalWalls, Cell(0, 0), Cell(0, 1)) shouldBe false
        BlindMazeRules.findPath(0, Cell(0, 0), Cell(0, 0), emptySet()) shouldBe null
        BlindMazeRules.findPath(1, Cell(0, 0), Cell(0, 0), emptySet()) shouldBe listOf(Cell(0, 0))
        BlindMazeRules.findPath(
            2,
            Cell(0, 0),
            Cell(1, 1),
            setOf(
                MazeWall.between(Cell(0, 0), Cell(0, 1)),
                MazeWall.between(Cell(0, 0), Cell(1, 0)),
            ),
        ) shouldBe null
        BlindMazeRules.findPath(5, Cell(0, 0), Cell(4, 4), literalWalls) shouldBe listOf(Cell(0, 0)) + snakePath
        MazeWall.between(Cell(1, 0), Cell(0, 0)) shouldBe MazeWall(Cell(0, 0), Cell(1, 0))
        shouldThrow<IllegalArgumentException> { MazeWall(Cell(0, 0), Cell(1, 1)) }
    }
}
