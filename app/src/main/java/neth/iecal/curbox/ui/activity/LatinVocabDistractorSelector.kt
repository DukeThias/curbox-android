package neth.iecal.curbox.ui.activity

import neth.iecal.curbox.data.models.LatinVocabWord
import kotlin.random.Random

internal object LatinVocabDistractorSelector {

    /**
     * Picks [count] plausible wrong answers for [correct] out of [wordBank]. Prefers words of the
     * same `wortart` sharing the same declension/conjugation class (real grammatical confusions),
     * falling back to same-`wortart`-only and finally to the whole bank so a result of exactly
     * [count] distinct words is always returned as long as the bank is large enough.
     */
    fun pickDistractors(
        correct: LatinVocabWord,
        wordBank: List<LatinVocabWord>,
        count: Int = 3,
        random: Random = Random.Default
    ): List<LatinVocabWord> {
        val chosen = LinkedHashSet<Int>()
        val result = mutableListOf<LatinVocabWord>()

        fun takeFrom(pool: List<LatinVocabWord>) {
            if (result.size >= count) return
            val candidates = pool.filter { it.id != correct.id && it.id !in chosen }.shuffled(random)
            for (candidate in candidates) {
                if (result.size >= count) break
                result.add(candidate)
                chosen.add(candidate.id)
            }
        }

        val strictPool = wordBank.filter { candidate ->
            candidate.wortart == correct.wortart &&
                candidate.id != correct.id &&
                ((correct.deklination != null && candidate.deklination == correct.deklination) ||
                    (correct.konjugation != null && candidate.konjugation == correct.konjugation))
        }
        takeFrom(strictPool)

        val sameWortartPool = wordBank.filter { it.wortart == correct.wortart }
        takeFrom(sameWortartPool)

        takeFrom(wordBank)

        return result
    }
}
