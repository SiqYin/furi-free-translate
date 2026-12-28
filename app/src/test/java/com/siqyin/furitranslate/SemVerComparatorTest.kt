package com.siqyin.furitranslate

import com.siqyin.furitranslate.data.update.SemVerComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerComparatorTest {

    @Test
    fun parseStripsPrefixAndSuffix() {
        assertEquals(listOf(0, 1, 0), SemVerComparator.parse("v0.1.0"))
        assertEquals(listOf(1, 2, 7), SemVerComparator.parse("V1.2.7-beta.1+build5"))
        assertEquals(listOf(2), SemVerComparator.parse("2"))
        assertTrue(SemVerComparator.parse("nightly").isEmpty())
    }

    @Test
    fun newerVersionDetection() {
        assertTrue(SemVerComparator.isNewer("v0.2.0", "0.1.0"))
        assertTrue(SemVerComparator.isNewer("0.1.1", "0.1.0"))
        assertTrue(SemVerComparator.isNewer("v1.0.0", "0.9.9"))
        assertTrue(SemVerComparator.isNewer("v0.1.0.1", "0.1.0"))
        assertFalse(SemVerComparator.isNewer("v0.1.0", "0.1.0"))
        assertFalse(SemVerComparator.isNewer("0.0.9", "0.1.0"))
        assertFalse(SemVerComparator.isNewer("", "0.1.0"))
    }

    @Test
    fun promptWhenNoVersionWasSkipped() {
        assertTrue(SemVerComparator.shouldPrompt("v0.2.0", "0.1.0", ""))
        assertFalse(SemVerComparator.shouldPrompt("v0.1.0", "0.1.0", ""))
    }

    @Test
    fun skippedVersionStaysSilentButNewerVersionsPromptAgain() {
        // User pressed "暂不更新" on v0.2.0
        val skipped = "v0.2.0"
        assertFalse(SemVerComparator.shouldPrompt("v0.2.0", "0.1.0", skipped))
        assertFalse(SemVerComparator.shouldPrompt("0.2.0", "0.1.0", skipped))
        // A newer release must prompt again
        assertTrue(SemVerComparator.shouldPrompt("v0.2.1", "0.1.0", skipped))
        assertTrue(SemVerComparator.shouldPrompt("v0.3.0", "0.1.0", skipped))
        // After updating to the skipped version it is no longer newer anyway
        assertFalse(SemVerComparator.shouldPrompt("v0.2.0", "0.2.0", skipped))
    }
}
