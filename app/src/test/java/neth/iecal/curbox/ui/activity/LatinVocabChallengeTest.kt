package neth.iecal.curbox.ui.activity

import neth.iecal.curbox.data.models.LatinVocabWord
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class LatinVocabChallengeTest {

    private fun word(
        id: Int,
        lemma: String,
        wortart: String = "Verb",
        deklination: String? = null,
        konjugation: String? = "1",
        answers: List<String> = listOf(lemma.lowercase()),
        lektionNum: Int = id
    ) = LatinVocabWord(
        id = id,
        latein = lemma,
        lemma = lemma,
        antwortenAscii = answers,
        lektionNum = lektionNum,
        wortart = wortart,
        deklination = deklination,
        konjugation = konjugation
    )

    @Test
    fun freshWordStartsInConfirmPhaseAndAcknowledgeMovesToBoxOne() {
        val bank = listOf(word(1, "amare", answers = listOf("lieben")))
        val challenge = LatinVocabChallenge(bank, emptyMap(), Random(1), requiredAnswers = 3)

        assertEquals(LatinVocabPhase.CONFIRM, challenge.currentQuestion.phase)

        val result = challenge.acknowledge()

        assertTrue(result.wasCorrect)
        assertEquals(1, result.newBoxForWord)
        assertEquals(1, result.solvedCount)
        assertFalse(result.isComplete)
    }

    @Test
    fun correctMultipleChoiceAnswerIncrementsBoxAndSolvedCount() {
        val bank = listOf(word(1, "amare", answers = listOf("lieben")))
        val challenge = LatinVocabChallenge(bank, mapOf(1 to 2), Random(2), requiredAnswers = 3)

        assertEquals(LatinVocabPhase.MULTIPLE_CHOICE, challenge.currentQuestion.phase)
        val result = challenge.submitChoice(1)

        assertTrue(result.wasCorrect)
        assertEquals(3, result.newBoxForWord)
        assertEquals(1, result.solvedCount)
    }

    @Test
    fun incorrectMultipleChoiceAnswerDecrementsBoxButNeverBelowOne() {
        val bank = listOf(word(1, "amare", answers = listOf("lieben")))
        val challenge = LatinVocabChallenge(bank, mapOf(1 to 1), Random(3), requiredAnswers = 3)

        val result = challenge.submitChoice(-1)

        assertFalse(result.wasCorrect)
        assertEquals(1, result.newBoxForWord)
        assertEquals(0, result.solvedCount)
    }

    @Test
    fun correctAnswerNeverPushesBoxAboveFive() {
        val bank = listOf(word(1, "amare", answers = listOf("lieben")))
        val challenge = LatinVocabChallenge(bank, mapOf(1 to 5), Random(4), requiredAnswers = 3)

        assertEquals(LatinVocabPhase.FREE_TEXT, challenge.currentQuestion.phase)
        val result = challenge.submitText("lieben")

        assertTrue(result.wasCorrect)
        assertEquals(5, result.newBoxForWord)
    }

    @Test
    fun freeTextAnswerMatchesThroughNormalizer() {
        val bank = listOf(
            word(1, "regina", wortart = "Nomen", konjugation = null, deklination = "1", answers = listOf("konigin"))
        )
        val challenge = LatinVocabChallenge(bank, mapOf(1 to 4), Random(5), requiredAnswers = 3)

        val result = challenge.submitText("Königin")

        assertTrue(result.wasCorrect)
    }

    @Test
    fun freeTextWrongAnswerIsRejected() {
        val bank = listOf(
            word(1, "regina", wortart = "Nomen", konjugation = null, deklination = "1", answers = listOf("konigin"))
        )
        val challenge = LatinVocabChallenge(bank, mapOf(1 to 4), Random(6), requiredAnswers = 3)

        val result = challenge.submitText("sklavin")

        assertFalse(result.wasCorrect)
        assertEquals(3, result.newBoxForWord)
    }

    @Test
    fun challengeCompletesExactlyAtRequiredCorrectAnswers() {
        val bank = listOf(word(1, "amare", answers = listOf("lieben")))
        val challenge = LatinVocabChallenge(bank, mapOf(1 to 1), Random(7), requiredAnswers = 3)

        repeat(2) {
            assertFalse(challenge.submitChoice(1).isComplete)
        }
        assertTrue(challenge.submitChoice(1).isComplete)
    }

    @Test
    fun submittingThroughTheWrongPhaseMethodIsRejected() {
        val bank = listOf(word(1, "amare", answers = listOf("lieben")))
        val challenge = LatinVocabChallenge(bank, emptyMap(), Random(8), requiredAnswers = 3)

        try {
            challenge.submitChoice(1)
            fail("expected IllegalStateException because the current phase is CONFIRM")
        } catch (expected: IllegalStateException) {
            // currentQuestion.phase is CONFIRM, submitChoice() is only valid for MULTIPLE_CHOICE
        }
    }
}
