package dev.game.core.game

/** The games of the app, in display order; ids must be unique. */
class GameRegistry(
    val games: List<Game<*, *, *>>,
) {
    /** Game infos grouped by category, in [Category] order, leaving out empty groups. */
    private val byId: Map<String, Game<*, *, *>> = games.associateBy { it.info.id }

    init {
        val repeated = games.groupBy { it.info.id }.filterValues { it.size > 1 }.keys
        require(repeated.isEmpty()) { "repeated game ids: ${repeated.joinToString()}" }
    }

    fun byCategory(): Map<Category, List<GameInfo>> =
        Category.entries
            .associateWith { category -> games.map { it.info }.filter { it.category == category } }
            .filterValues { it.isNotEmpty() }

    operator fun get(id: String): Game<*, *, *>? = byId[id]
}
