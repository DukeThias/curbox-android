package neth.iecal.curbox.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LatinAnswerNormalizerTest {

    @Test
    fun normalizationIsCaseInsensitive() {
        assertEquals(LatinAnswerNormalizer.normalize("Regina"), LatinAnswerNormalizer.normalize("regina"))
    }

    @Test
    fun macronsAreStripped() {
        assertEquals("regina", LatinAnswerNormalizer.normalize("rēgīna"))
    }

    @Test
    fun umlautsAndEszettAreTransliterated() {
        assertEquals("sei gegrusst", LatinAnswerNormalizer.normalize("sei gegrüßt!"))
    }

    @Test
    fun punctuationIsStrippedAndWhitespaceCollapsed() {
        assertEquals(
            "wegfuhren wegbringen verschleppen",
            LatinAnswerNormalizer.normalize("wegführen; (weg)bringen; verschleppen")
        )
    }

    @Test
    fun rawAndPreNormalizedDatasetVariantsConvergeDespiteDoubleSpaceArtifacts() {
        // The bundled asset's antworten_ascii sometimes has double spaces left over from stripping
        // an ellipsis (e.g. "von … her" -> "von  her"). normalize() must collapse those too so a
        // naturally single-spaced user answer still matches.
        assertEquals(
            LatinAnswerNormalizer.normalize("von her"),
            LatinAnswerNormalizer.normalize("von  her")
        )
    }

    @Test
    fun leadingGermanArticleIsStripped() {
        assertEquals(
            LatinAnswerNormalizer.normalize("Enthaltsamkeit"),
            LatinAnswerNormalizer.normalize("die Enthaltsamkeit")
        )
    }

    @Test
    fun matchesAcceptsAnyVariantAfterNormalization() {
        assertTrue(LatinAnswerNormalizer.matches("Königin", listOf("konigin")))
        assertTrue(LatinAnswerNormalizer.matches("  KÖNIGIN  ", listOf("konigin")))
    }

    @Test
    fun matchesRejectsUnrelatedWords() {
        assertFalse(LatinAnswerNormalizer.matches("sklavin", listOf("konigin")))
    }

    @Test
    fun matchesRejectsBlankInput() {
        assertFalse(LatinAnswerNormalizer.matches("   ", listOf("konigin")))
    }
}
