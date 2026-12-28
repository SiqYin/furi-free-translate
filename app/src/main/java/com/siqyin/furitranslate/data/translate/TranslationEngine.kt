package com.siqyin.furitranslate.data.translate

import com.siqyin.furitranslate.BuildConfig
import com.siqyin.furitranslate.core.Language
import com.siqyin.furitranslate.core.Languages
import com.siqyin.furitranslate.core.Prompts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

enum class TranslateErrorKind { TIMEOUT, NETWORK, HTTP, EMPTY, CONFIG, UNKNOWN }

class TranslateException(
    val kind: TranslateErrorKind,
    val detail: String = "",
    cause: Throwable? = null,
) : Exception(detail.ifBlank { kind.name }, cause)

data class EngineConfig(
    val baseUrl: String,
    val apiKey: String,
    val formalModel: String,
    val lightModel: String,
) {
    /** The free public Index-Translate endpoint gets browser-shaped headers and model fallbacks. */
    val indexPreset: Boolean
        get() = baseUrl.lowercase().contains("index-translate.bilibili.com")
}

data class TranslationResult(
    val text: String,
    val model: String,
    val detectedSource: Language?,
)

@Serializable
private data class ChatMessage(val role: String, val content: String)

@Serializable
private data class ChatTemplateKwargs(
    @SerialName("enable_thinking") val enableThinking: Boolean = false,
)

@Serializable
private data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.0,
    @SerialName("max_tokens") val maxTokens: Int,
    val stream: Boolean = false,
    @SerialName("chat_template_kwargs") val chatTemplateKwargs: ChatTemplateKwargs = ChatTemplateKwargs(),
)

@Serializable
private data class ChatCompletionResponse(
    val choices: List<Choice> = emptyList(),
) {
    @Serializable
    data class Choice(val message: Message? = null)

    @Serializable
    data class Message(val content: String? = null)
}

/**
 * OpenAI-compatible chat-completions client.
 *
 * Two tiers are used:
 *  - lightweight tier (live translation while typing, default Index-Translate-2B)
 *  - formal tier (triggered by Enter, default Index-Translate-35B-A3B)
 */
