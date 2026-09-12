package neth.iecal.curbox.ui.activity

import neth.iecal.curbox.data.models.LatinVocabWord
import kotlin.random.Random

internal object LatinVocabWordSelector {

    private const val NEW_WORD_INTRODUCTION_RATE = 0.15
    private const val ACTIVE_ROTATION_CAP = 20
    private val BOX_WEIGHTS = mapOf(1 to 10, 2 to 7, 3 to 5, 4 to 3, 5 to 1)

    /**
     * Picks the next word to ask about. Box 0 (never-seen) words are introduced rarely and in
     * lesson order rather than mixed uniformly into the draw, so new vocabulary trickles in
     * slowly; everything already in rotation (box 1-5) is drawn with weight decreasing as its box
     * increases, so fresh/weak words are reviewed far more often than mastered ones.
     */
    fun selectNext(
        wordBank: List<LatinVocabWord>,
        boxes: Map<Int, Int>,
        random: Random = Random.Default,
        recentlyAskedIds: Set<Int> = emptySet()
    ): LatinVocabWord {
        require(wordBank.isNotEmpty()) { "wordBank must not be empty" }

        fun boxOf(word: LatinVocabWord) = boxes[word.id] ?: 0

        val inRotationCount = wordBank.count { boxOf(it) in 1..5 }
        val newWordsByLesson = wordBank.filter { boxOf(it) == 0 }.sortedBy { it.lektionNum }

        val shouldIntroduceNew = newWordsByLesson.isNotEmpty() && (
            inRotationCount == 0 ||
                (inRotationCount < ACTIVE_ROTATION_CAP && random.nextDouble() < NEW_WORD_INTRODUCTION_RATE)
            )
        if (shouldIntroduceNew) {
            return newWordsByLesson.first()
        }

        val activeWords = wordBank.filter { boxOf(it) in 1..5 }
        val pool = activeWords.filter { it.id !in recentlyAskedIds }.ifEmpty { activeWords }

        val totalWeight = pool.sumOf { BOX_WEIGHTS[boxOf(it)] ?: 1 }
        var target = random.nextInt(totalWeight)
        for (word in pool) {
            val weight = BOX_WEIGHTS[boxOf(word)] ?: 1
            if (target < weight) return word
            target -= weight
        }
        return pool.last()
    }
}
