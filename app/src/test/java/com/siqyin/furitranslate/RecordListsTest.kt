package com.siqyin.furitranslate

import com.siqyin.furitranslate.data.prefs.RecordLists
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordListsTest {

    private fun record(
        id: String,
        source: String = "hello",
        translated: String = "你好",
        src: String = "auto",
        dst: String = "zh-CN",
        ts: Long = 1L,
    ) = TranslationRecord(id, source, translated, src, dst, "Index-Translate-35B-A3B", ts)

    @Test
    fun toggleFavoriteAddsThenRemovesSamePair() {
        val a = record("1")
        val (afterAdd, added) = RecordLists.toggleFavorite(emptyList(), a)
        assertTrue(added)
        assertEquals(1, afterAdd.size)

        // Same content but a different id must still be treated as the same pair.
        val duplicate = record("2", ts = 99L)
        val (afterRemove, addedAgain) = RecordLists.toggleFavorite(afterAdd, duplicate)
        assertFalse(addedAgain)
        assertTrue(afterRemove.isEmpty())
    }

    @Test
    fun toggleFavoriteKeepsDistinctPairs() {
        val a = record("1", source = "hello")
        val b = record("2", source = "world", translated = "世界")
        val (list, _) = RecordLists.toggleFavorite(emptyList(), a)
        val (list2, added) = RecordLists.toggleFavorite(list, b)
        assertTrue(added)
        assertEquals(listOf("2", "1"), list2.map { it.id })
    }

    @Test
    fun removeFavoriteOnlyRemovesMatchingId() {
        val list = listOf(record("1"), record("2", source = "other", translated = "其他"))
        assertEquals(listOf("2"), RecordLists.removeFavorite(list, "1").map { it.id })
        assertEquals(list.size, RecordLists.removeFavorite(list, "missing").size)
    }

    @Test
    fun historyDeduplicatesSameTranslationAndKeepsNewestFirst() {
        val first = record("1", ts = 10L)
        val second = record("2", source = "good morning", translated = "早上好", ts = 20L)
        val again = record("3", ts = 30L)
        val history = RecordLists.addHistory(RecordLists.addHistory(listOf(first), second), again)
        assertEquals(listOf("3", "2"), history.map { it.id })
        assertEquals(30L, history.first().timestamp)
    }

    @Test
    fun historyReplacesSameSourceForSameLanguagePair() {
        val old = record("1", translated = "你好", ts = 10L)
        val updated = record("2", translated = "您好", ts = 20L)
        val history = RecordLists.addHistory(listOf(old), updated)
        assertEquals(listOf("2"), history.map { it.id })
    }

    @Test
    fun historyIsCapped() {
        var history = emptyList<TranslationRecord>()
        repeat(RecordLists.MAX_HISTORY + 5) { index ->
            history = RecordLists.addHistory(history, record("id$index", source = "text $index", translated = "文本 $index", ts = index.toLong()))
        }
        assertEquals(RecordLists.MAX_HISTORY, history.size)
        assertEquals("id${RecordLists.MAX_HISTORY + 4}", history.first().id)
    }

    @Test
    fun removeHistoryAndClear() {
        val list = listOf(record("1"), record("2", source = "other", translated = "其他"))
        assertEquals(listOf("2"), RecordLists.removeHistory(list, "1").map { it.id })
    }
}
