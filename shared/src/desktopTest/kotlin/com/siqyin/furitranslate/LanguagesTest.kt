package com.siqyin.furitranslate

import com.siqyin.furitranslate.core.AppStrings
import com.siqyin.furitranslate.core.Languages
import com.siqyin.furitranslate.core.Prompts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun languageCatalogHas151UniqueLanguagesAndNonEmptyNames() {
        assertEquals(151, Languages.ALL.size)
        val codes = Languages.ALL.map { it.code }
        assertEquals(codes.size, codes.toSet().size)
        for (lang in Languages.ALL) {
            assertTrue("blank nativeName for ${lang.code}", lang.nativeName.isNotBlank())
            assertTrue("blank englishName for ${lang.code}", lang.englishName.isNotBlank())
            assertTrue("blank chineseName for ${lang.code}", lang.chineseName.isNotBlank())
            assertTrue("blank promptName for ${lang.code}", lang.promptName.isNotBlank())
        }
        assertNull(Languages.byCode("auto"))
        assertNull(Languages.byCode(null))
    }

    @Test
    fun allLegacy47AndPaperCodesResolve() {
        val legacy47 = listOf(
            "zh-CN", "zh-TW", "en", "ja", "ko", "fr", "de", "es", "ru", "pt", "it", "ar",
            "th", "vi", "id", "ms", "hi", "tr", "nl", "pl", "uk", "sv", "he", "fa", "el",
            "cs", "ro", "hu", "fi", "da", "no", "bg", "sk", "hr", "sr", "tl", "sw", "bn",
            "ta", "ur", "my", "km", "lo", "mn", "bo", "ug", "yue",
        )
        for (code in legacy47) {
            assertNotNull("missing legacy code $code", Languages.byCode(code))
        }
        val paperSampleCodes = listOf(
            "eng_Latn", "zho_Hans", "ukr_Cyrl", "fas_Arab", "pes_Arab", "nob_Latn", "nno_Latn",
            "srp_Cyrl", "srp_Latn", "uzn_Cyrl", "uzn_Latn", "yue_Hani", "yue_Hant", "hin_Latn",
            "urd_Latn", "ary_Arab", "arz_Arab", "ars_Arab", "apc_Arab", "ckb_Arab", "kmr_Latn",
            "sdh_Arab", "gsw_Latn", "anp_Deva", "gaz_Latn", "nap_Latn", "hsb_Latn", "hil_Latn",
            "kal_Latn", "nrm_Latn", "bew_Latn", "mww_Latn", "hyw_Armn", "hif_Latn", "cnh_Latn",
        )
        for (code in paperSampleCodes) {
            assertNotNull("missing paper code $code", Languages.byCode(code))
        }
    }

    @Test
    fun multiLanguageSearchMatchesNativeEnglishChineseAndCodes() {
        val kl = Languages.byCode("kl")!!
        assertTrue(Languages.matchesQuery(kl, "Kalaallisut"))
        assertTrue(Languages.matchesQuery(kl, "greenlandic"))
        assertTrue(Languages.matchesQuery(kl, "格陵兰"))
        assertTrue(Languages.matchesQuery(kl, "kal_Latn"))
        assertTrue(Languages.matchesQuery(kl, "kl"))
    }

    @Test
    fun detectJapaneseKoreanAndChineseVariants() {
        assertEquals("ja", Languages.detect("こんにちは世界")?.code)
        assertEquals("ko", Languages.detect("안녕하세요 세계")?.code)
        assertEquals("zh-CN", Languages.detect("今天天气不错，我们去公园散步吧。")?.code)
        assertEquals("zh-TW", Languages.detect("今天天氣不錯，我們去公園散步吧。")?.code)
    }

    @Test
    fun detectNonLatinScriptsIncludingNewOnes() {
        assertEquals("ru", Languages.detect("Привет, мир")?.code)
        assertEquals("uk", Languages.detect("Привіт, світе")?.code)
        assertEquals("ar", Languages.detect("مرحبا بالعالم")?.code)
        assertEquals("fa", Languages.detect("سلام دنیا چطور هستید")?.code)
        assertEquals("ug", Languages.detect("ياخشىمۇسىز دۇنيا")?.code)
        assertEquals("he", Languages.detect("שלום עולם")?.code)
        assertEquals("th", Languages.detect("สวัสดีชาวโลก")?.code)
        assertEquals("hi", Languages.detect("नमस्ते दुनिया")?.code)
        assertEquals("el", Languages.detect("Γεια σου κόσμε")?.code)
        assertEquals("ka", Languages.detect("გამარჯობა მსოფლიო")?.code)
        assertEquals("hy", Languages.detect("Բարև աշխարհ")?.code)
        assertEquals("am", Languages.detect("ሰላም ዓለም")?.code)
        assertEquals("bo", Languages.detect("བཀྲ་ཤིས་བདེ་ལེགས")?.code)
        assertEquals("si", Languages.detect("ආයුබෝවන් ලෝකය")?.code)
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

    @Test
    fun promptsAndBatchParsingWork() {
        val en = Languages.byCode("en")!!
        val zh = Languages.byCode("zh-CN")!!
        assertEquals(
            "请将以下英语文本翻译为简体中文，直接输出翻译结果，不要进行任何解释。\n\nHello",
            Prompts.build("Hello", en, zh),
        )
        assertEquals(
            "请将图片中的文本翻译为简体中文，直接输出翻译结果，不要进行任何解释。",
            Prompts.buildImagePrompt(null, zh),
        )
        assertEquals(
            "请将图片中的英语文本翻译为简体中文，直接输出翻译结果，不要进行任何解释。",
            Prompts.buildImagePrompt(en, zh),
        )
        val batchPrompt = Prompts.buildBatchBlocksPrompt(listOf("EXIT ONLY", "NO PARKING"), null, zh)
        assertTrue(batchPrompt.contains("[1] EXIT ONLY"))
        assertTrue(batchPrompt.contains("[2] NO PARKING"))

        val parsed = Prompts.parseBatchBlocksResponse("[1] 仅限出口\n[2] 禁止停车\n补充说明行", 2)
        assertEquals("仅限出口", parsed[0])
        assertEquals("禁止停车\n补充说明行", parsed[1])
    }

    @Test
    fun allSixAppStringsLocalesAreComplete() {
        assertEquals(6, AppStrings.ALL.size)
        for (s in AppStrings.ALL) {
            assertTrue(s.appName.isNotBlank())
            assertTrue(s.searchLanguage(151).contains("151"))
            assertTrue(s.versionSubtitle("Windows").contains("Windows"))
            assertTrue(s.badgeFormal("Index-Translate-35B-A3B").contains("35B"))
            assertTrue(s.visionDirectBadge("Index-Translate-35B-A3B").contains("35B"))
            assertTrue(s.updateTitle("v0.3.0").contains("v0.3.0"))
        }
        assertEquals("ja", AppStrings.forTag("ja").tag)
        assertEquals("zh-TW", AppStrings.forTag("zh-Hant").tag)
        assertEquals("zh-CN", AppStrings.forTag("zh").tag)
    }
}
