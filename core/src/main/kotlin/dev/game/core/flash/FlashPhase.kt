package dev.game.core.flash

/** Where a memory game is: memorizing, transforming or recalling (ADR-T04-1). */
sealed interface FlashPhase {
    /** Showing: [visibleItem] is the item lit now, or null between items. */
    data class Memorize(
        val visibleItem: Int?,
    ) : FlashPhase

    data object Transform : FlashPhase

    data object Recall : FlashPhase
}

/** What an input did to the phases. */
enum class FlashInput {
    /** Memorizing without [FlashConfig.endsOnInput], or transforming: nothing happens. */
    Ignored,

    /** The input that ends memorizing. */
    EndsMemorize,

    /** Recalling: the game takes the input. */
    Accepted,
}
