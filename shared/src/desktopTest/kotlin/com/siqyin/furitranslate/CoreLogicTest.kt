package com.siqyin.furitranslate

import com.siqyin.furitranslate.data.prefs.RecordLists
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import com.siqyin.furitranslate.data.translate.EngineConfig
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.data.update.SemVerComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreLogicTest {

    private val indexConfig = EngineConfig(
        baseUrl = TranslationEngine.INDEX_BASE_URL,
        apiKey = "",
        formalModel = TranslationEngine.INDEX_FORMAL_MODEL,
        lightModel = TranslationEngine.INDEX_LIGHT_MODEL,
    )

    private val customConfig = EngineConfig(
        baseUrl = "https://api.example.com/v1",
        apiKey = "sk-test",
        formalModel = "my-large-model",
        lightModel = "my-small-model",
    )

    @Test
    fun indexPresetIsDetectedFromBaseUrl() {
        assertTrue(indexConfig.indexPreset)
        assertFalse(customConfig.indexPreset)
        assertTrue(indexConfig.copy(baseUrl = "https://INDEX-TRANSLATE.bilibili.com/v1/").indexPreset)
    }

    @Test
    fun endpointNormalisation() {
        assertEquals(
            "https://index-translate.bilibili.com/v1/chat/completions",
            TranslationEngine.buildEndpoint("https://index-translate.bilibili.com/v1"),
        )
        assertEquals(
            "https://index-translate.bilibili.com/v1/chat/completions",
            TranslationEngine.buildEndpoint("https://index-translate.bilibili.com/v1/"),
        )
        assertEquals(
            "https://api.example.com/v1/chat/completions",
            TranslationEngine.buildEndpoint("https://api.example.com/v1/chat/completions"),
        )
        assertNull(TranslationEngine.buildEndpoint(""))
        assertNull(TranslationEngine.buildEndpoint("api.example.com/v1"))
        assertNull(TranslationEngine.buildEndpoint("ftp://example.com/v1"))
    }

    @Test
    fun indexPresetUsesLightweightModelWithFallback() {
        assertEquals(
            listOf("Index-Translate-2B", "Index-Translate-9B"),
            TranslationEngine.modelCandidates(indexConfig, formal = false),
        )
        assertEquals(
            listOf("Index-Translate-35B-A3B", "Index-Translate-2B"),
            TranslationEngine.modelCandidates(indexConfig, formal = true),
        )
    }

    @Test
    fun customEngineUsesConfiguredModelsOnly() {
        assertEquals(listOf("my-small-model"), TranslationEngine.modelCandidates(customConfig, formal = false))
        assertEquals(listOf("my-large-model"), TranslationEngine.modelCandidates(customConfig, formal = true))
    }

    @Test
    fun thinkAndHttpErrorHelpers() {
        assertEquals("你好，世界", TranslationEngine.stripThinkTags("<think>thinking...</think>你好，世界"))
        assertEquals("HTTP 502: Bad Gateway", TranslationEngine.formatHttpError(502, "<html><head><title>Bad Gateway</title></head></html>"))
        assertEquals("HTTP 400: 请求参数或格式有误", TranslationEngine.formatHttpError(400, """{"error": {"message": "请求参数或格式有误"}}"""))
        assertTrue(TranslationEngine.shouldRetryWithFallback(503))
        assertFalse(TranslationEngine.shouldRetryWithFallback(400))
    }

    @Test
    fun semVerAndSkipRules() {
        assertTrue(SemVerComparator.isNewer("v0.3.0", "0.2.0"))
        assertFalse(SemVerComparator.isNewer("v0.2.0", "0.2.0"))
        assertFalse(SemVerComparator.shouldPrompt("v0.3.0", "0.2.0", "v0.3.0"))
        assertTrue(SemVerComparator.shouldPrompt("v0.4.0", "0.2.0", "v0.3.0"))
    }

    @Test
    fun recordListsFavoritesAndHistory() {
        val r1 = TranslationRecord("1", "hello", "你好", "en", "zh-CN", "35B", 1L)
        val r2 = TranslationRecord("2", "world", "世界", "en", "zh-CN", "35B", 2L)
        val (fav1, added1) = RecordLists.toggleFavorite(emptyList(), r1)
        assertTrue(added1)
        assertEquals(1, fav1.size)
        val (fav2, added2) = RecordLists.toggleFavorite(fav1, r1.copy(id = "other"))
        assertFalse(added2)
        assertEquals(0, fav2.size)

        val h1 = RecordLists.addHistory(listOf(r1), r2)
        assertEquals(listOf("2", "1"), h1.map { it.id })
        val h2 = RecordLists.addHistory(h1, r1.copy(id = "3"))
        assertEquals(listOf("3", "2"), h2.map { it.id })
    }
}
