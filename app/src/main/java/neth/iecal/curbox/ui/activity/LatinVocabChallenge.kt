package neth.iecal.curbox.ui.activity

import neth.iecal.curbox.data.models.LatinVocabWord
import neth.iecal.curbox.utils.LatinAnswerNormalizer
import kotlin.random.Random

internal enum class LatinVocabPhase { CONFIRM, MULTIPLE_CHOICE, FREE_TEXT }

internal data class LatinVocabQuestion(
    val word: LatinVocabWord,
    val phase: LatinVocabPhase,
    val choices: List<LatinVocabWord> = emptyList()
)

internal data class LatinVocabResult(
    val wasCorrect: Boolean,
    val isComplete: Boolean,
    val solvedCount: Int,
    val newBoxForWord: Int
)

/**
 * Leitner-box vocabulary challenge. Box 0 (never seen) is a no-fail introduction, box 1-3 is
 * multiple choice, box 4-5 is free-text Latin-to-German translation. Holds only in-memory state
 * (a working copy of [progress]) — persisting the resulting box changes is the caller's job.
 */
internal class LatinVocabChallenge(
    private val wordBank: List<LatinVocabWord>,
    progress: Map<Int, Int>,
    private val random: Random = Random.Default,
    val requiredAnswers: Int = DEFAULT_REQUIRED_ANSWERS
) {
    private val boxes = progress.toMutableMap()
    private val askedIds = mutableSetOf<Int>()

    var solvedCount: Int = 0
        private set

    var currentQuestion: LatinVocabQuestion = buildNextQuestion()
        private set

    fun acknowledge(): LatinVocabResult {
        check(currentQuestion.phase == LatinVocabPhase.CONFIRM) {
            "acknowledge() is only valid during the CONFIRM phase"
        }
        return applyAnswer(wasCorrect = true)
    }

    fun submitChoice(selectedWordId: Int): LatinVocabResult {
        check(currentQuestion.phase == LatinVocabPhase.MULTIPLE_CHOICE) {
            "submitChoice() is only valid during the MULTIPLE_CHOICE phase"
        }
        return applyAnswer(wasCorrect = selectedWordId == currentQuestion.word.id)
    }

    fun submitText(raw: String): LatinVocabResult {
        check(currentQuestion.phase == LatinVocabPhase.FREE_TEXT) {
            "submitText() is only valid during the FREE_TEXT phase"
        }
        val wasCorrect = LatinAnswerNormalizer.matches(raw, currentQuestion.word.antwortenAscii)
        return applyAnswer(wasCorrect)
    }

    private fun applyAnswer(wasCorrect: Boolean): LatinVocabResult {
        val word = currentQuestion.word
        val currentBox = boxes[word.id] ?: 0
        val newBox = if (wasCorrect) {
            (currentBox + 1).coerceAtMost(MAX_BOX)
        } else {
            (currentBox - 1).coerceAtLeast(MIN_REVIEW_BOX)
        }
        boxes[word.id] = newBox
        if (wasCorrect) solvedCount++

        val isComplete = solvedCount >= requiredAnswers
        if (!isComplete) {
            currentQuestion = buildNextQuestion()
        }

        return LatinVocabResult(
            wasCorrect = wasCorrect,
            isComplete = isComplete,
            solvedCount = solvedCount,
            newBoxForWord = newBox
        )
    }

    private fun buildNextQuestion(): LatinVocabQuestion {
        val word = LatinVocabWordSelector.selectNext(wordBank, boxes, random, askedIds)
        askedIds.add(word.id)
        val phase = phaseForBox(boxes[word.id] ?: 0)
        val choices = if (phase == LatinVocabPhase.MULTIPLE_CHOICE) {
            val distractors = LatinVocabDistractorSelector.pickDistractors(
                word,
                wordBank,
                MULTIPLE_CHOICE_OPTION_COUNT - 1,
                random
            )
            (distractors + word).shuffled(random)
        } else {
            emptyList()
        }
        return LatinVocabQuestion(word, phase, choices)
    }

    private fun phaseForBox(box: Int): LatinVocabPhase = when {
        box <= 0 -> LatinVocabPhase.CONFIRM
        box <= 3 -> LatinVocabPhase.MULTIPLE_CHOICE
        else -> LatinVocabPhase.FREE_TEXT
    }

    companion object {
        const val DEFAULT_REQUIRED_ANSWERS = 5
        const val MULTIPLE_CHOICE_OPTION_COUNT = 4
        private const val MAX_BOX = 5
        private const val MIN_REVIEW_BOX = 1
    }
}
