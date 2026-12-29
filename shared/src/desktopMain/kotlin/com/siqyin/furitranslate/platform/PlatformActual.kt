package com.siqyin.furitranslate.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.siqyin.furitranslate.ui.theme.FuriDarkColors
import com.siqyin.furitranslate.ui.theme.FuriLightColors
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
actual fun platformColorScheme(darkTheme: Boolean, dynamicColor: Boolean): ColorScheme =
    if (darkTheme) FuriDarkColors else FuriLightColors

actual fun formatTimestamp(millis: Long): String = runCatching {
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
        .format(Date(millis))
}.getOrDefault("")

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun randomUuid(): String = UUID.randomUUID().toString()

actual fun defaultSystemLanguageTag(): String {
    val locale = Locale.getDefault()
    val lang = locale.language.lowercase()
    val country = locale.country.uppercase()
    val script = locale.script.lowercase()
    return when {
        lang == "zh" && (script == "hant" || country in setOf("TW", "HK", "MO")) -> "zh-TW"
        lang == "zh" -> "zh-CN"
        lang == "ja" -> "ja"
        lang == "fr" -> "fr"
        lang == "de" -> "de"
        else -> "en"
    }
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Desktop handles Escape at the Window level.
}

actual fun Modifier.platformStatusBarsPadding(): Modifier = this

actual fun Modifier.platformNavigationBarsPadding(): Modifier = this

actual fun Modifier.platformImePadding(): Modifier = this
