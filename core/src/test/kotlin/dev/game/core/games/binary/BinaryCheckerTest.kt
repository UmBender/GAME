package dev.game.core.games.binary

import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BinaryCheckerTest {
    private data class Case(
        val answer: Int,
        val base: Base,
        val text: String,
    )

    @Test
    fun `checker accepts the answer in the asked base`() {
        val accepted =
            listOf(
                Case(5, Base.BINARY, "101"),
                Case(5, Base.BINARY, "0101"),
                Case(5, Base.BINARY, "00000101"),
                Case(0, Base.BINARY, "0"),
                Case(0, Base.BINARY, "000"),
                Case(255, Base.HEX, "FF"),
                Case(255, Base.HEX, "ff"),
                Case(255, Base.HEX, "fF"),
                Case(10, Base.HEX, "0A"),
                Case(7, Base.DECIMAL, "7"),
                Case(7, Base.DECIMAL, "007"),
                Case(0, Base.DECIMAL, "0"),
                Case(65_535, Base.HEX, "FFFF"),
                Case(2_040, Base.BINARY, "11111111000"),
            )

        accepted.forEach { (answer, base, text) ->
            withClue("$text for $answer in $base") { BinaryChecker.accepts(answer, base, text) shouldBe true }
        }
    }

    @Test
    fun `checker rejects near misses and the wrong base`() {
        val rejected =
            listOf(
                // decimal in place of binary, and binary in place of decimal
                Case(5, Base.BINARY, "5"),
                Case(5, Base.DECIMAL, "101"),
                // hexadecimal in place of decimal, and decimal in place of hexadecimal
                Case(255, Base.DECIMAL, "FF"),
                Case(255, Base.HEX, "255"),
                // one off
                Case(5, Base.BINARY, "100"),
                Case(5, Base.BINARY, "110"),
                Case(7, Base.DECIMAL, "8"),
                Case(255, Base.HEX, "FE"),
                // signs, prefixes, spaces and nothing
                Case(5, Base.BINARY, "+101"),
                Case(31, Base.HEX, "0x1F"),
                Case(5, Base.BINARY, " 101"),
                Case(5, Base.BINARY, "101 "),
                Case(0, Base.DECIMAL, ""),
                Case(0, Base.DECIMAL, "-0"),
                // a prefix of the answer is not the answer yet
                Case(13, Base.DECIMAL, "1"),
            )

        rejected.forEach { (answer, base, text) ->
            withClue("$text for $answer in $base") { BinaryChecker.accepts(answer, base, text) shouldBe false }
        }
    }

    @Test
    fun `base writes a value padded and in capitals`() {
        Base.BINARY.format(5) shouldBe "101"
        Base.BINARY.format(5, digits = 8) shouldBe "00000101"
        Base.HEX.format(255) shouldBe "FF"
        Base.HEX.format(10, digits = 4) shouldBe "000A"
        Base.DECIMAL.format(42) shouldBe "42"
        Base.DECIMAL.format(0) shouldBe "0"
    }
}
