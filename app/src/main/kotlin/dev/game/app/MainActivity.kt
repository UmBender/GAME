package dev.game.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import dev.game.app.storage.ProgressStore
import dev.game.app.ui.GameApp
import dev.game.app.ui.games.arearect.areaRectanglesPlayable
import dev.game.app.ui.games.binary.binaryBlitzPlayable
import dev.game.app.ui.games.blindjugs.blindJugsPlayable
import dev.game.app.ui.games.blindmaze.blindMazePlayable
import dev.game.app.ui.games.bridges.bridgesPlayable
import dev.game.app.ui.games.cages.cagesPlayable
import dev.game.app.ui.games.chimp.chimpPlayable
import dev.game.app.ui.games.cornerqueen.cornerQueenPlayable
import dev.game.app.ui.games.digitspan.digitSpanPlayable
import dev.game.app.ui.games.flashmines.flashMinesPlayable
import dev.game.app.ui.games.hiddencode.hiddenCodePlayable
import dev.game.app.ui.games.inequalities.inequalitiesPlayable
import dev.game.app.ui.games.lamps.lampsPlayable
import dev.game.app.ui.games.latinblocks.latinBlocksPlayable
import dev.game.app.ui.games.lightsout.lightsOutPlayable
import dev.game.app.ui.games.minesweeper.minesweeperPlayable
import dev.game.app.ui.games.nback.nBackPlayable
import dev.game.app.ui.games.nim.nimPlayable
import dev.game.app.ui.games.nonogram.nonogramPlayable
import dev.game.app.ui.games.pairs.hiddenPairsPlayable
import dev.game.app.ui.games.pattern.visualPatternPlayable
import dev.game.app.ui.games.robots.robotsPlayable
import dev.game.app.ui.games.sequence.transformedSequencePlayable
import dev.game.app.ui.games.skyscrapers.skyscrapersPlayable
import dev.game.app.ui.games.sliding.slidingPlayable
import dev.game.app.ui.games.sums.sumsPlayable
import dev.game.app.ui.games.tents.tentsPlayable
import dev.game.app.ui.games.trios.triosPlayable
import dev.game.app.ui.games.twentyfour.twentyFourPlayable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.Rng
import dev.game.core.game.resolveOptions
import java.io.File

/** The games shown on the home screen; each game task adds its own (ADR-T02-1). */
val installedGames: List<PlayableGame<*, *, *>> =
    listOf(
        hiddenCodePlayable,
        digitSpanPlayable,
        chimpPlayable,
        binaryBlitzPlayable,
        nimPlayable,
        lightsOutPlayable,
        lampsPlayable,
        minesweeperPlayable,
        slidingPlayable,
        sumsPlayable,
        nonogramPlayable,
        visualPatternPlayable,
        nBackPlayable,
        twentyFourPlayable,
        latinBlocksPlayable,
        cagesPlayable,
        triosPlayable,
        bridgesPlayable,
        robotsPlayable,
        hiddenPairsPlayable,
        transformedSequencePlayable,
        cornerQueenPlayable,
        flashMinesPlayable,
        blindMazePlayable,
        blindJugsPlayable,
        inequalitiesPlayable,
        skyscrapersPlayable,
        tentsPlayable,
        areaRectanglesPlayable,
    )

/**
 * The options an installed game gave at [level] before T22, when the level
 * set them all; migrates version 1 records (ADR-T22-1). An unknown game has none.
 */
internal fun legacyOptionsOf(
    gameId: String,
    level: Int,
): Map<String, Int> =
    installedGames
        .find { it.game.info.id == gameId }
        ?.game
        ?.info
        ?.let { info -> resolveOptions(info, level.coerceAtMost(info.maxLevel), emptyMap()) }
        .orEmpty()

/**
 * The orientation the activity asks for on a screen whose short side is
 * [smallestWidthDp]: phones stand upright, tablets rotate (ADR-T35-1).
 */
internal fun orientationFor(smallestWidthDp: Int): Int =
    if (smallestWidthDp < TABLET_SMALLEST_WIDTH_DP) {
        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    } else {
        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

private const val TABLET_SMALLEST_WIDTH_DP = 600

/** Single activity: hosts the Compose UI. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = orientationFor(resources.configuration.smallestScreenWidthDp)
        enableEdgeToEdge()
        val seeds = Rng(RealClock.nowMillis())
        setContent {
            MaterialTheme {
                GameApp(
                    games = installedGames,
                    clock = RealClock,
                    nextSeed = seeds::nextLong,
                    storage = ProgressStore(File(filesDir, "progress.json"), ::legacyOptionsOf),
                )
            }
        }
    }

    /** Rotation and resizing reach here instead of recreating the activity (ADR-T35-1). */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        requestedOrientation = orientationFor(newConfig.smallestScreenWidthDp)
    }
}
