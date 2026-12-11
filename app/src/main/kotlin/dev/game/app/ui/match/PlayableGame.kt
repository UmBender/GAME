package dev.game.app.ui.match

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.game.core.game.Game
import dev.game.core.game.GameParams
import dev.game.core.game.MatchRecord

/**
 * A [game] and the composable that draws its state and emits its actions
 * (ADR-T02-1). [icon] is the game's own vector, required for every game
 * (ADR-T21-1). [reveal] gives the text the result screen shows about the
 * match, such as a hidden secret, or `null` for none (ADR-T10-1).
 */
class PlayableGame<P : GameParams<S>, S, A>(
    val game: Game<P, S, A>,
    @param:DrawableRes val icon: Int,
    val reveal: @Composable (params: P) -> String? = { null },
    val content: @Composable (state: S, onAction: (A) -> Unit) -> Unit,
) {
    /** What [reveal] says about the match of [record], rebuilt from its level and seed. */
    @Composable
    fun revealOf(record: MatchRecord): String? {
        val params = remember(record) { game.generate(record.level, record.seed, record.options) }
        return reveal(params)
    }
}
