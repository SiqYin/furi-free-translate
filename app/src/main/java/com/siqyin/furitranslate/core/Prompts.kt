package com.siqyin.furitranslate.core

/**
 * Prompt format mirrors the canonical Index-Translate `build_prompt` in
 * `inference/llm/call_api.py`, so the free public API is prompted exactly like the
 * official client and local self-hosted servers.
 */
object Prompts {

    fun build(text: String, source: Language?, target: Language): String {
        val tgt = target.promptName
        val src = source?.promptName
        val trimmed = text.trim()
        return if (src != null) {
            "请将以下${src}文本翻译为${tgt}，直接输出翻译结果，不要进行任何解释。\n\n$trimmed"
        } else {
            "请将以下文本翻译为${tgt}，直接输出翻译结果，不要进行任何解释。\n\n$trimmed"
        }
    }
}
