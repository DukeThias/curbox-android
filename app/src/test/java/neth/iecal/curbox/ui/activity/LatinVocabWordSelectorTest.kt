package neth.iecal.curbox.ui.activity

import neth.iecal.curbox.data.models.LatinVocabWord
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LatinVocabWordSelectorTest {

    private fun word(id: Int, lektionNum: Int = id) = LatinVocabWord(
        id = id,
        latein = "word$id",
        lemma = "word$id",
        antwortenAscii = listOf("word$id"),
        lektionNum = lektionNum,
        wortart = "Verb"
    )

    @Test
    fun lowBoxWordsAreDrawnMoreOftenThanHighBoxWords() {
        val low = word(1)
        val high = word(2)
        val bank = listOf(low, high)
        val boxes = mapOf(1 to 1, 2 to 5)
        val random = Random(42)

        var lowCount = 0
        var highCount = 0
        repeat(2000) {
            when (LatinVocabWordSelector.selectNext(bank, boxes, random).id) {
                1 -> lowCount++
                2 -> highCount++
            }
        }

        assertTrue("expected box-1 word to be drawn far more than box-5 word, got $lowCount vs $highCount", lowCount > highCount * 3)
    }

    @Test
    fun newWordIntroductionIsThrottledAndFollowsLessonOrder() {
        val activeWord = word(id = 10, lektionNum = 100)
        val newWords = (1..9).map { word(id = it, lektionNum = it) }
        val bank = newWords + activeWord
        val boxes = mapOf(10 to 1)
        val random = Random(7)

        var lowestNewWordCount = 0
        var otherNewWordCount = 0
        var activeWordCount = 0
        repeat(3000) {
            when (val id = LatinVocabWordSelector.selectNext(bank, boxes, random).id) {
                1 -> lowestNewWordCount++
                10 -> activeWordCount++
                else -> if (id in 2..9) otherNewWordCount++
            }
        }

        assertEquals("only the lowest-lektion new word should ever be introduced", 0, otherNewWordCount)
        assertTrue(
            "expected roughly 15% new-word introductions, got $lowestNewWordCount/3000",
            lowestNewWordCount in 200..700
        )
        assertTrue(activeWordCount > lowestNewWordCount)
    }

    @Test
    fun firstEverQuestionIntroducesLowestLessonWordDeterministically() {
        val bank = listOf(word(id = 5, lektionNum = 50), word(id = 1, lektionNum = 1), word(id = 3, lektionNum = 20))

        val selected = LatinVocabWordSelector.selectNext(bank, emptyMap(), Random(99))

        assertEquals(1, selected.id)
    }

    @Test
    fun recentlyAskedWordsAreExcludedWhenPoolAllowsIt() {
        val bank = listOf(word(1), word(2))
        val boxes = mapOf(1 to 2, 2 to 2)
        val random = Random(5)

        repeat(50) {
            val selected = LatinVocabWordSelector.selectNext(bank, boxes, random, recentlyAskedIds = setOf(1))
            assertEquals(2, selected.id)
        }
    }
}
