package com.siqyin.furitranslate.data.prefs

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class EngineMode(val key: String) {
    INDEX("index"),
    CUSTOM("custom");

    companion object {
        fun fromKey(key: String?): EngineMode = entries.firstOrNull { it.key == key } ?: INDEX
    }
}

@Serializable
data class TranslationRecord(
    val id: String,
    val sourceText: String,
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String,
    val model: String,
    val timestamp: Long,
) {
    /** Two records describe the same translation pair when the texts and language pair match. */
    fun contentMatches(other: TranslationRecord): Boolean =
        sourceText == other.sourceText &&
            translatedText == other.translatedText &&
            sourceLang == other.sourceLang &&
            targetLang == other.targetLang
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appLanguage: String = "system",
    val inputLang: String = "auto",
    val outputLang: String = "",
    val engineMode: EngineMode = EngineMode.INDEX,
    val customBaseUrl: String = "",
    val customApiKey: String = "",
    val customModel: String = "",
    val customLightModel: String = "",
    val skippedUpdateTag: String = "",
    val favorites: List<TranslationRecord> = emptyList(),
    val history: List<TranslationRecord> = emptyList(),
)

/** Pure list transforms so favorite/history behaviour is unit-testable across platforms. */
object RecordLists {

    const val MAX_HISTORY = 200

    fun toggleFavorite(favorites: List<TranslationRecord>, record: TranslationRecord): Pair<List<TranslationRecord>, Boolean> {
        val existing = favorites.firstOrNull { it.contentMatches(record) }
        return if (existing != null) {
            favorites.filterNot { it.contentMatches(record) } to false
        } else {
            (listOf(record) + favorites) to true
        }
    }

    fun removeFavorite(favorites: List<TranslationRecord>, id: String): List<TranslationRecord> =
        favorites.filterNot { it.id == id }

    fun addHistory(history: List<TranslationRecord>, record: TranslationRecord, max: Int = MAX_HISTORY): List<TranslationRecord> {
        val deduped = history.filterNot {
            it.contentMatches(record) || (it.sourceText == record.sourceText && it.sourceLang == record.sourceLang && it.targetLang == record.targetLang)
        }
        return (listOf(record) + deduped).take(max)
    }

    fun removeHistory(history: List<TranslationRecord>, id: String): List<TranslationRecord> =
        history.filterNot { it.id == id }
}

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setAppLanguage(tag: String)
    suspend fun setLanguagePair(inputLang: String, outputLang: String)
    suspend fun setEngineMode(mode: EngineMode)
    suspend fun saveCustomEngine(baseUrl: String, apiKey: String, model: String, lightModel: String)
    suspend fun skipUpdateTag(tag: String)
    suspend fun toggleFavorite(record: TranslationRecord): Boolean
    suspend fun removeFavorite(id: String)
    suspend fun addHistory(record: TranslationRecord)
    suspend fun removeHistory(id: String)
    suspend fun clearHistory()
}