class TranslationEngine {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun translate(
        rawText: String,
        sourceLang: String,
        targetLang: String,
        config: EngineConfig,
        formal: Boolean,
    ): Result<TranslationResult> = withContext(Dispatchers.IO) {
        val text = rawText.trim()
        if (text.isEmpty()) {
            return@withContext Result.failure(TranslateException(TranslateErrorKind.EMPTY))
        }
        val target = Languages.byCode(targetLang)
            ?: return@withContext Result.failure(TranslateException(TranslateErrorKind.CONFIG, "target=$targetLang"))
        val source = if (sourceLang == Languages.AUTO) null else Languages.byCode(sourceLang)
        val prompt = Prompts.build(text, source, target)

        val candidates = modelCandidates(config, formal)
        if (candidates.isEmpty() || candidates.first().isBlank()) {
            return@withContext Result.failure(TranslateException(TranslateErrorKind.CONFIG, "model"))
        }

        val endpoint = buildEndpoint(config.baseUrl)
            ?: return@withContext Result.failure(TranslateException(TranslateErrorKind.CONFIG, "url"))

        var lastError: TranslateException? = null
        for ((index, candidateModel) in candidates.withIndex()) {
            val hasMore = index < candidates.lastIndex
            val readTimeout = readTimeoutSeconds(formal, hasMore, index)
            val attemptClient = client.newBuilder()
                .readTimeout(readTimeout, TimeUnit.SECONDS)
                .callTimeout(readTimeout + 8, TimeUnit.SECONDS)
                .build()

            val body = ChatCompletionRequest(
                model = candidateModel,
                messages = listOf(ChatMessage(role = "user", content = prompt)),
                maxTokens = if (formal) 4096 else 1024,
            )
            val requestBuilder = Request.Builder()
                .url(endpoint)
                .header("Content-Type", "application/json; charset=utf-8")
                .post(json.encodeToString(ChatCompletionRequest.serializer(), body).toRequestBody(JSON_MEDIA_TYPE))
            applyHeaders(requestBuilder, config)

            try {
                attemptClient.newCall(requestBuilder.build()).execute().use { resp ->
                    val bodyStr = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        val err = TranslateException(
                            TranslateErrorKind.HTTP,
                            formatHttpError(resp.code, bodyStr),
                        )
                        if (hasMore && shouldRetryWithFallback(resp.code)) {
                            lastError = err
                        } else {
                            return@withContext Result.failure(err)
                        }
                    } else {
                        val parsed = json.decodeFromString(ChatCompletionResponse.serializer(), bodyStr)
                        val rawOut = parsed.choices.firstOrNull()?.message?.content.orEmpty()
                        val cleaned = stripThinkTags(rawOut).trim()
                        if (cleaned.isNotEmpty()) {
                            val detected = if (sourceLang == Languages.AUTO) Languages.detect(text) else null
                            return@withContext Result.success(
                                TranslationResult(text = cleaned, model = candidateModel, detectedSource = detected)
                            )
                        }
                        val err = TranslateException(TranslateErrorKind.EMPTY, "Empty translation response")
                        if (hasMore) lastError = err else return@withContext Result.failure(err)
                    }
                }
            } catch (e: SocketTimeoutException) {
                val err = TranslateException(TranslateErrorKind.TIMEOUT, cause = e)
                lastError = err
                if (!hasMore) return@withContext Result.failure(err)
            } catch (e: UnknownHostException) {
                return@withContext Result.failure(TranslateException(TranslateErrorKind.NETWORK, cause = e))
            } catch (e: ConnectException) {
                return@withContext Result.failure(TranslateException(TranslateErrorKind.NETWORK, cause = e))
            } catch (e: IOException) {
                val err = TranslateException(TranslateErrorKind.NETWORK, e.message.orEmpty(), e)
                lastError = err
                if (!hasMore) return@withContext Result.failure(err)
            } catch (e: Exception) {
                return@withContext Result.failure(
                    TranslateException(TranslateErrorKind.UNKNOWN, e.message.orEmpty(), e)
                )
            }
        }
        Result.failure(lastError ?: TranslateException(TranslateErrorKind.UNKNOWN))
    }

    private fun applyHeaders(builder: Request.Builder, config: EngineConfig) {
        if (config.indexPreset) {
            // The free public endpoint sits behind a WAF that expects browser-shaped headers.
            builder.header("User-Agent", BROWSER_UA)
            builder.header("Accept", "*/*")
            builder.header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
            builder.header("Accept-Encoding", "identity")
            builder.header("Origin", "https://index-translate.bilibili.com")
            builder.header("Referer", "https://index-translate.bilibili.com/")
            builder.header("Sec-Fetch-Site", "same-origin")
            builder.header("Sec-Fetch-Mode", "cors")
            builder.header("Sec-Fetch-Dest", "empty")
        } else {
            builder.header("User-Agent", "Furi-Free-Translate/${BuildConfig.VERSION_NAME}")
            builder.header("Accept", "application/json")
        }
        if (config.apiKey.isNotBlank()) {
            builder.header("Authorization", "Bearer ${config.apiKey.trim()}")
        }
    }

    private fun readTimeoutSeconds(formal: Boolean, hasMore: Boolean, index: Int): Long = when {
        formal && hasMore && index == 0 -> 45L
        formal && hasMore -> 25L
        formal -> 60L
        hasMore && index == 0 -> 10L
        hasMore -> 15L
        else -> 20L
    }

    companion object {
        const val INDEX_BASE_URL = "https://index-translate.bilibili.com/v1"
        const val INDEX_FORMAL_MODEL = "Index-Translate-35B-A3B"
        const val INDEX_LIGHT_MODEL = "Index-Translate-2B"
        const val INDEX_9B_MODEL = "Index-Translate-9B"
        const val RELEASE_URL = "https://github.com/SiqYin/furi-free-translate/releases/latest"
        const val REPO_URL = "https://github.com/SiqYin/furi-free-translate"

        private const val BROWSER_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36"

        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        private val THINK_BLOCK_REGEX = Regex("<think>[\\s\\S]*?</think>")
        private val TITLE_REGEX = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        private val H1_REGEX = Regex("<h1[^>]*>(.*?)</h1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        private val HTML_TAG_REGEX = Regex("<[^>]+>")
        private val WHITESPACE_REGEX = Regex("\\s+")

        fun buildEndpoint(baseUrl: String): String? {
            val trimmed = baseUrl.trim().trimEnd('/')
            if (trimmed.isEmpty()) return null
            val lower = trimmed.lowercase()
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null
            return if (lower.endsWith("/chat/completions")) trimmed else "$trimmed/chat/completions"
        }

        fun modelCandidates(config: EngineConfig, formal: Boolean): List<String> {
            val requested = (if (formal) config.formalModel else config.lightModel.ifBlank { config.formalModel }).trim()
            if (requested.isEmpty()) return emptyList()
            if (!config.indexPreset) return listOf(requested)
            return when (requested) {
                INDEX_LIGHT_MODEL -> listOf(INDEX_LIGHT_MODEL, INDEX_9B_MODEL)
                INDEX_9B_MODEL -> listOf(INDEX_9B_MODEL, INDEX_LIGHT_MODEL)
                INDEX_FORMAL_MODEL -> listOf(INDEX_FORMAL_MODEL, INDEX_LIGHT_MODEL)
                else -> listOf(requested, INDEX_LIGHT_MODEL).distinct()
            }
        }

        fun shouldRetryWithFallback(httpCode: Int): Boolean =
            httpCode in setOf(404, 408, 429, 500, 502, 503, 504)

        fun stripThinkTags(text: String): String {
            val noThink = text.replace(THINK_BLOCK_REGEX, "")
            return if (noThink.contains("</think>")) noThink.substringAfterLast("</think>") else noThink
        }

        fun formatHttpError(code: Int, rawBody: String): String {
            val trimmed = rawBody.trim()
            if (trimmed.isEmpty()) return "HTTP $code"
            val lower = trimmed.lowercase()
            val looksLikeHtml = lower.contains("<html") || lower.contains("<!doctype") ||
                lower.contains("<title") || lower.contains("<body") || lower.contains("<h1")
            if (looksLikeHtml) {
                val extracted = TITLE_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
                    ?: H1_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
                    ?: trimmed.replace(HTML_TAG_REGEX, " ")
                val clean = extracted.replace(WHITESPACE_REGEX, " ").trim().take(160)
                return if (clean.isEmpty()) "HTTP $code" else "HTTP $code: $clean"
            }
            val jsonMessage = tryParseJsonErrorMessage(trimmed)
            val clean = (jsonMessage ?: trimmed).replace(WHITESPACE_REGEX, " ").trim().take(200)
            return if (clean.isEmpty()) "HTTP $code" else "HTTP $code: $clean"
        }

        private fun tryParseJsonErrorMessage(raw: String): String? {
            if (!raw.startsWith("{")) return null
            return runCatching {
                val obj = Json.parseToJsonElement(raw) as? JsonObject ?: return null
                val errorElem = obj["error"]
                when (errorElem) {
                    is JsonObject -> (errorElem["message"] as? JsonPrimitive)?.contentOrNull
                    is JsonPrimitive -> errorElem.contentOrNull
                    else -> (obj["message"] as? JsonPrimitive)?.contentOrNull
                }?.takeIf { it.isNotBlank() }
            }.getOrNull()
        }
    }
}
