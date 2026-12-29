package com.siqyin.furitranslate.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Must stay identical to v0.1.0/v0.2.0 so in-place upgrades preserve every user setting,
// API key, favorite, and history entry.
private val Context.furiDataStore: DataStore<Preferences> by preferencesDataStore(name = "furi_prefs")

class AndroidPreferencesRepository(context: Context) : PreferencesRepository {

    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val INPUT_LANG = stringPreferencesKey("input_lang")
        val OUTPUT_LANG = stringPreferencesKey("output_lang")
        val ENGINE_MODE = stringPreferencesKey("engine_mode")
        val CUSTOM_BASE_URL = stringPreferencesKey("custom_base_url")
        val CUSTOM_API_KEY = stringPreferencesKey("custom_api_key")
        val CUSTOM_MODEL = stringPreferencesKey("custom_model")
        val CUSTOM_LIGHT_MODEL = stringPreferencesKey("custom_light_model")
        val SKIPPED_UPDATE_TAG = stringPreferencesKey("skipped_update_tag")
        val FAVORITES = stringPreferencesKey("favorites_json")
        val HISTORY = stringPreferencesKey("history_json")
    }

    override val preferences: Flow<UserPreferences> = appContext.furiDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME]),
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "system",
            inputLang = prefs[Keys.INPUT_LANG] ?: "auto",
            outputLang = prefs[Keys.OUTPUT_LANG] ?: "",
            engineMode = EngineMode.fromKey(prefs[Keys.ENGINE_MODE]),
            customBaseUrl = prefs[Keys.CUSTOM_BASE_URL] ?: "",
            customApiKey = prefs[Keys.CUSTOM_API_KEY] ?: "",
            customModel = prefs[Keys.CUSTOM_MODEL] ?: "",
            customLightModel = prefs[Keys.CUSTOM_LIGHT_MODEL] ?: "",
            skippedUpdateTag = prefs[Keys.SKIPPED_UPDATE_TAG] ?: "",
            favorites = decodeList(prefs[Keys.FAVORITES]),
            history = decodeList(prefs[Keys.HISTORY]),
        )
    }

    private fun decodeList(raw: String?): List<TranslationRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<TranslationRecord>>(raw) }.getOrDefault(emptyList())
    }

    private fun encodeList(list: List<TranslationRecord>): String = json.encodeToString(list)

    override suspend fun setThemeMode(mode: ThemeMode) {
        appContext.furiDataStore.edit { it[Keys.THEME] = mode.key }
    }

    override suspend fun setAppLanguage(tag: String) {
        appContext.furiDataStore.edit { it[Keys.APP_LANGUAGE] = tag }
    }

    override suspend fun setLanguagePair(inputLang: String, outputLang: String) {
        appContext.furiDataStore.edit {
            it[Keys.INPUT_LANG] = inputLang
            it[Keys.OUTPUT_LANG] = outputLang
        }
    }

    override suspend fun setEngineMode(mode: EngineMode) {
        appContext.furiDataStore.edit { it[Keys.ENGINE_MODE] = mode.key }
    }

    override suspend fun saveCustomEngine(baseUrl: String, apiKey: String, model: String, lightModel: String) {
        appContext.furiDataStore.edit {
            it[Keys.CUSTOM_BASE_URL] = baseUrl.trim()
            it[Keys.CUSTOM_API_KEY] = apiKey.trim()
            it[Keys.CUSTOM_MODEL] = model.trim()
            it[Keys.CUSTOM_LIGHT_MODEL] = lightModel.trim()
            it[Keys.ENGINE_MODE] = EngineMode.CUSTOM.key
        }
    }

    override suspend fun skipUpdateTag(tag: String) {
        appContext.furiDataStore.edit { it[Keys.SKIPPED_UPDATE_TAG] = tag }
    }

    override suspend fun toggleFavorite(record: TranslationRecord): Boolean {
        var added = false
        appContext.furiDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.FAVORITES])
            val (next, wasAdded) = RecordLists.toggleFavorite(current, record)
            added = wasAdded
            prefs[Keys.FAVORITES] = encodeList(next)
        }
        return added
    }

    override suspend fun removeFavorite(id: String) {
        appContext.furiDataStore.edit { prefs ->
            prefs[Keys.FAVORITES] = encodeList(RecordLists.removeFavorite(decodeList(prefs[Keys.FAVORITES]), id))
        }
    }

    override suspend fun addHistory(record: TranslationRecord) {
        appContext.furiDataStore.edit { prefs ->
            prefs[Keys.HISTORY] = encodeList(RecordLists.addHistory(decodeList(prefs[Keys.HISTORY]), record))
        }
    }

    override suspend fun removeHistory(id: String) {
        appContext.furiDataStore.edit { prefs ->
            prefs[Keys.HISTORY] = encodeList(RecordLists.removeHistory(decodeList(prefs[Keys.HISTORY]), id))
        }
    }

    override suspend fun clearHistory() {
        appContext.furiDataStore.edit { it[Keys.HISTORY] = "[]" }
    }
}
