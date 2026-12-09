package dev.game.core.flash

/** What is shown while memorizing (ADR-T04-1). */
sealed interface Exposure {
    /** The whole state, as item 0, for [millis] or, when null, until the first input. */
    data class Whole(
        val millis: Long? = null,
    ) : Exposure {
        init {
            require(millis == null || millis > 0) { "exposure must last more than 0 ms: $millis" }
        }
    }

    /** [count] items one at a time, each lit [onMillis] and then dark [gapMillis]; no gap after the last. */
    data class Sequence(
        val count: Int,
        val onMillis: Long,
        val gapMillis: Long = 0L,
    ) : Exposure {
        init {
            require(count >= 1) { "a sequence shows at least 1 item: $count" }
            require(onMillis > 0) { "an item must stay lit more than 0 ms: $onMillis" }
            require(gapMillis >= 0) { "the gap between items cannot be negative: $gapMillis" }
        }
    }
}

/**
 * How a memory game's phases run: the [exposure] to memorize, whether the
 * first input ends memorizing ([endsOnInput]) and how long the optional
 * transform phase lasts (0 skips it).
 */
data class FlashConfig(
    val exposure: Exposure,
    val endsOnInput: Boolean = false,
    val transformMillis: Long = 0L,
) {
    init {
        require(transformMillis >= 0) { "transform cannot last a negative time: $transformMillis" }
        require(endsOnInput || exposure != Exposure.Whole(millis = null)) {
            "an untimed exposure must end on input"
        }
    }
}
