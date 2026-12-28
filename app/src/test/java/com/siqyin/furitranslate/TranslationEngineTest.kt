package com.siqyin.furitranslate

import com.siqyin.furitranslate.data.translate.EngineConfig
import com.siqyin.furitranslate.data.translate.TranslationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationEngineTest {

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
    fun blankLightModelFallsBackToFormalModel() {
        val cfg = customConfig.copy(lightModel = "")
        assertEquals(listOf("my-large-model"), TranslationEngine.modelCandidates(cfg, formal = false))
        assertTrue(TranslationEngine.modelCandidates(customConfig.copy(formalModel = "", lightModel = ""), formal = true).isEmpty())
    }

    @Test
    fun transientErrorsAreRetriedWithFallback() {
        for (code in listOf(404, 408, 429, 500, 502, 503, 504)) {
            assertTrue("code $code", TranslationEngine.shouldRetryWithFallback(code))
        }
        assertFalse(TranslationEngine.shouldRetryWithFallback(400))
        assertFalse(TranslationEngine.shouldRetryWithFallback(401))
        assertFalse(TranslationEngine.shouldRetryWithFallback(403))
    }

    @Test
    fun thinkBlocksAreStripped() {
        assertEquals("你好，世界", TranslationEngine.stripThinkTags("<think>thinking...</think>你好，世界"))
        assertEquals("你好", TranslationEngine.stripThinkTags("reasoning here</think>你好"))
        assertEquals("plain", TranslationEngine.stripThinkTags("plain"))
    }

    @Test
    fun httpErrorsAreHumanReadable() {
        assertEquals("HTTP 500", TranslationEngine.formatHttpError(500, ""))
        assertEquals(
            "HTTP 502: Bad Gateway",
            TranslationEngine.formatHttpError(502, "<html><head><title>Bad Gateway</title></head><body>...</body></html>"),
        )
        assertEquals(
            "HTTP 400: 请求参数或格式有误",
            TranslationEngine.formatHttpError(400, """{"error": {"message": "请求参数或格式有误", "type": "invalid_request"}}"""),
        )
        assertEquals("HTTP 503: Service Unavailable", TranslationEngine.formatHttpError(503, "Service   Unavailable"))
    }
}
