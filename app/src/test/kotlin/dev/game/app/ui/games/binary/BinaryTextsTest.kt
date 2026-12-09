package dev.game.app.ui.games.binary

import dev.game.core.games.binary.Base
import dev.game.core.games.binary.BinaryQuestion.Conversion
import dev.game.core.games.binary.BinaryQuestion.Operation
import dev.game.core.games.binary.BitOp
import org.junit.Assert.assertEquals
import org.junit.Test

class BinaryTextsTest {
    @Test
    fun `question text writes operands in the base of the question`() {
        assertEquals("0101₂", questionText(Conversion(5, Base.BINARY, Base.DECIMAL, bits = 4)))
        assertEquals("9₁₀", questionText(Conversion(9, Base.DECIMAL, Base.BINARY, bits = 4)))
        assertEquals("0A₁₆", questionText(Conversion(10, Base.HEX, Base.DECIMAL, bits = 8)))
        assertEquals(
            "10110010 AND 01101100",
            questionText(Operation(BitOp.AND, 0b10110010, 0b01101100, Base.BINARY, bits = 8)),
        )
        assertEquals("00000001 OR 00000010", questionText(Operation(BitOp.OR, 1, 2, Base.BINARY, bits = 8)))
        assertEquals("3FA2 XOR 0FF0", questionText(Operation(BitOp.XOR, 0x3FA2, 0x0FF0, Base.HEX, bits = 16)))
        assertEquals("10110010 << 2", questionText(Operation(BitOp.SHL, 0b10110010, 2, Base.BINARY, bits = 8)))
        assertEquals("00A5 >> 3", questionText(Operation(BitOp.SHR, 0xA5, 3, Base.HEX, bits = 16)))
    }

    @Test
    fun `keys follow the answer base`() {
        assertEquals("01", keysFor(Base.BINARY).joinToString(""))
        assertEquals("0123456789", keysFor(Base.DECIMAL).joinToString(""))
        assertEquals("0123456789ABCDEF", keysFor(Base.HEX).joinToString(""))
    }

    @Test
    fun `time left rounds up to whole seconds`() {
        assertEquals("1:00", formatSeconds(secondsLeftAt(0L)))
        assertEquals("0:42", formatSeconds(secondsLeftAt(18_000L)))
        assertEquals("0:01", formatSeconds(secondsLeftAt(59_001L)))
        assertEquals("0:00", formatSeconds(secondsLeftAt(60_000L)))
        assertEquals("0:00", formatSeconds(secondsLeftAt(75_000L)))
    }
}
