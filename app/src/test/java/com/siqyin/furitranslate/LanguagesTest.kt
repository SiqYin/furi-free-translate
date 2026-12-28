package com.siqyin.furitranslate

import com.siqyin.furitranslate.core.Languages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LanguagesTest {

    @Test
    fun defaultTargetFollowsDeviceLanguage() {
        assertEquals("en", Languages.defaultTargetFor("zh"))
        assertEquals("en", Languages.defaultTargetFor("zh-CN"))
        assertEquals("en", Languages.defaultTargetFor("zh-Hant-TW"))
        assertEquals("zh-CN", Languages.defaultTargetFor("en"))
        assertEquals("zh-CN", Languages.defaultTargetFor("ja"))
        assertEquals("zh-CN", Languages.defaultTargetFor("de"))
    }

    @Test
    fun swapWithExplicitInputSwapsBothSides() {
        assertEquals("en" to "zh-CN", Languages.swap("zh-CN", "en"))
        assertEquals("ja" to "zh-CN", Languages.swap("zh-CN", "ja"))
    }

    @Test
    fun swapWithAutoPromotesOutputToInput() {
        assertEquals("en" to "zh-CN", Languages.swap("auto", "en"))
        assertEquals("zh-TW" to "en", Languages.swap("auto", "zh-TW"))
        assertEquals("yue" to "en", Languages.swap("auto", "yue"))
        assertEquals("ja" to "zh-CN", Languages.swap("auto", "ja"))
    }

    @Test
    fun selectOutputSwapsWhenCollidingWithExplicitInput() {
        assertEquals("en" to "zh-CN", Languages.selectOutput("zh-CN", "en", "zh-CN"))
        assertEquals("auto" to "ja", Languages.selectOutput("auto", "en", "ja"))
        assertEquals("zh-CN" to "fr", Languages.selectOutput("zh-CN", "en", "fr"))
    }

    @Test
    fun selectInputSwapsWhenCollidingWithOutput() {
        assertEquals("en" to "ja", Languages.selectInput("ja", "en", "en"))
        assertEquals("zh-CN" to "en", Languages.selectInput("auto", "zh-CN", "zh-CN"))
        assertEquals("en" to "zh-CN", Languages.selectInput("auto", "en", "en"))
        assertEquals("auto" to "en", Languages.selectInput("zh-CN", "en", "auto"))
        assertEquals("fr" to "en", Languages.selectInput("zh-CN", "en", "fr"))
    }

    @Test
    fun languageCatalogHasUniqueCodesAndCoreLanguages() {
        val codes = Languages.ALL.map { it.code }
        assertEquals(codes.size, codes.toSet().size)
        for (code in listOf("zh-CN", "zh-TW", "en", "ja", "ko", "fr", "de", "es", "ru", "ar")) {
            assertNotNull("missing $code", Languages.byCode(code))
        }
        assertNull(Languages.byCode("auto"))
        assertNull(Languages.byCode(null))
    }

    @Test
    fun detectJapaneseKoreanAndChineseVariants() {
        assertEquals("ja", Languages.detect("こんにちは世界")?.code)
        assertEquals("ko", Languages.detect("안녕하세요 세계")?.code)
        assertEquals("zh-CN", Languages.detect("今天天气不错，我们去公园散步吧。")?.code)
        assertEquals("zh-TW", Languages.detect("今天天氣不錯，我們去公園散步吧。")?.code)
    }

    @Test
    fun detectNonLatinScripts() {
        assertEquals("ru", Languages.detect("Привет, мир")?.code)
        assertEquals("uk", Languages.detect("Привіт, світе")?.code)
        assertEquals("ar", Languages.detect("مرحبا بالعالم")?.code)
        assertEquals("fa", Languages.detect("سلام دنیا چطور هستید")?.code)
        assertEquals("he", Languages.detect("שלום עולם")?.code)
        assertEquals("th", Languages.detect("สวัสดีชาวโลก")?.code)
        assertEquals("hi", Languages.detect("नमस्ते दुनिया")?.code)
        assertEquals("el", Languages.detect("Γεια σου κόσμε")?.code)
    }

    @Test
    fun detectLatinLanguages() {
        assertEquals("en", Languages.detect("Hello, how are you today? The weather is nice.")?.code)
        assertEquals("fr", Languages.detect("Bonjour, comment allez-vous aujourd'hui ?")?.code)
        assertEquals("de", Languages.detect("Hallo, wie geht es dir? Ich bin müde.")?.code)
        assertEquals("es", Languages.detect("Hola, ¿cómo estás? Gracias por todo.")?.code)
        assertEquals("pt", Languages.detect("Olá, como você está? Muito obrigado pela ajuda.")?.code)
        assertEquals("vi", Languages.detect("Xin chào, bạn có khỏe không?")?.code)
        assertEquals("tr", Languages.detect("Merhaba, nasılsın? Bugün çok güzel.")?.code)
    }

    @Test
    fun detectReturnsNullForBlankOrSymbols() {
        assertNull(Languages.detect(""))
        assertNull(Languages.detect("   "))
        assertNull(Languages.detect("12345 !!! ???"))
    }
}
