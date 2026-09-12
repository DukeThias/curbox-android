package neth.iecal.curbox.ui.activity

import neth.iecal.curbox.data.models.LatinVocabWord
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LatinVocabDistractorSelectorTest {

    private fun word(
        id: Int,
        wortart: String = "Verb",
        konjugation: String? = "1",
        deklination: String? = null
    ) = LatinVocabWord(
        id = id,
        latein = "word$id",
        lemma = "word$id",
        antwortenAscii = listOf("word$id"),
        lektionNum = id,
        wortart = wortart,
        konjugation = konjugation,
        deklination = deklination
    )

    @Test
    fun strictPoolPreferredWhenLargeEnough() {
        val correct = word(1, konjugation = "1")
        val sameConjugation = (2..6).map { word(it, konjugation = "1") }
        val otherConjugation = listOf(word(7, konjugation = "2"), word(8, konjugation = "3"))
        val bank = listOf(correct) + sameConjugation + otherConjugation

        val distractors = LatinVocabDistractorSelector.pickDistractors(correct, bank, count = 3, random = Random(1))

        assertEquals(3, distractors.size)
        assertEquals(3, distractors.distinctBy { it.id }.size)
        distractors.forEach {
            assertEquals("1", it.konjugation)
            assertTrue(it.id != correct.id)
        }
    }

    @Test
    fun fallsBackToSameWortartWhenStrictPoolTooSmall() {
        val correct = word(1, konjugation = "1")
        val strictMatch = word(2, konjugation = "1")
        val sameWortartOnly = listOf(word(3, konjugation = "2"), word(4, konjugation = "3"))
        val otherWortart = listOf(word(5, wortart = "Nomen", konjugation = null, deklination = "1"))
        val bank = listOf(correct, strictMatch) + sameWortartOnly + otherWortart

        val distractors = LatinVocabDistractorSelector.pickDistractors(correct, bank, count = 3, random = Random(2))

        assertEquals(3, distractors.size)
        assertEquals(3, distractors.distinctBy { it.id }.size)
        distractors.forEach {
            assertEquals("Verb", it.wortart)
            assertTrue(it.id != correct.id)
        }
    }

    @Test
    fun finalFallbackFillsFromWholeBankWhenNeeded() {
        val correct = word(1, konjugation = "1")
        val onlySameWortart = word(2, konjugation = "1")
        val otherWortart = listOf(
            word(3, wortart = "Nomen", konjugation = null, deklination = "1"),
            word(4, wortart = "Nomen", konjugation = null, deklination = "2")
        )
        val bank = listOf(correct, onlySameWortart) + otherWortart

        val distractors = LatinVocabDistractorSelector.pickDistractors(correct, bank, count = 3, random = Random(3))

        assertEquals(3, distractors.size)
        assertEquals(3, distractors.distinctBy { it.id }.size)
        assertFalse(distractors.any { it.id == correct.id })
    }

    @Test
    fun degenerateSmallBankReturnsAsManyAsAvailableWithoutCrashing() {
        val correct = word(1)
        val onlyOther = word(2)
        val bank = listOf(correct, onlyOther)

        val distractors = LatinVocabDistractorSelector.pickDistractors(correct, bank, count = 3, random = Random(4))

        assertEquals(1, distractors.size)
        assertEquals(onlyOther.id, distractors.first().id)
    }
}
