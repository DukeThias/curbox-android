package neth.iecal.curbox.utils

import java.text.Normalizer

object LatinAnswerNormalizer {

    private val COMBINING_MARKS = Regex("\\p{Mn}+")
    private val NON_LETTER_OR_DIGIT = Regex("[^\\p{L}\\p{Nd}\\s]")
    private val WHITESPACE_RUN = Regex("\\s+")
    private val LEADING_ARTICLE = Regex(
        "^(der|die|das|den|dem|des|ein|eine|einen|einem|einer|eines)\\s+"
    )

    /**
     * Normalizes a translation answer (Latin word's German meaning) so that user-typed free-text
     * input can be compared against the dataset's `antworten_ascii` variants regardless of case,
     * macrons/umlauts, punctuation, leading articles, or incidental whitespace differences.
     */
    fun normalize(input: String): String {
        var value = input.trim().lowercase()
        value = value.replace("ß", "ss")
        value = Normalizer.normalize(value, Normalizer.Form.NFD)
        value = COMBINING_MARKS.replace(value, "")
        value = NON_LETTER_OR_DIGIT.replace(value, "")
        value = WHITESPACE_RUN.replace(value, " ").trim()
        value = LEADING_ARTICLE.replace(value, "")
        return value
    }

    fun matches(input: String, acceptedAnswers: List<String>): Boolean {
        val normalizedInput = normalize(input)
        if (normalizedInput.isEmpty()) return false
        return acceptedAnswers.any { normalize(it) == normalizedInput }
    }
}
