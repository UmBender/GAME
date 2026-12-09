package dev.game.core.game

/** The games of the app, in display order; ids must be unique. */
class GameRegistry(
    val games: List<Game<*, *, *>>,
) {
    /** Game infos grouped by category, in [Category] order, leaving out empty groups. */
    fun byCategory(): Map<Category, List<GameInfo>> = TODO()

    operator fun get(id: String): Game<*, *, *>? = TODO()
}
