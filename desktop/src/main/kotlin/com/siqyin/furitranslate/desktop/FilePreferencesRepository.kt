package com.siqyin.furitranslate.desktop

import com.siqyin.furitranslate.data.prefs.EngineMode
import com.siqyin.furitranslate.data.prefs.PreferencesRepository
import com.siqyin.furitranslate.data.prefs.RecordLists
import com.siqyin.furitranslate.data.prefs.ThemeMode
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import com.siqyin.furitranslate.data.prefs.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

@Serializable
private data class StoredPreferencesDto(
    val themeMode: String = ThemeMode.SYSTEM.key,
    val appLanguage: String = "system",
    val inputLang: String = "auto",
    val outputLang: String = "",
    val engineMode: String = EngineMode.INDEX.key,
    val customBaseUrl: String = "",
    val customApiKey: String = "",
    val customModel: String = "",
    val customLightModel: String = "",
    val skippedUpdateTag: String = "",
    val favorites: List<TranslationRecord> = emptyList(),
    val history: List<TranslationRecord> = emptyList(),
) {
    fun toDomain(): UserPreferences = UserPreferences(
        themeMode = ThemeMode.fromKey(themeMode),
        appLanguage = appLanguage,
        inputLang = inputLang,
        outputLang = outputLang,
        engineMode = EngineMode.fromKey(engineMode),
        customBaseUrl = customBaseUrl,
        customApiKey = customApiKey,
        customModel = customModel,
        customLightModel = customLightModel,
        skippedUpdateTag = skippedUpdateTag,
        favorites = favorites,
        history = history,
    )

    companion object {
        fun fromDomain(p: UserPreferences): StoredPreferencesDto = StoredPreferencesDto(
            themeMode = p.themeMode.key,
            appLanguage = p.appLanguage,
            inputLang = p.inputLang,
            outputLang = p.outputLang,
            engineMode = p.engineMode.key,
            customBaseUrl = p.customBaseUrl,
            customApiKey = p.customApiKey,
            customModel = p.customModel,
            customLightModel = p.customLightModel,
            skippedUpdateTag = p.skippedUpdateTag,
            favorites = p.favorites,
            history = p.history,
        )
    }
}

class FilePreferencesRepository(
    private val file: File = defaultConfigFile(),
) : PreferencesRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }
    private val mutex = Mutex()
    private val state = MutableStateFlow(loadFromDisk())

    override val preferences: Flow<UserPreferences> = state.asStateFlow()

    private fun loadFromDisk(): UserPreferences {
        if (!file.isFile) return UserPreferences()
        return runCatching {
            val raw = file.readText(Charsets.UTF_8)
            json.decodeFromString(StoredPreferencesDto.serializer(), raw).toDomain()
        }.getOrDefault(UserPreferences())
    }

    private suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        mutex.withLock {
            val next = transform(state.value)
            state.value = next
            withContext(Dispatchers.IO) {
                runCatching {
                    file.parentFile?.mkdirs()
                    val tmp = File(file.parentFile, "${file.name}.tmp")
                    tmp.writeText(
                        json.encodeToString(StoredPreferencesDto.fromDomain(next)),
                        Charsets.UTF_8,
                    )
                    Files.move(
                        tmp.toPath(),
                        file.toPath(),
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE,
                    )
                }.recoverCatching {
                    file.parentFile?.mkdirs()
                    file.writeText(
                        json.encodeToString(StoredPreferencesDto.fromDomain(next)),
                        Charsets.UTF_8,
                    )
                }
            }
        }
    }

    override suspend fun setThemeMode(mode: ThemeMode) = update { it.copy(themeMode = mode) }

    override suspend fun setAppLanguage(tag: String) = update { it.copy(appLanguage = tag) }

    override suspend fun setLanguagePair(inputLang: String, outputLang: String) =
        update { it.copy(inputLang = inputLang, outputLang = outputLang) }

    override suspend fun setEngineMode(mode: EngineMode) = update { it.copy(engineMode = mode) }

    override suspend fun saveCustomEngine(baseUrl: String, apiKey: String, model: String, lightModel: String) =
        update {
            it.copy(
                customBaseUrl = baseUrl.trim(),
                customApiKey = apiKey.trim(),
                customModel = model.trim(),
                customLightModel = lightModel.trim(),
                engineMode = EngineMode.CUSTOM,
            )
        }

    override suspend fun skipUpdateTag(tag: String) = update { it.copy(skippedUpdateTag = tag) }

    override suspend fun toggleFavorite(record: TranslationRecord): Boolean {
        var added = false
        update { cur ->
            val (nextFav, wasAdded) = RecordLists.toggleFavorite(cur.favorites, record)
            added = wasAdded
            cur.copy(favorites = nextFav)
        }
        return added
    }

    override suspend fun removeFavorite(id: String) =
        update { it.copy(favorites = RecordLists.removeFavorite(it.favorites, id)) }

    override suspend fun addHistory(record: TranslationRecord) =
        update { it.copy(history = RecordLists.addHistory(it.history, record)) }

    override suspend fun removeHistory(id: String) =
        update { it.copy(history = RecordLists.removeHistory(it.history, id)) }

    override suspend fun clearHistory() = update { it.copy(history = emptyList()) }

    companion object {
        fun defaultConfigFile(): File {
            val os = System.getProperty("os.name").orEmpty().lowercase()
            return if (os.contains("win")) {
                val appData = System.getenv("APPDATA")?.takeIf { it.isNotBlank() }
                if (appData != null) {
                    File(appData, "FuriFreeTranslate/prefs.json")
                } else {
                    File(System.getProperty("user.home"), ".furi-free-translate/prefs.json")
                }
            } else {
                val xdg = System.getenv("XDG_CONFIG_HOME")?.takeIf { it.isNotBlank() }
                val base = if (xdg != null) File(xdg) else File(System.getProperty("user.home"), ".config")
                File(base, "furi-free-translate/prefs.json")
            }
        }
    }
}
