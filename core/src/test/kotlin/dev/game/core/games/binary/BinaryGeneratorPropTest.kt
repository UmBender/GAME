package dev.game.core.games.binary

import dev.game.core.PropConfig
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class BinaryGeneratorPropTest {
    private val game = BinaryBlitzGame()
    private val levels = Arb.int(1, game.info.maxLevel)
    private val indices = Arb.int(0, 300)

    @Test
    fun `operands fit the bits of the level for any seed level and index`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, indices) { seed, level, index ->
                val rules = BinaryBlitzGame.levelRules(level)
                val operands = 0 until (1 shl rules.bits)

                when (val question = BinaryBlitzGame.questionAt(level, seed, index)) {
                    is BinaryQuestion.Conversion -> {
                        question.value shouldBeInRange operands
                        rules.kinds.contains(QuestionKind.Convert(question.from, question.to)) shouldBe true
                    }

                    is BinaryQuestion.Operation -> {
                        question.left shouldBeInRange operands
                        if (question.op.isShift) {
                            question.right shouldBeInRange (1..BinaryBlitzGame.MAX_SHIFT)
                        } else {
                            question.right shouldBeInRange operands
                        }
                        rules.kinds.contains(QuestionKind.Operate(question.op, question.base)) shouldBe true
                    }
                }
            }
        }
    }

    @Test
    fun `canonical answer is accepted for any seed level and index`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, indices) { seed, level, index ->
                val question = BinaryBlitzGame.questionAt(level, seed, index)

                BinaryChecker.accepts(question.answer, question.answerBase, question.canonicalAnswer()) shouldBe true
            }
        }
    }

    @Test
    fun `same seed yields same question for any seed level and index`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, indices) { seed, level, index ->
                BinaryBlitzGame.questionAt(level, seed, index) shouldBe BinaryBlitzGame.questionAt(level, seed, index)
                game.generate(level, seed) shouldBe game.generate(level, seed)
                game.generate(level, seed).initialState.question shouldBe BinaryBlitzGame.questionAt(level, seed, 0)
            }
        }
    }
}
