package neth.iecal.curbox.utils

import neth.iecal.curbox.data.models.AppBlockerWarningScreenConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestrictionComparatorLatinVocabTest {
    private val base = AppBlockerWarningScreenConfig()

    @Test
    fun enablingLatinVocabIsStricter() {
        assertTrue(
            RestrictionComparator.warningConfig(
                base,
                base.copy(isLatinVocabRequirementEnabled = true)
            )
        )
    }

    @Test
    fun disablingLatinVocabIsWeaker() {
        val old = base.copy(isLatinVocabRequirementEnabled = true)

        assertFalse(
            RestrictionComparator.warningConfig(
                old,
                old.copy(isLatinVocabRequirementEnabled = false)
            )
        )
    }

    @Test
    fun increasingQuestionCountIsStricter() {
        val old = base.copy(
            isLatinVocabRequirementEnabled = true,
            latinVocabQuestionCount = 3
        )

        assertTrue(
            RestrictionComparator.warningConfig(
                old,
                old.copy(latinVocabQuestionCount = 5)
            )
        )
    }

    @Test
    fun decreasingQuestionCountIsWeaker() {
        val old = base.copy(
            isLatinVocabRequirementEnabled = true,
            latinVocabQuestionCount = 5
        )

        assertFalse(
            RestrictionComparator.warningConfig(
                old,
                old.copy(latinVocabQuestionCount = 3)
            )
        )
    }
}
