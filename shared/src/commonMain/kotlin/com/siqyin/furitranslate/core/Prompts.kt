package com.siqyin.furitranslate.core

/**
 * Prompt builders mirroring the canonical Index-Translate `call_api.py` formats:
 *  - Text translation (`build`)
 *  - Multimodal image translation (`buildImagePrompt`)
 *  - Numbered batch block translation for live AR overlays (`buildBatchBlocksPrompt` / `parseBatchBlocksResponse`)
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

    fun buildImagePrompt(source: Language?, target: Language): String {
        val tgt = target.promptName
        val src = source?.promptName
        return if (src != null) {
            "请将图片中的${src}文本翻译为${tgt}，直接输出翻译结果，不要进行任何解释。"
        } else {
            "请将图片中的文本翻译为${tgt}，直接输出翻译结果，不要进行任何解释。"
        }
    }

    fun buildBatchBlocksPrompt(blocks: List<String>, source: Language?, target: Language): String {
        val tgt = target.promptName
        val src = source?.promptName
        val header = if (src != null) {
            "请将以下编号${src}文本逐行翻译为${tgt}，严格保持每行开头的 [1]、[2] 等编号不变，不要合并行，不要进行任何解释。"
        } else {
            "请将以下编号文本逐行翻译为${tgt}，严格保持每行开头的 [1]、[2] 等编号不变，不要合并行，不要进行任何解释。"
        }
        val body = blocks.mapIndexed { idx, s ->
            "[${idx + 1}] ${s.replace('\n', ' ').replace(Regex("\\s+"), " ").trim()}"
        }.joinToString("\n")
        return "$header\n\n$body"
    }

    private val BLOCK_LINE_REGEX = Regex("^\\s*\\[(\\d+)]\\s*(.*)$")

    /**
     * Parses responses formatted as `[1] ... \n[2] ...` into 0-based index -> translated text.
     * Supports continuation lines when a model wraps a single block across multiple lines.
     */
    fun parseBatchBlocksResponse(raw: String, expectedCount: Int): Map<Int, String> {
        if (expectedCount <= 0 || raw.isBlank()) return emptyMap()
        val result = LinkedHashMap<Int, StringBuilder>()
        var currentIndex: Int? = null
        for (line in raw.lines()) {
            val match = BLOCK_LINE_REGEX.matchEntire(line)
            if (match != null) {
                val oneBased = match.groupValues[1].toIntOrNull()
                if (oneBased != null && oneBased in 1..expectedCount) {
                    val idx = oneBased - 1
                    currentIndex = idx
                    val content = match.groupValues[2].trim()
                    val sb = result.getOrPut(idx) { StringBuilder() }
                    if (content.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append(' ')
                        sb.append(content)
                    }
                } else {
                    currentIndex = null
                }
            } else if (currentIndex != null) {
                val trimmed = line.trim()
                if (trimmed.isNotEmpty()) {
                    val sb = result.getOrPut(currentIndex) { StringBuilder() }
                    if (sb.isNotEmpty()) sb.append('\n')
                    sb.append(trimmed)
                }
            }
        }
        return result.mapValues { it.value.toString().trim() }.filterValues { it.isNotEmpty() }
    }
}
