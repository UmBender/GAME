package dev.game.app.ui.match

import androidx.compose.runtime.staticCompositionLocalOf
import dev.game.core.Clock

/**
 * The clock of the match on screen, for game content that reads time
 * (ADR-T15-1). [MatchScreen] provides it; reading it outside a match fails.
 */
val LocalMatchClock = staticCompositionLocalOf<Clock> { error("no match clock: read it inside a MatchScreen") }
