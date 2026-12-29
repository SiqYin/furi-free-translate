package com.siqyin.furitranslate.ui

import com.siqyin.furitranslate.core.Language
import com.siqyin.furitranslate.core.Languages
import com.siqyin.furitranslate.core.ToastKey
import com.siqyin.furitranslate.data.prefs.EngineMode
import com.siqyin.furitranslate.data.prefs.PreferencesRepository
import com.siqyin.furitranslate.data.prefs.ThemeMode
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import com.siqyin.furitranslate.data.prefs.UserPreferences
import com.siqyin.furitranslate.data.translate.BlockTranslationResult
import com.siqyin.furitranslate.data.translate.EngineConfig
import com.siqyin.furitranslate.data.translate.TranslateErrorKind
import com.siqyin.furitranslate.data.translate.TranslateException
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.data.translate.TranslationResult
import com.siqyin.furitranslate.data.update.AppUpdateChecker
import com.siqyin.furitranslate.data.update.SemVerComparator
import com.siqyin.furitranslate.data.update.UpdateInfo
import com.siqyin.furitranslate.platform.currentTimeMillis
import com.siqyin.furitranslate.platform.defaultSystemLanguageTag
import com.siqyin.furitranslate.platform.randomUuid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

data class TranslationSlot(
    val sourceText: String = "",
    val sourceLang: String = "",
    val targetLang: String = "",
    val text: String = "",
    val model: String = "",
    val detected: Language? = null,
    val loading: Boolean = false,
    val error: TranslateException? = null,
) {
    /** True when this slot holds a finished translation for exactly this text and language pair. */
    fun matches(text: String, src: String, dst: String): Boolean =
        text.isNotEmpty() && this.text.isNotEmpty() && error == null && !loading &&
            sourceText == text && sourceLang == src && targetLang == dst
}

data class BubbleToast(val id: Long, val key: ToastKey)

data class TranslateUiState(
    val prefs: UserPreferences = UserPreferences(),
    val inputText: String = "",
    val inputLang: String = Languages.AUTO,
    val outputLang: String = "zh-CN",
    val live: TranslationSlot = TranslationSlot(),
    val formal: TranslationSlot = TranslationSlot(),
    val toast: BubbleToast? = null,
    val updateDialog: UpdateInfo? = null,
)

/**
 * Shared stateful controller used by both Android (wrapped in ViewModel) and Desktop (Compose scope).
 */
