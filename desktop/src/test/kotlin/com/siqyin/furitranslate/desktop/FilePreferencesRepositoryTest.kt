package com.siqyin.furitranslate.desktop

import com.siqyin.furitranslate.data.prefs.EngineMode
import com.siqyin.furitranslate.data.prefs.ThemeMode
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class FilePreferencesRepositoryTest {

    @Test
    fun persistsPreferencesFavoritesAndHistory() = runBlocking {
        val tempDir = Files.createTempDirectory("furi-prefs-test").toFile()
        val file = tempDir.resolve("prefs.json")
        try {
            val repo = FilePreferencesRepository(file)
            repo.setThemeMode(ThemeMode.DARK)
            repo.setAppLanguage("ja")
            repo.setLanguagePair("en", "kl")
            repo.saveCustomEngine("https://example.com/v1", "sk-123", "m-large", "m-small")
            val rec = TranslationRecord("1", "Hello", "Halló", "en", "is", "Index-Translate-35B-A3B", 100L)
            assertTrue(repo.toggleFavorite(rec))
            repo.addHistory(rec)

            // Reload from disk with a new instance
            val reloaded = FilePreferencesRepository(file)
            val p = reloaded.preferences.first()
            assertEquals(ThemeMode.DARK, p.themeMode)
            assertEquals("ja", p.appLanguage)
            assertEquals("en", p.inputLang)
            assertEquals("kl", p.outputLang)
            assertEquals(EngineMode.CUSTOM, p.engineMode)
            assertEquals("https://example.com/v1", p.customBaseUrl)
            assertEquals("sk-123", p.customApiKey)
            assertEquals(1, p.favorites.size)
            assertEquals(1, p.history.size)

            assertFalse(reloaded.toggleFavorite(rec))
            assertEquals(0, reloaded.preferences.first().favorites.size)
        } finally {
            file.delete()
            tempDir.delete()
        }
    }
}
