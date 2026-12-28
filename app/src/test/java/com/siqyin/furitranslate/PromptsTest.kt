package com.siqyin.furitranslate

import com.siqyin.furitranslate.core.Languages
import com.siqyin.furitranslate.core.Prompts
import org.junit.Assert.assertEquals
import org.junit.Test

class PromptsTest {

    @Test
    fun autoSourcePromptMatchesOfficialFormat() {
        val prompt = Prompts.build("  你好，世界。 ", null, Languages.byCode("en")!!)
        assertEquals(
            "请将以下文本翻译为英语，直接输出翻译结果，不要进行任何解释。\n\n你好，世界。",
            prompt,
        )
    }

    @Test
    fun explicitSourcePromptMentionsSourceLanguage() {
        val prompt = Prompts.build("你好", Languages.byCode("zh-CN")!!, Languages.byCode("ja")!!)
        assertEquals(
            "请将以下简体中文文本翻译为日语，直接输出翻译结果，不要进行任何解释。\n\n你好",
            prompt,
        )
    }

    @Test
    fun traditionalChineseTargetUsesTraditionalName() {
        val prompt = Prompts.build("Hello", Languages.byCode("en")!!, Languages.byCode("zh-TW")!!)
        assertEquals(
            "请将以下英语文本翻译为繁体中文，直接输出翻译结果，不要进行任何解释。\n\nHello",
            prompt,
        )
    }
}