class TranslateController(
    private val scope: CoroutineScope,
    private val prefsRepo: PreferencesRepository,
    private val engine: TranslationEngine,
    private val updateChecker: AppUpdateChecker,
    private val appVersion: String,
) {
    private val _state = MutableStateFlow(TranslateUiState())
    val state: StateFlow<TranslateUiState> = _state.asStateFlow()

    private var liveJob: Job? = null
    private var formalJob: Job? = null
    private val requestSeq = AtomicLong(0)
    private val toastSeq = AtomicLong(0)
    private var languageInitialized = false

    init {
        scope.launch {
            prefsRepo.preferences.collect { p ->
                _state.update { cur ->
                    if (!languageInitialized) {
                        languageInitialized = true
                        val out = p.outputLang.takeIf { Languages.byCode(it) != null }
                            ?.let { Languages.byCode(it)?.code }
                            ?: Languages.defaultTargetFor(defaultSystemLanguageTag())
                        val inp = when {
                            p.inputLang == Languages.AUTO -> Languages.AUTO
                            else -> Languages.byCode(p.inputLang)?.code ?: Languages.AUTO
                        }
                        cur.copy(prefs = p, inputLang = inp, outputLang = out)
                    } else {
                        cur.copy(prefs = p)
                    }
                }
            }
        }
    }

    // ---------------- Text translation ----------------

    fun onInputChange(text: String) {
        val s = _state.value
        if (text == s.inputText) return
        val prevTrimmed = s.inputText.trim()
        val newTrimmed = text.trim()
        if (prevTrimmed == newTrimmed) {
            _state.value = s.copy(inputText = text)
            return
        }
        liveJob?.cancel()
        formalJob?.cancel()
        requestSeq.incrementAndGet()
        _state.value = s.copy(inputText = text, formal = TranslationSlot())
        if (newTrimmed.isEmpty()) {
            _state.value = _state.value.copy(live = TranslationSlot())
        } else {
            scheduleLive(text)
        }
    }

    private fun scheduleLive(inputSnapshot: String? = null) {
        liveJob?.cancel()
        val s = _state.value
        val text = (inputSnapshot ?: s.inputText).trim()
        if (text.isEmpty()) {
            _state.value = s.copy(live = TranslationSlot())
            return
        }
        val src = s.inputLang
        val dst = s.outputLang
        _state.value = s.copy(live = s.live.copy(loading = true, error = null))
        val seq = requestSeq.incrementAndGet()
        liveJob = scope.launch {
            delay(LIVE_DEBOUNCE_MS)
            val before = _state.value
            if (before.inputText.trim() != text || before.inputLang != src || before.outputLang != dst) return@launch
            val result = engine.translate(text, src, dst, engineConfig(before.prefs), formal = false)
            if (seq != requestSeq.get()) return@launch
            val cur = _state.value
            if (cur.inputText.trim() != text || cur.inputLang != src || cur.outputLang != dst) return@launch
            result.fold(
                onSuccess = { r ->
                    _state.value = cur.copy(
                        live = TranslationSlot(
                            sourceText = text,
                            sourceLang = src,
                            targetLang = dst,
                            text = r.text,
                            model = r.model,
                            detected = r.detectedSource,
                            loading = false,
                            error = null,
                        )
                    )
                },
                onFailure = { e ->
                    _state.value = cur.copy(
                        live = TranslationSlot(
                            sourceText = text,
                            sourceLang = src,
                            targetLang = dst,
                            loading = false,
                            error = e.toTranslateException(),
                        )
                    )
                },
            )
        }
    }

    fun onFormalTranslate() {
        val s = _state.value
        val text = s.inputText.trim()
        if (text.isEmpty()) return
        liveJob?.cancel()
        formalJob?.cancel()
        val src = s.inputLang
        val dst = s.outputLang
        _state.value = s.copy(
            formal = TranslationSlot(sourceText = text, sourceLang = src, targetLang = dst, loading = true)
        )
        val seq = requestSeq.incrementAndGet()
        formalJob = scope.launch {
            val result = engine.translate(text, src, dst, engineConfig(_state.value.prefs), formal = true)
            if (seq != requestSeq.get()) return@launch
            val cur = _state.value
            if (cur.inputText.trim() != text || cur.inputLang != src || cur.outputLang != dst) return@launch
            result.fold(
                onSuccess = { r ->
                    val slot = TranslationSlot(
                        sourceText = text,
                        sourceLang = src,
                        targetLang = dst,
                        text = r.text,
                        model = r.model,
                        detected = r.detectedSource ?: cur.live.takeIf { it.matches(text, src, dst) }?.detected,
                        loading = false,
                        error = null,
                    )
                    _state.value = cur.copy(formal = slot)
                    prefsRepo.addHistory(
                        TranslationRecord(
                            id = randomUuid(),
                            sourceText = text,
                            translatedText = r.text,
                            sourceLang = src,
                            targetLang = dst,
                            model = r.model,
                            timestamp = currentTimeMillis(),
                        )
                    )
                },
                onFailure = { e ->
                    _state.value = cur.copy(
                        formal = TranslationSlot(
                            sourceText = text,
                            sourceLang = src,
                            targetLang = dst,
                            loading = false,
                            error = e.toTranslateException(),
                        )
                    )
                },
            )
        }
    }

    fun retryTranslation() {
        val s = _state.value
        if (s.inputText.isBlank()) return
        val trimmed = s.inputText.trim()
        if (s.formal.error != null && s.formal.sourceText == trimmed) {
            onFormalTranslate()
        } else {
            scheduleLive()
        }
    }

    // ---------------- Image & AR block translation ----------------

    suspend fun translateImage(
        imageDataUrl: String,
        sourceLang: String = _state.value.inputLang,
        targetLang: String = _state.value.outputLang,
        formal: Boolean = true,
    ): Result<TranslationResult> = engine.translateImage(
        imageDataUrl = imageDataUrl,
        sourceLang = sourceLang,
        targetLang = targetLang,
        config = engineConfig(_state.value.prefs),
        formal = formal,
    )

    suspend fun translateBlocks(
        blocks: List<String>,
        sourceLang: String = _state.value.inputLang,
        targetLang: String = _state.value.outputLang,
        formal: Boolean = false,
    ): Result<BlockTranslationResult> = engine.translateBlocks(
        blocks = blocks,
        sourceLang = sourceLang,
        targetLang = targetLang,
        config = engineConfig(_state.value.prefs),
        formal = formal,
    )

    fun recordImageTranslation(
        sourceText: String,
        translatedText: String,
        sourceLang: String,
        targetLang: String,
        model: String,
    ) {
        val srcClean = sourceText.trim()
        val tgtClean = translatedText.trim()
        if (tgtClean.isEmpty()) return
        scope.launch {
            prefsRepo.addHistory(
                TranslationRecord(
                    id = randomUuid(),
                    sourceText = srcClean.ifEmpty { "[Image]" },
                    translatedText = tgtClean,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    model = model,
                    timestamp = currentTimeMillis(),
                )
            )
        }
    }

    fun toggleImageFavorite(
        sourceText: String,
        translatedText: String,
        sourceLang: String,
        targetLang: String,
        model: String,
    ) {
        val srcClean = sourceText.trim().ifEmpty { "[Image]" }
        val tgtClean = translatedText.trim()
        if (tgtClean.isEmpty()) return
        val record = TranslationRecord(
            id = randomUuid(),
            sourceText = srcClean,
            translatedText = tgtClean,
            sourceLang = sourceLang,
            targetLang = targetLang,
            model = model,
            timestamp = currentTimeMillis(),
        )
        scope.launch {
            val added = prefsRepo.toggleFavorite(record)
            showToast(if (added) ToastKey.FAVORITED else ToastKey.UNFAVORITED)
        }
    }

    fun applyImageResultToHome(
        sourceText: String,
        translatedText: String,
        sourceLang: String,
        targetLang: String,
        model: String,
    ) {
        val srcClean = sourceText.trim().ifEmpty { "[Image]" }
        val tgtClean = translatedText.trim()
        if (tgtClean.isEmpty()) return
        restoreRecord(
            TranslationRecord(
                id = randomUuid(),
                sourceText = srcClean,
                translatedText = tgtClean,
                sourceLang = sourceLang,
                targetLang = targetLang,
                model = model,
                timestamp = currentTimeMillis(),
            )
        )
        showToast(ToastKey.APPLIED_TO_HOME)
    }

    // ---------------- Languages ----------------

    fun onSelectInputLanguage(code: String) {
        val s = _state.value
        val (ni, no) = Languages.selectInput(s.inputLang, s.outputLang, code)
        applyLanguagePair(ni, no)
    }

    fun onSelectOutputLanguage(code: String) {
        val s = _state.value
        val (ni, no) = Languages.selectOutput(s.inputLang, s.outputLang, code)
        applyLanguagePair(ni, no)
    }

    fun onSwapLanguages() {
        val s = _state.value
        val (ni, no) = Languages.swap(s.inputLang, s.outputLang)
        val text = s.inputText.trim()
        val translated = when {
            s.formal.matches(text, s.inputLang, s.outputLang) -> s.formal.text
            s.live.text.isNotEmpty() && s.live.sourceText == text -> s.live.text
            else -> ""
        }
        if (translated.isNotBlank() && ni != Languages.AUTO) {
            liveJob?.cancel()
            formalJob?.cancel()
            requestSeq.incrementAndGet()
            _state.value = s.copy(
                inputText = translated,
                inputLang = ni,
                outputLang = no,
                live = TranslationSlot(),
                formal = TranslationSlot(),
            )
            scope.launch { prefsRepo.setLanguagePair(ni, no) }
            scheduleLive()
        } else {
            applyLanguagePair(ni, no)
        }
    }

    private fun applyLanguagePair(newInput: String, newOutput: String) {
        val s = _state.value
        if (newInput == s.inputLang && newOutput == s.outputLang) return
        liveJob?.cancel()
        formalJob?.cancel()
        requestSeq.incrementAndGet()
        _state.value = s.copy(
            inputLang = newInput,
            outputLang = newOutput,
            live = TranslationSlot(),
            formal = TranslationSlot(),
        )
        scope.launch { prefsRepo.setLanguagePair(newInput, newOutput) }
        if (s.inputText.isNotBlank()) scheduleLive()
    }

    // ---------------- Favorites / History ----------------

    fun toggleFavorite() {
        val s = _state.value
        val text = s.inputText.trim()
        val f = s.formal
        if (!f.matches(text, s.inputLang, s.outputLang)) return
        val record = TranslationRecord(
            id = randomUuid(),
            sourceText = f.sourceText,
            translatedText = f.text,
            sourceLang = f.sourceLang,
            targetLang = f.targetLang,
            model = f.model,
            timestamp = currentTimeMillis(),
        )
        scope.launch {
            val added = prefsRepo.toggleFavorite(record)
            showToast(if (added) ToastKey.FAVORITED else ToastKey.UNFAVORITED)
        }
    }

    fun removeFavorite(id: String) {
        scope.launch {
            prefsRepo.removeFavorite(id)
            showToast(ToastKey.UNFAVORITED)
        }
    }

    fun removeHistory(id: String) {
        scope.launch { prefsRepo.removeHistory(id) }
    }

    fun clearHistory() {
        scope.launch { prefsRepo.clearHistory() }
    }

    fun restoreRecord(record: TranslationRecord) {
        liveJob?.cancel()
        formalJob?.cancel()
        requestSeq.incrementAndGet()
        _state.value = _state.value.copy(
            inputText = record.sourceText,
            inputLang = record.sourceLang,
            outputLang = record.targetLang,
            live = TranslationSlot(),
            formal = TranslationSlot(
                sourceText = record.sourceText,
                sourceLang = record.sourceLang,
                targetLang = record.targetLang,
                text = record.translatedText,
                model = record.model,
                loading = false,
                error = null,
            ),
        )
        scope.launch { prefsRepo.setLanguagePair(record.sourceLang, record.targetLang) }
    }

    // ---------------- Settings ----------------

    fun setThemeMode(mode: ThemeMode) {
        scope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setAppLanguage(tag: String) {
        scope.launch { prefsRepo.setAppLanguage(tag) }
    }

    fun setEngineMode(mode: EngineMode) {
        scope.launch { prefsRepo.setEngineMode(mode) }
    }

    fun saveCustomEngine(baseUrl: String, apiKey: String, model: String, lightModel: String) {
        scope.launch {
            prefsRepo.saveCustomEngine(baseUrl, apiKey, model, lightModel)
            showToast(ToastKey.SAVED)
        }
    }

    // ---------------- Toasts ----------------

    fun showToast(key: ToastKey) {
        _state.update { it.copy(toast = BubbleToast(toastSeq.incrementAndGet(), key)) }
    }

    fun clearToast(id: Long) {
        _state.update { if (it.toast?.id == id) it.copy(toast = null) else it }
    }

    // ---------------- Auto update ----------------

    fun checkUpdateOnLaunch() {
        scope.launch {
            val prefs = prefsRepo.preferences.first()
            val result = updateChecker.checkLatest(appVersion)
            result.onSuccess { info ->
                if (info != null && SemVerComparator.shouldPrompt(info.tagName, appVersion, prefs.skippedUpdateTag)) {
                    _state.update { it.copy(updateDialog = info) }
                }
            }
        }
    }

    fun checkUpdateManual() {
        scope.launch {
            val result = updateChecker.checkLatest(appVersion)
            result.fold(
                onSuccess = { info ->
                    if (info != null) {
                        _state.update { it.copy(updateDialog = info) }
                    } else {
                        showToast(ToastKey.UP_TO_DATE)
                    }
                },
                onFailure = { showToast(ToastKey.UPDATE_FAILED) },
            )
        }
    }

    fun skipUpdate(info: UpdateInfo) {
        scope.launch { prefsRepo.skipUpdateTag(info.tagName) }
        dismissUpdateDialog()
    }

    fun dismissUpdateDialog() {
        _state.update { it.copy(updateDialog = null) }
    }

    // ---------------- Helpers ----------------

    fun engineConfig(prefs: UserPreferences): EngineConfig = when (prefs.engineMode) {
        EngineMode.INDEX -> EngineConfig(
            baseUrl = TranslationEngine.INDEX_BASE_URL,
            apiKey = "",
            formalModel = TranslationEngine.INDEX_FORMAL_MODEL,
            lightModel = TranslationEngine.INDEX_LIGHT_MODEL,
        )
        EngineMode.CUSTOM -> EngineConfig(
            baseUrl = prefs.customBaseUrl.ifBlank { TranslationEngine.INDEX_BASE_URL },
            apiKey = prefs.customApiKey,
            formalModel = prefs.customModel.ifBlank { TranslationEngine.INDEX_FORMAL_MODEL },
            lightModel = prefs.customLightModel.ifBlank {
                prefs.customModel.ifBlank { TranslationEngine.INDEX_LIGHT_MODEL }
            },
        )
    }

    private fun Throwable.toTranslateException(): TranslateException =
        this as? TranslateException ?: TranslateException(TranslateErrorKind.UNKNOWN, message.orEmpty(), this)

    companion object {
        const val LIVE_DEBOUNCE_MS = 420L
    }
}
